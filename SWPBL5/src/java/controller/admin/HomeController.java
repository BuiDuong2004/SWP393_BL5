package controller.admin;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import model.User;
import service.SecurityAuditService;

@WebServlet(name = "HomeController", urlPatterns = {"/home"})
public class HomeController extends HttpServlet {
    private static final Map<String, String> WORKSPACES = Map.of(
            "ADMIN", "/admin/users",
            "MANAGER", "/manager/dashboard",
            "DOCTOR", "/doctor/patients",
            "NURSE", "/care/my-tasks",
            "CAREGIVER", "/care/my-tasks",
            "FAMILY", "/care/family-portal");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response);
        if (user != null) redirectToWorkspace(user, request, response);
    }

    static void redirectToWorkspace(User user, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String role = user.getRoleName();
        String destination = role == null ? null : WORKSPACES.get(role);
        if (destination == null) {
            SecurityAuditService.denied(request, user);
            request.getSession().removeAttribute("currentUser");
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Tài khoản chưa có vai trò hợp lệ.");
            return;
        }
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + destination));
    }
}
