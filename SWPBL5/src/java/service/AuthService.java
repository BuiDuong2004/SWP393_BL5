/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author ADMIN
 */

import dao.UserDAO;
import java.sql.SQLException;
import java.util.List;
import model.User;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    // Nghiệp vụ Login: Kiểm tra tài khoản + Kiểm tra trạng thái đã được duyệt chưa
    public User login(String email, String password) throws SQLException, ClassNotFoundException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập email và mật khẩu.");
        }
        User user = userDAO.checkLogin(email.trim().toLowerCase(java.util.Locale.ROOT), password);
        if (user == null) {
            throw new IllegalArgumentException("Email hoặc mật khẩu không chính xác.");
        }
        if ("PENDING".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Tài khoản đang chờ Admin phê duyệt.");
        }
        if ("LOCKED".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Tài khoản chưa được kích hoạt. Vui lòng liên hệ quản trị viên.");
        }
        return user;
    }

    // Nghiệp vụ Register: Kiểm tra trùng lặp trước khi lưu
    public void register(User user) throws Exception {
        if (user.getRoleId() < 2 || user.getRoleId() > 6) {
            throw new IllegalArgumentException("Không thể đăng ký hoặc cấp thêm tài khoản Admin.");
        }
        String email = user.getEmail() == null ? "" : user.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Vui lòng nhập địa chỉ email hợp lệ.");
        }
        user.setEmail(email);
        // Cột username vẫn bắt buộc trong schema hiện tại; lưu email vào đó thay vì yêu cầu người dùng tự đặt.
        user.setUsername(email);
        if (userDAO.isUserExist(email, email)) {
            throw new Exception("Email này đã được đăng ký.");
        }
        boolean isInserted = userDAO.insertUser(user);
        if (!isInserted) {
            throw new Exception("Đăng ký thất bại do lỗi hệ thống, vui lòng thử lại!");
        }
    }

    public List<User> getAllUsersForDashboard() {
        return userDAO.getAllUsers();
    }

    public boolean updateAccountStatus(int userId, String status) {
        if (!"ACTIVE".equals(status) && !"LOCKED".equals(status)) {
            return false;
        }
        return userDAO.updateUserStatus(userId, status);
    }

    public boolean updateAccountRole(int userId, int roleId) {
        if (roleId < 2 || roleId > 6) {
            return false;
        }
        return userDAO.updateUserRole(userId, roleId);
    }

    public boolean emailExists(String email) throws SQLException, ClassNotFoundException {
        return email != null && userDAO.findByEmail(email.trim()) != null;
    }

    public boolean resetPassword(String email, String newPassword) throws SQLException, ClassNotFoundException {
        if (newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        return userDAO.updatePasswordByEmail(email, newPassword);
    }
}
