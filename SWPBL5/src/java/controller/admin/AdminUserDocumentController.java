package controller.admin;

import common.UserDocumentStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import model.User;
import model.UserDocument;
import service.AuthService;
import service.SecurityAuditService;

@WebServlet(name = "AdminUserDocumentController", urlPatterns = {"/admin/user-document"})
public class AdminUserDocumentController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            SecurityAuditService.denied(request, null);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return;
        }
        try {
            int documentId = Integer.parseInt(request.getParameter("id"));
            UserDocument document = authService.getUserDocument(documentId);
            if (document == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRoleName()) && currentUser.getUserId() != document.getUserId()) {
                SecurityAuditService.denied(request, currentUser);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("deniedRole", currentUser.getRoleName());
                request.getRequestDispatcher("/views/common/access-denied.jsp").forward(request, response);
                return;
            }
            String filename = URLEncoder.encode(document.getOriginalFilename(), StandardCharsets.UTF_8.name()).replace("+", "%20");
            response.setContentType(document.getContentType());
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Cache-Control", "private, no-store");
            response.setHeader("Content-Disposition", ("AVATAR".equals(document.getDocumentType()) ? "inline" : "attachment")
                    + "; filename*=UTF-8''" + filename);
            UserDocumentStorage.copyTo(document.getStorageKey(), response.getOutputStream());
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception ex) {
            getServletContext().log("Read private user document failed", ex);
            if (!response.isCommitted()) response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
