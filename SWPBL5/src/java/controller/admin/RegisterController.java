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
        if (password == null || !password.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp.");
            request.getRequestDispatcher("/views/admin/register.jsp").forward(request, response);
            return;
        }
        newUser.setPassword(password);
        newUser.setFullName(request.getParameter("fullName"));
        newUser.setEmail(email);
        newUser.setUsername(email); // Cột username vẫn bắt buộc ở schema, giá trị được tạo từ email.
        newUser.setPhone(request.getParameter("phone"));
        // Mặc định người tự đăng ký là FAMILY (role_id = 6) hoặc chọn vai trò xin cấp
        try {
            newUser.setRoleId(Integer.parseInt(request.getParameter("roleId")));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Vai trò đăng ký không hợp lệ.");
            request.getRequestDispatcher("/views/admin/register.jsp").forward(request, response);
            return;
        }

        try {
            authService.register(newUser);
            request.setAttribute("success", "Đăng ký thành công! Vui lòng chờ Admin phê duyệt tài khoản.");
            request.getRequestDispatcher("/views/admin/login.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/admin/register.jsp").forward(request, response);
        }
    }
}
