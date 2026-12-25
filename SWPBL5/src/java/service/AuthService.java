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
import common.PasswordUtil;
import dao.UserDAO;
import java.sql.SQLException;
import java.util.List;
import model.User;
import model.UserDocument;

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

    /** Used only to associate a rejected login attempt with an existing account in the audit table. */
    public Integer findUserIdForAudit(String email) throws SQLException, ClassNotFoundException {
        return userDAO.findUserIdByEmail(email);
    }

    public String getAccountStatusForAudit(int userId) throws SQLException, ClassNotFoundException {
        return userDAO.findStatusByUserId(userId);
    }

    public Integer getAccountRoleIdForAudit(int userId) throws SQLException, ClassNotFoundException {
        return userDAO.findRoleIdByUserId(userId);
    }

    // Nghiệp vụ Register: Kiểm tra trùng lặp trước khi lưu
    public void register(User user) throws Exception {
        if (user.getRoleId() != 6) {
            throw new IllegalArgumentException("Form đăng ký công khai chỉ dành cho người nhà bệnh nhân.");
        }
        prepareNewUser(user);
        boolean isInserted = userDAO.insertUser(user);
        if (!isInserted) {
            throw new Exception("Đăng ký thất bại do lỗi hệ thống, vui lòng thử lại!");
        }
    }

    public int submitSpecialistApplication(User user, List<UserDocument> documents) throws Exception {
        if (user.getRoleId() < 3 || user.getRoleId() > 5) {
            throw new IllegalArgumentException("Hồ sơ ứng tuyển chỉ dành cho Bác sĩ, Điều dưỡng/Y tá hoặc Nhân viên chăm sóc.");
        }
        requireApplicationDocuments(documents);
        prepareNewUser(user);
        return userDAO.createUserWithDocuments(user, "PENDING", documents);
    }

    public int createStaffAccount(User user, List<UserDocument> documents) throws Exception {
        if (user.getRoleId() < 2 || user.getRoleId() > 5) {
            throw new IllegalArgumentException("Chỉ có thể tạo tài khoản nhân sự với vai trò Manager, Doctor, Nurse hoặc Caregiver.");
        }
        requireApplicationDocuments(documents);
        prepareNewUser(user);
        return userDAO.createUserWithDocuments(user, "ACTIVE", documents);
    }

    private void prepareNewUser(User user) throws Exception {
        String email = user.getEmail() == null ? "" : user.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        String fullName = user.getFullName() == null ? "" : user.getFullName().trim();
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length() > 50) {
            throw new IllegalArgumentException("Vui lòng nhập địa chỉ email hợp lệ.");
        }
        if (fullName.length() < 2 || fullName.length() > 100) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên đầy đủ lớn hơn 2 và nhỏ hơn 100.");
        }

        if (user.getPassword() == null || user.getPassword().length() < 8) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự.");
        }
        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email này đã được đăng ký.");
        }
        user.setEmail(email);
        user.setUsername(email);
        user.setFullName(fullName);
        String phone = user.getPhone() == null ? "" : user.getPhone().trim();
        if (phone.length() > 20 || (!phone.isEmpty() && !phone.matches("[+0-9 ()-]{8,20}"))) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (nhập từ 8 đến 20 ký tự số).");
        }
        user.setPhone(phone.isEmpty() ? null : PasswordUtil.hash(phone));
        user.setPassword(PasswordUtil.hash(user.getPassword()));
    }

    private void requireApplicationDocuments(List<UserDocument> documents) {
        boolean hasAvatar = documents != null && documents.stream().anyMatch(d -> "AVATAR".equals(d.getDocumentType()));
        long certificates = documents == null ? 0 : documents.stream().filter(d -> "CERTIFICATE".equals(d.getDocumentType())).count();
        if (!hasAvatar) {
            throw new IllegalArgumentException("Vui lòng tải ảnh đại diện.");
        }
        if (certificates == 0) {
            throw new IllegalArgumentException("Vui lòng tải lên ít nhất một chứng chỉ/bằng cấp chuyên môn.");
        }
        if (certificates > 3) {
            throw new IllegalArgumentException("Mỗi hồ sơ nhận tối đa 3 chứng chỉ/bằng cấp.");
        }
    }

    public List<UserDocument> getUserDocuments(int userId) throws SQLException, ClassNotFoundException {
        return userDAO.getUserDocuments(userId);
    }

    public List<String> replaceUserAvatar(int userId, UserDocument avatar) throws SQLException, ClassNotFoundException {
        if (avatar == null || !"AVATAR".equals(avatar.getDocumentType())) {
            throw new IllegalArgumentException("Ảnh đại diện không hợp lệ.");
        }
        return userDAO.replaceUserAvatar(userId, avatar);
    }

    public UserDocument getUserDocument(int documentId) throws SQLException, ClassNotFoundException {
        return userDAO.findUserDocument(documentId);
    }

    public List<User> getAllUsersForDashboard() {
        return userDAO.getAllUsers();
    }

    public List<User> getUsersPage(int limit, int offset) {
        return userDAO.getUsersPage(limit, offset);
    }

    public int countUsers() {
        return userDAO.countUsers();
    }

    public java.util.Map<String, Integer> countUsersByStatus() {
        return userDAO.countUsersByStatus();
    }

    public boolean updateProfile(int userId, String fullName, String phone) throws SQLException, ClassNotFoundException {
        String name = fullName == null ? "" : fullName.trim();
        String normalizedPhone = phone == null ? "" : phone.trim();
        if (name.length() < 2 || name.length() > 100) {
            return false;
        }
        if (normalizedPhone.length() > 20 || (!normalizedPhone.isEmpty() && !normalizedPhone.matches("[+0-9 ()-]{8,20}"))) {
            return false;
        }
        return userDAO.updateProfile(userId, name, normalizedPhone.isEmpty() ? null : normalizedPhone);
    }

    public boolean changePassword(int userId, String currentPassword, String newPassword)
            throws SQLException, ClassNotFoundException {
        if (currentPassword == null || currentPassword.isEmpty() || newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Nhập mật khẩu hiện tại và mật khẩu mới tối thiểu 8 ký tự.");
        }
        String currentHash = userDAO.getPasswordHashByUserId(userId);
        if (currentHash == null || !PasswordUtil.verify(currentPassword, currentHash)) {
            throw new IllegalArgumentException("Mật khẩu hiện tại chưa chính xác.");
        }
        if (PasswordUtil.verify(newPassword, currentHash)) {
            throw new IllegalArgumentException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        return userDAO.updatePasswordByUserId(userId, PasswordUtil.hash(newPassword));
    }

    public boolean updateAccountStatus(int userId, String status) {
        if (!"ACTIVE".equals(status) && !"LOCKED".equals(status)) {
            return false;
        }
        return userDAO.updateUserStatus(userId, status);
    }

    public boolean manageAccountStatus(int userId, String newStatus) throws SQLException, ClassNotFoundException {
        if ("LOCKED".equals(newStatus)) return userDAO.updateManageableAccountStatus(userId, "ACTIVE", "LOCKED");
        if ("ACTIVE".equals(newStatus)) return userDAO.updateManageableAccountStatus(userId, "LOCKED", "ACTIVE");
        return false;
    }

    public boolean activatePendingAccount(int userId) throws SQLException, ClassNotFoundException {
        return userDAO.activatePendingAccount(userId);
    }

    public boolean isManageableAccount(int userId) throws SQLException, ClassNotFoundException {
        return userDAO.isManageableAccount(userId);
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
        if (newPassword.length() < 8) {
            return false;
        }
        return userDAO.updatePasswordByEmail(email, PasswordUtil.hash(newPassword));
    }
}
