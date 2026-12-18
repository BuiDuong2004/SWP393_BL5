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
import java.util.HashMap;
import java.util.Map;
import model.User;
import service.AuthService;

@WebServlet(name = "RegisterController", urlPatterns = {"/register"})
public class RegisterController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/admin/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User newUser = new User();
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        Map<String, String> fieldErrors = new HashMap<>();
        if (password == null || password.length() < 8 || password.length() > 100) {
            fieldErrors.put("password", "Mật khẩu phải có ít nhất 8 ký tự.");
        }
        if (confirmPassword == null || !confirmPassword.equals(password)) {
            fieldErrors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }
        if (!fieldErrors.isEmpty()) {
            request.setAttribute("fieldErrors", fieldErrors);
            request.getRequestDispatcher("/views/admin/register.jsp").forward(request, response);
            return;
        }
        newUser.setPassword(password);
        newUser.setFullName(request.getParameter("fullName"));
        newUser.setEmail(email);
        newUser.setUsername(email); // Cột username vẫn bắt buộc ở schema, giá trị được tạo từ email.
        newUser.setPhone(request.getParameter("phone"));
        // The public registration endpoint is intentionally restricted to FAMILY.
        newUser.setRoleId(6);

        try {
            authService.register(newUser);
            request.setAttribute("success", "Đăng ký thành công! Vui lòng chờ Admin phê duyệt tài khoản.");
            request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
        } catch (Exception e) {
            String message = e.getMessage() == null ? "Đăng ký chưa thành công. Vui lòng kiểm tra lại thông tin." : e.getMessage();
            String normalized = message.toLowerCase(java.util.Locale.ROOT);
            if (normalized.contains("email")) {
                fieldErrors.put("email", message);
            } else if (normalized.contains("họ tên")) {
                fieldErrors.put("fullName", message);
            } else if (normalized.contains("số điện thoại")) {
                fieldErrors.put("phone", message);
            } else {
                request.setAttribute("error", message);
            }
            request.setAttribute("fieldErrors", fieldErrors);
            request.getRequestDispatcher("/views/admin/register.jsp").forward(request, response);
        }
    }
}
