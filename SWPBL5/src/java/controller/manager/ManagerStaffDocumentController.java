package controller.manager;

import common.AuthGuard;
import common.UserDocumentStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import model.User;
import model.UserDocument;
import service.ManagerDashboardService;

@WebServlet("/manager/staff-document")
public class ManagerStaffDocumentController extends HttpServlet {
    private final ManagerDashboardService service = new ManagerDashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User manager = AuthGuard.requireRole(request, response, "MANAGER");
        if (manager == null) return;
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            UserDocument document = service.staffDocument(id);
            if (document == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            String filename = URLEncoder.encode(document.getOriginalFilename(), StandardCharsets.UTF_8.name()).replace("+", "%20");
            response.setContentType(document.getContentType());
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Cache-Control", "private, no-store");
            response.setHeader("Content-Disposition", ("AVATAR".equals(document.getDocumentType()) ? "inline" : "attachment")
                    + "; filename*=UTF-8''" + filename);
            UserDocumentStorage.copyTo(document.getStorageKey(), response.getOutputStream());
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (Exception ex) {
            getServletContext().log("Read manager staff document failed", ex);
            if (!response.isCommitted()) response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
