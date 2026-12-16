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
import java.util.List;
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

        List<User> userList = authService.getAllUsersForDashboard();
        request.setAttribute("userList", userList);
        request.getRequestDispatcher("/views/admin/admin-dashboard.jsp").forward(request, response);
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
