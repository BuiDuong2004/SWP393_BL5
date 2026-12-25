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
import java.sql.SQLException;
import model.User;
import service.AuthService;
import service.SecurityAuditService;
import common.SessionRegistry;

@WebServlet(name = "LoginController", urlPatterns = {"/login"})
public class LoginController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            HomeController.redirectToWorkspace(currentUser, request, response);
            return;
        }
        if ("1".equals(request.getParameter("logout"))) {
            request.setAttribute("success", "Bạn đã đăng xuất thành công.");
        }
        if ("1".equals(request.getParameter("reset"))) {
            request.setAttribute("success", "Mật khẩu đã được cập nhật. Bạn có thể đăng nhập bằng email và mật khẩu mới.");
        }
        if ("1".equals(request.getParameter("locked"))) {
            request.setAttribute("error", "Tài khoản đã bị khóa hoặc chưa được kích hoạt. Vui lòng liên hệ quản trị viên.");
        }
        request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String pass = request.getParameter("password");

        try {
            User loggedInUser = authService.login(email, pass);
            SecurityAuditService.login(request, loggedInUser.getUserId(), loggedInUser.getEmail(), "SUCCESS", null);
            // Lưu vào Session
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", loggedInUser);
            SessionRegistry.register(loggedInUser.getUserId(), session);
            HomeController.redirectToWorkspace(loggedInUser, request, response);
        } catch (IllegalArgumentException e) {
            Integer attemptedUserId = null;
            try { attemptedUserId = authService.findUserIdForAudit(email); }
            catch (SQLException | ClassNotFoundException auditLookupError) { getServletContext().log("Cannot resolve account for failed login audit", auditLookupError); }
            String reason = email == null || email.trim().isEmpty() || pass == null || pass.isEmpty()
                    ? "MISSING_CREDENTIALS" : "AUTH_REJECTED";
            SecurityAuditService.login(request, attemptedUserId, email, "FAILED", reason);
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Login database access failed", e);
            request.setAttribute("error", "Không thể truy cập cơ sở dữ liệu. Hãy kiểm tra MySQL, database dementia_care và cấu hình kết nối.");
            request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
        }
    }

}
