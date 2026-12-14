package dao;

import common.AuthGuard;
import common.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Notification;

public class NotificationDAO {

    public void createNotification(Connection conn, int recipientUserId, String notifType,
            String title, String content, String refType, Integer refId) throws SQLException {
        String sql = "INSERT INTO notification (recipient_user_id, notif_type, title, content, ref_type, ref_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipientUserId);
            ps.setString(2, notifType);
            ps.setString(3, title);
            ps.setString(4, content);
            ps.setString(5, refType);
            if (refId == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, refId);
            }
            ps.executeUpdate();
        }
    }

    public void createNotification(int recipientUserId, String notifType,
            String title, String content, String refType, Integer refId)
            throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            createNotification(conn, recipientUserId, notifType, title, content, refType, refId);
        }
    }

    public List<Notification> findByRecipient(int userId, int limit)
            throws SQLException, ClassNotFoundException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT id, recipient_user_id, notif_type, title, content, ref_type, ref_id, "
                + "is_read, created_at, read_at "
                + "FROM notification WHERE recipient_user_id = ? "
                + "ORDER BY is_read ASC, created_at DESC LIMIT ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setId(rs.getInt("id"));
                    n.setRecipientUserId(rs.getInt("recipient_user_id"));
                    n.setNotifType(rs.getString("notif_type"));
                    n.setTitle(rs.getString("title"));
                    n.setContent(rs.getString("content"));
                    n.setRefType(rs.getString("ref_type"));
                    int ref = rs.getInt("ref_id");
                    n.setRefId(rs.wasNull() ? null : ref);
                    n.setRead(rs.getBoolean("is_read"));
                    n.setCreatedAt(AuthGuard.readTimestamp(rs, "created_at"));
                    n.setReadAt(AuthGuard.readTimestamp(rs, "read_at"));
                    list.add(n);
                }
            }
        }
        return list;
    }

    public int countUnread(int userId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM notification WHERE recipient_user_id = ? AND is_read = 0";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void markAsRead(int notifId, int userId) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE notification SET is_read = 1, read_at = NOW() "
                + "WHERE id = ? AND recipient_user_id = ? AND is_read = 0";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notifId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void markAllAsRead(int userId) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE notification SET is_read = 1, read_at = NOW() "
                + "WHERE recipient_user_id = ? AND is_read = 0";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }
}
