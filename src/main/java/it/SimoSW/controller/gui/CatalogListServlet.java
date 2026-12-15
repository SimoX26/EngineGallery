package it.SimoSW.controller.gui;

import it.SimoSW.controller.app.CatalogController;
import it.SimoSW.model.CatalogItem;
import it.SimoSW.util.bootstrap.ApplicationInitializer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet({"/catalog", "/catalog/items"})
public class CatalogListServlet extends HttpServlet {

    private CatalogController catalogController;

    @Override
    public void init() {
        ApplicationInitializer initializer =
                (ApplicationInitializer) getServletContext().getAttribute("appInitializer");
        this.catalogController = initializer.getCatalogController();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean itemsPage = "/catalog/items".equals(request.getServletPath());
        if (!itemsPage) {
            response.setHeader("Cache-Control", "no-store");
        }
        try {
            List<CatalogItem> catalogItems = catalogController.getAllItems();
            request.setAttribute("catalogItems", catalogItems);
        } catch (Exception ex) {
            if (itemsPage) {
                request.setAttribute("error", "Errore durante il caricamento del catalogo");
            } else {
                log("Errore durante il caricamento delle voci del catalogo", ex);
            }
        }

        String view = itemsPage ? "catalog-list.jsp" : "engine-index.jsp";
        request.getRequestDispatcher("/WEB-INF/views/catalog/" + view).forward(request, response);
    }
}
