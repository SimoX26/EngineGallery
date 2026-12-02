package it.SimoSW.controller.gui;

import it.SimoSW.controller.app.WarehouseController;
import it.SimoSW.model.WarehouseItem;
import it.SimoSW.util.bootstrap.ApplicationInitializer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.regex.Pattern;

@WebServlet("/warehouse/detail")
public class WarehouseDetailServlet extends HttpServlet {

    private static final Pattern CATALOG_APPLICATIONS = Pattern.compile(
            "(?:^|\\. |\\R)Applicazioni da catalogo: (.+?)"
                    + "(?=\\. (?:Fonte:|Codici motore associati alla sola lettura candidata:)|\\R|$)");

    private WarehouseController warehouseController;

    @Override
    public void init() {
        ApplicationInitializer initializer = (ApplicationInitializer) getServletContext().getAttribute("appInitializer");
        this.warehouseController = initializer.getWarehouseController();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long itemId = parseId(request.getParameter("id"));
        if (itemId == null) {
            response.sendRedirect(request.getContextPath() + "/warehouse/list");
            return;
        }

        Optional<WarehouseItem> itemOpt = warehouseController.findById(itemId);
        if (itemOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/warehouse/list");
            return;
        }

        WarehouseItem item = itemOpt.get();
        request.setAttribute("item", item);
        if (item.getDetails() != null) {
            request.setAttribute("compatibleVehicles", extractCatalogApplications(item.getDetails().getTechnicalNotes()));
        }
        if (item.getDetails() != null && item.getDetails().getLotCode() != null) {
            String lotCode = item.getDetails().getLotCode();
            request.setAttribute("lotItems", warehouseController.getAllItems().stream()
                    .filter(other -> !other.getId().equals(itemId) && other.getDetails() != null
                            && lotCode.equalsIgnoreCase(other.getDetails().getLotCode()))
                    .toList());
        }
        request.setAttribute("itemImages", warehouseController.findImagesByItemId(itemId));
        request.setAttribute("updated", "1".equals(request.getParameter("updated")));
        request.getRequestDispatcher("/WEB-INF/views/warehouse/warehouse-detail.jsp").forward(request, response);
    }

    private static String extractCatalogApplications(String technicalNotes) {
        if (technicalNotes == null) {
            return "";
        }
        var matches = CATALOG_APPLICATIONS.matcher(technicalNotes);
        return matches.find() ? matches.group(1).strip() : "";
    }

    private Long parseId(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            long parsed = Long.parseLong(value);
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
