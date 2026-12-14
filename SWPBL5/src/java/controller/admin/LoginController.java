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

@WebServlet(name = "LoginController", urlPatterns = {"/login"})
public class LoginController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            redirectByRole(currentUser, request, response);
            return;
        }
        if ("1".equals(request.getParameter("logout"))) {
            request.setAttribute("success", "Bạn đã đăng xuất thành công.");
        }
        if ("1".equals(request.getParameter("reset"))) {
            request.setAttribute("success", "Mật khẩu đã được cập nhật. Bạn có thể đăng nhập bằng email và mật khẩu mới.");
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
            // Lưu vào Session
            HttpSession session = request.getSession();
            request.changeSessionId();
            session.setAttribute("currentUser", loggedInUser);

            redirectByRole(loggedInUser, request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Login database access failed", e);
            request.setAttribute("error", "Không thể truy cập cơ sở dữ liệu. Hãy kiểm tra MySQL, database dementia_care và cấu hình kết nối.");
            request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
        }
    }

    private void redirectByRole(User user, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String destination = "ADMIN".equalsIgnoreCase(user.getRoleName()) ? "/admin/users"
                : "MANAGER".equalsIgnoreCase(user.getRoleName()) ? "/manager/facility" : "/home";
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + destination));
    }
}
