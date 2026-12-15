package it.SimoSW.controller.gui;

import it.SimoSW.controller.app.EngineIndexController;
import it.SimoSW.controller.app.EngineIndexDocumentController;
import it.SimoSW.controller.app.EngineIndexPriceController;
import it.SimoSW.model.EngineIndexEntry;
import it.SimoSW.model.dao.EngineIndexDocumentDAO.DocumentContent;
import it.SimoSW.util.bootstrap.ApplicationInitializer;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@WebServlet({"/catalog/engine-index/documents", "/catalog/engine-index/document"})
@MultipartConfig(maxFileSize = EngineIndexDocumentController.MAX_BYTES,
        maxRequestSize = EngineIndexDocumentController.MAX_BYTES + 128 * 1024)
public class EngineIndexDocumentServlet extends HttpServlet {
    private EngineIndexController entries;
    private EngineIndexDocumentController documents;
    private EngineIndexPriceController prices;

    @Override
    public void init() {
        ApplicationInitializer initializer = (ApplicationInitializer) getServletContext().getAttribute("appInitializer");
        entries = initializer.getEngineIndexController();
        documents = initializer.getEngineIndexDocumentController();
        prices = initializer.getEngineIndexPriceController();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        long entryId = positiveId(request.getParameter("id"));
        if (entryId == 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            if (request.getServletPath().endsWith("/document")) {
                download(request, response, entryId);
                return;
            }
            showPage(request, response, entryId);
        } catch (IllegalStateException ex) {
            log("Errore lettura documenti catalogo", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Impossibile leggere i documenti.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if (!request.getServletPath().endsWith("/documents")) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        long entryId = positiveId(request.getParameter("id"));
        if (entryId == 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            String action = request.getParameter("action");
            boolean saved;
            if ("upload".equals(action)) {
                Part file = request.getPart("document");
                if (file == null || file.getSize() == 0 || file.getSize() > EngineIndexDocumentController.MAX_BYTES) {
                    throw new IllegalArgumentException("Seleziona un documento di massimo 10 MB.");
                }
                byte[] content;
                try (var input = file.getInputStream()) {
                    content = input.readNBytes(EngineIndexDocumentController.MAX_BYTES + 1);
                }
                saved = documents.create(entryId, file.getSubmittedFileName(), content);
            } else if ("delete".equals(action)) {
                long documentId = positiveId(request.getParameter("documentId"));
                if (documentId == 0) throw new IllegalArgumentException("Documento non valido.");
                saved = documents.delete(entryId, documentId);
            } else if ("price-create".equals(action)) {
                saved = prices.save(entryId, null, request.getParameter("description"), request.getParameter("price"));
            } else if ("price-update".equals(action) || "price-delete".equals(action)) {
                long priceId = positiveId(request.getParameter("priceId"));
                if (priceId == 0) throw new IllegalArgumentException("Lavorazione non valida.");
                saved = "price-update".equals(action)
                        ? prices.save(entryId, priceId, request.getParameter("description"), request.getParameter("price"))
                        : prices.delete(entryId, priceId);
            } else {
                throw new IllegalArgumentException("Operazione non valida.");
            }
            if (!saved) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Voce o documento non presente.");
                return;
            }
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath()
                    + "/catalog/engine-index/documents?id=" + entryId + "&saved=1"));
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showPage(request, response, entryId);
        } catch (IllegalStateException ex) {
            log("Errore salvataggio documenti catalogo", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Impossibile salvare il documento.");
        }
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response, long entryId)
            throws ServletException, IOException {
        Optional<EngineIndexEntry> entry = entries.findById(entryId);
        if (entry.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Voce del catalogo non presente.");
            return;
        }
        var values = entry.get().values();
        request.setAttribute("entryId", entryId);
        request.setAttribute("diameter", values.cylinderDiameterMm().toPlainString().replace('.', ','));
        request.setAttribute("model", values.engineModel());
        request.setAttribute("displacement", values.displacementCc());
        request.setAttribute("valves", values.valveCount());
        request.setAttribute("code", values.engineCode());
        request.setAttribute("documents", documents.documents(entryId));
        request.setAttribute("prices", prices.prices(entryId));
        request.getRequestDispatcher("/WEB-INF/views/catalog/engine-index-documents.jsp").forward(request, response);
    }

    private void download(HttpServletRequest request, HttpServletResponse response, long entryId) throws IOException {
        long documentId = positiveId(request.getParameter("documentId"));
        if (documentId == 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Optional<DocumentContent> document = documents.content(entryId, documentId);
        if (document.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        DocumentContent file = document.get();
        String encodedName = URLEncoder.encode(file.filename(), StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition", "attachment; filename=\"documento\"; filename*=UTF-8''" + encodedName);
        response.setContentType("application/octet-stream");
        response.setContentLength(file.content().length);
        response.getOutputStream().write(file.content());
    }

    private static long positiveId(String value) {
        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : 0;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
