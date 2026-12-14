/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.admin;

/**
 *
 * @author ADMIN
 */
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import model.User;
import service.AuthService;

@WebServlet(name = "AdminUserController", urlPatterns = {"/admin/users"})
public class AdminUserController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra quyền Admin
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int pageSize = 10;
        int totalUsers = authService.countUsers();
        int totalPages = Math.max(1, (totalUsers + pageSize - 1) / pageSize);
        int page = 1;
        try { page = Integer.parseInt(request.getParameter("page")); } catch (Exception ignored) { }
        page = Math.max(1, Math.min(page, totalPages));
        request.setAttribute("userList", authService.getUsersPage(pageSize, (page - 1) * pageSize));
        request.setAttribute("totalCount", totalUsers);
        request.setAttribute("userStats", authService.countUsersByStatus());
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", pageSize);
        request.getRequestDispatcher("/WEB-INF/views/admin/admin-dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        boolean updated = false;
        try {
            int userId = Integer.parseInt(request.getParameter("userId"));
            String action = request.getParameter("action");
            if ("activate".equals(action)) {
                updated = authService.updateAccountStatus(userId, "ACTIVE");
            } else if ("lock".equals(action)) {
                updated = authService.updateAccountStatus(userId, "LOCKED");
            } else if ("role".equals(action)) {
                int roleId = Integer.parseInt(request.getParameter("roleId"));
                updated = authService.updateAccountRole(userId, roleId);
            }
        } catch (NumberFormatException ignored) {
            // Dữ liệu biểu mẫu không hợp lệ: không cập nhật và hiển thị thông báo chung.
        }

        String message = updated ? "updated" : "unchanged";
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/admin/users?msg=" + message));
    }
}
