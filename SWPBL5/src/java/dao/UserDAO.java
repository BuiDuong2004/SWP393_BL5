/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author ADMIN
 */
import common.DBContext;
import common.PasswordUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.User;
import model.UserDocument;

public class UserDAO {

    // Đăng nhập bằng email; username cũ được giữ lại trong DB để tương thích schema hiện tại.
    public User checkLogin(String email, String password) throws SQLException, ClassNotFoundException {
        String sql = "SELECT u.*, r.role_name FROM users u "
                + "JOIN roles r ON u.role_id = r.role_id "
                + "WHERE LOWER(u.email) = LOWER(?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && PasswordUtil.verify(password, rs.getString("password"))) {
                User user = mapUser(rs);
                if (PasswordUtil.needsUpgrade(rs.getString("password"))) {
                    updatePasswordByUserId(user.getUserId(), PasswordUtil.hash(password));
                }
                return user;
            }
        }
        return null;
    }

    /** Creates an account and its uploaded file metadata in one database transaction. */
    public int createUserWithDocuments(User user, String status, List<UserDocument> documents)
            throws SQLException, ClassNotFoundException {
        String insertUserSql = "INSERT INTO users (username, password, full_name, email, phone, role_id, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertDocSql = "INSERT INTO user_documents (user_id, document_type, storage_key, original_filename, content_type, file_size) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getPassword());
                    ps.setString(3, user.getFullName());
                    ps.setString(4, user.getEmail());
                    ps.setString(5, user.getPhone());
                    ps.setInt(6, user.getRoleId());
                    ps.setString(7, status);
                    if (ps.executeUpdate() != 1) throw new SQLException("Account insert did not create a row.");
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Could not obtain the new account ID.");
                        userId = keys.getInt(1);
                    }
                }
                if (documents != null && !documents.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(insertDocSql)) {
                        for (UserDocument document : documents) {
                            ps.setInt(1, userId);
                            ps.setString(2, document.getDocumentType());
                            ps.setString(3, document.getStorageKey());
                            ps.setString(4, document.getOriginalFilename());
                            ps.setString(5, document.getContentType());
                            ps.setLong(6, document.getFileSize());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                conn.commit();
                return userId;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public List<UserDocument> getUserDocuments(int userId) throws SQLException, ClassNotFoundException {
        List<UserDocument> documents = new ArrayList<>();
        String sql = "SELECT * FROM user_documents WHERE user_id = ? ORDER BY document_type, document_id";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) documents.add(mapUserDocument(rs));
            }
        }
        return documents;
    }

    /** Replaces all existing avatar metadata for a user and returns the previous storage keys. */
    public List<String> replaceUserAvatar(int userId, UserDocument avatar) throws SQLException, ClassNotFoundException {
        List<String> oldKeys = new ArrayList<>();
        String selectSql = "SELECT storage_key FROM user_documents WHERE user_id = ? AND document_type = 'AVATAR' FOR UPDATE";
        String deleteSql = "DELETE FROM user_documents WHERE user_id = ? AND document_type = 'AVATAR'";
        String insertSql = "INSERT INTO user_documents (user_id, document_type, storage_key, original_filename, content_type, file_size) VALUES (?, 'AVATAR', ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) { while (rs.next()) oldKeys.add(rs.getString("storage_key")); }
                }
                try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, userId);
                    ps.setString(2, avatar.getStorageKey());
                    ps.setString(3, avatar.getOriginalFilename());
                    ps.setString(4, avatar.getContentType());
                    ps.setLong(5, avatar.getFileSize());
                    ps.executeUpdate();
                }
                conn.commit();
                return oldKeys;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public UserDocument findUserDocument(int documentId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM user_documents WHERE document_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, documentId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapUserDocument(rs) : null; }
        }
    }

    private UserDocument mapUserDocument(ResultSet rs) throws SQLException {
        UserDocument doc = new UserDocument();
        doc.setDocumentId(rs.getInt("document_id"));
        doc.setUserId(rs.getInt("user_id"));
        doc.setDocumentType(rs.getString("document_type"));
        doc.setStorageKey(rs.getString("storage_key"));
        doc.setOriginalFilename(rs.getString("original_filename"));
        doc.setContentType(rs.getString("content_type"));
        doc.setFileSize(rs.getLong("file_size"));
        doc.setCreatedAt(rs.getTimestamp("created_at"));
        return doc;
    }

    public User findByEmail(String email) throws SQLException, ClassNotFoundException {
        String sql = "SELECT u.*, r.role_name FROM users u JOIN roles r ON u.role_id = r.role_id "
                + "WHERE LOWER(u.email) = LOWER(?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        }
    }

    public Integer findUserIdByEmail(String email) throws SQLException, ClassNotFoundException {
        if (email == null || email.trim().isEmpty()) return null;
        String sql = "SELECT user_id FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : null; }
        }
    }

    public String findStatusByUserId(int userId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT status FROM users WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }

    public Integer findRoleIdByUserId(int userId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT role_id FROM users WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : null; }
        }
    }

    public boolean updateManageableAccountStatus(int userId, String expectedStatus, String newStatus)
            throws SQLException, ClassNotFoundException {
        if (!("ACTIVE".equals(expectedStatus) || "LOCKED".equals(expectedStatus))
                || !("ACTIVE".equals(newStatus) || "LOCKED".equals(newStatus))) return false;
        String sql = "UPDATE users SET status = ? WHERE user_id = ? AND role_id <> 1 AND status = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus); ps.setInt(2, userId); ps.setString(3, expectedStatus);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean activatePendingAccount(int userId) throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET status = 'ACTIVE' WHERE user_id = ? AND role_id <> 1 AND status = 'PENDING'")) {
            ps.setInt(1, userId); return ps.executeUpdate() == 1;
        }
    }

    public boolean isManageableAccount(int userId) throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM users WHERE user_id = ? AND role_id <> 1")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public boolean updatePasswordByEmail(String email, String password) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE users SET password = ? WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, password);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        }
    }

    public String getPasswordHashByUserId(int userId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT password FROM users WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString("password") : null; }
        }
    }

    public boolean updatePasswordByUserId(int userId, String password) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, password);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateProfile(int userId, String fullName, String phone) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName); ps.setString(2, phone); ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countUsers() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        catch (Exception e) { e.printStackTrace(); return 0; }
    }

    public Map<String, Integer> countUsersByStatus() {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("ACTIVE", 0); counts.put("PENDING", 0); counts.put("LOCKED", 0);
        String sql = "SELECT status, COUNT(*) AS total FROM users GROUP BY status";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) counts.put(rs.getString("status"), rs.getInt("total"));
        } catch (Exception e) { e.printStackTrace(); }
        return counts;
    }

    public List<User> getUsersPage(int limit, int offset) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, r.role_name FROM users u JOIN roles r ON u.role_id = r.role_id ORDER BY u.created_at DESC, u.user_id DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit); ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapUser(rs)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. Kiểm tra username hoặc email đã tồn tại chưa
    public boolean isUserExist(String username, String email) {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            return ps.executeQuery().next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 3. Đăng ký tài khoản mới (Mặc định status = PENDING)
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, role_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setInt(6, user.getRoleId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 4. Lấy danh sách toàn bộ User cho Dashboard Admin
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, r.role_name FROM users u "
                + "JOIN roles r ON u.role_id = r.role_id "
                + "ORDER BY u.created_at DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tài khoản ADMIN được bảo vệ; các tài khoản khác không thể được nâng lên ADMIN.
    public boolean updateUserStatus(int userId, String status) {
        String sql = "UPDATE users SET status = ? WHERE user_id = ? AND role_id <> 1 AND status <> ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            ps.setString(3, status);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateUserRole(int userId, int roleId) {
        String sql = "UPDATE users SET role_id = ? WHERE user_id = ? AND role_id <> 1 AND ? BETWEEN 2 AND 6";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            ps.setInt(2, userId);
            ps.setInt(3, roleId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRoleId(rs.getInt("role_id"));
        u.setRoleName(rs.getString("role_name"));
        u.setStatus(rs.getString("status"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}
