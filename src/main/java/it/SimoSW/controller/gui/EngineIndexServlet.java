package it.SimoSW.controller.gui;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.SimoSW.controller.app.EngineIndexController;
import it.SimoSW.controller.app.EngineIndexController.DiameterRange;
import it.SimoSW.model.EngineIndexEntry.Values;
import it.SimoSW.model.dao.EngineIndexDAO.DuplicateEntryException;
import it.SimoSW.util.bootstrap.ApplicationInitializer;
import it.SimoSW.util.catalog.EngineIndexPdf;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet({EngineIndexServlet.BASE, EngineIndexServlet.BASE + "/data", EngineIndexServlet.BASE + "/count",
        EngineIndexServlet.BASE + "/pdf"})
public class EngineIndexServlet extends HttpServlet {
    static final String BASE = "/catalog/engine-index";
    private static final ObjectMapper JSON = new ObjectMapper();
    private EngineIndexController controller;

    @Override
    public void init() {
        ApplicationInitializer initializer =
                (ApplicationInitializer) getServletContext().getAttribute("appInitializer");
        controller = initializer.getEngineIndexController();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = endpoint(request);
        response.setHeader("Cache-Control", "no-store");
        if (path.isEmpty()) {
            request.getRequestDispatcher("/WEB-INF/views/catalog/engine-index.jsp").forward(request, response);
            return;
        }
        try {
            switch (path) {
                case "/data" -> writeJson(response, controller.entries(DiameterRange.ALL).stream()
                        .map(entry -> new EntryJson(Long.toString(entry.id()), entry.values())).toList());
                case "/count" -> writeJson(response, Map.of("count", controller.count(range(request))));
                case "/pdf" -> writePdf(request, response);
                default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (EngineIndexPdf.SinglePageOverflowException ex) {
            error(response, path, 422, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            error(response, path, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (IllegalStateException ex) {
            log("Errore di lettura dell’indice motori", ex);
            error(response, path, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Impossibile leggere l’indice motori.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        String path = endpoint(request);
        if (!"/data".equals(path)) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        try {
            mutate(request, response);
        } catch (IllegalArgumentException ex) {
            error(response, path, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (DuplicateEntryException ex) {
            error(response, path, HttpServletResponse.SC_CONFLICT, ex.getMessage());
        } catch (IllegalStateException ex) {
            log("Errore di scrittura dell’indice motori", ex);
            error(response, path, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Impossibile salvare i dati dell’indice.");
        }
    }

    private void mutate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        if ("create".equals(action)) {
            controller.create(formValues(request));
        } else {
            long id = entryId(request.getParameter("id"));
            boolean found;
            if ("update".equals(action)) {
                found = controller.update(id, formValues(request));
            } else if ("delete".equals(action)) {
                found = controller.delete(id);
            } else {
                throw new IllegalArgumentException("Operazione non valida.");
            }
            if (!found) {
                error(response, "/data", HttpServletResponse.SC_NOT_FOUND, "Il motore non è più presente.");
                return;
            }
        }
        writeJson(response, Map.of("saved", true));
    }

    private void writePdf(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DiameterRange range = range(request);
        byte[] pdf = EngineIndexPdf.generate(controller.entries(range), "single".equals(request.getParameter("layout")));
        String disposition = "true".equals(request.getParameter("download")) ? "attachment" : "inline";
        response.setHeader("Content-Disposition", disposition + "; filename=\"indice-motori.pdf\"");
        response.setContentType("application/pdf");
        response.setContentLength(pdf.length);
        response.getOutputStream().write(pdf);
    }

    private static DiameterRange range(HttpServletRequest request) {
        return DiameterRange.parse("true".equals(request.getParameter("all")), request.getParameter("min"),
                request.getParameter("max"));
    }

    private static long entryId(String id) {
        try {
            long parsed = Long.parseLong(id);
            if (parsed > 0) {
                return parsed;
            }
        } catch (NumberFormatException ignored) {
            // Invalid or missing identifier.
        }
        throw new IllegalArgumentException("Identificativo motore non valido.");
    }

    private static Values formValues(HttpServletRequest request) {
        return EngineIndexController.parseValues(request.getParameter("cylinderDiameterMm"),
                request.getParameter("engineModel"), request.getParameter("displacementCc"),
                request.getParameter("valveCount"), request.getParameter("engineCode"));
    }

    private static String endpoint(HttpServletRequest request) {
        return request.getServletPath().substring(BASE.length());
    }

    private static void writeJson(HttpServletResponse response, Object value) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        JSON.writeValue(response.getWriter(), value);
    }

    private static void error(HttpServletResponse response, String path, int status, String message) throws IOException {
        response.setStatus(status);
        if ("/pdf".equals(path)) {
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(message);
        } else {
            writeJson(response, Map.of("error", message));
        }
    }

    private record EntryJson(String id, Values values) { }
}
