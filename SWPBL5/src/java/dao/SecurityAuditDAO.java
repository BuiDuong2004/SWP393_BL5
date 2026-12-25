package dao;

import common.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SecurityAuditDAO {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");

    public void insertLogin(Integer userId, String email, String ip, String userAgent,
            String status, String reason) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO login_history (user_id, attempted_email, ip_address, user_agent, status, failure_reason) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId == null) ps.setNull(1, java.sql.Types.INTEGER); else ps.setInt(1, userId);
            ps.setString(2, email); ps.setString(3, ip); ps.setString(4, userAgent);
            ps.setString(5, status); ps.setString(6, reason); ps.executeUpdate();
        }
    }

    public void insertEvent(Integer userId, String role, String action, String resourceType,
            String resourceId, String method, String ip, String userAgent, String status, String details)
            throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO audit_logs (user_id, actor_role, action, resource_type, resource_id, http_method, "
                + "ip_address, user_agent, status, details) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId == null) ps.setNull(1, java.sql.Types.INTEGER); else ps.setInt(1, userId);
            ps.setString(2, role); ps.setString(3, action); ps.setString(4, resourceType);
            ps.setString(5, resourceId); ps.setString(6, method); ps.setString(7, ip);
            ps.setString(8, userAgent); ps.setString(9, status); ps.setString(10, details); ps.executeUpdate();
        }
    }

    public List<Map<String, Object>> loginHistory(String search, String status, LocalDate from,
            LocalDate to, int limit, int offset) throws SQLException, ClassNotFoundException {
        StringBuilder sql = new StringBuilder("SELECT lh.login_id, lh.user_id, COALESCE(u.email, lh.attempted_email) AS account, "
                + "lh.attempted_email, lh.ip_address, lh.user_agent, lh.status, lh.failure_reason, lh.created_at "
                + "FROM login_history lh LEFT JOIN users u ON u.user_id = lh.user_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (search != null && !search.isEmpty()) { sql.append(" AND (lh.attempted_email LIKE ? OR u.username LIKE ? OR u.email LIKE ? OR u.full_name LIKE ?)"); String q = "%" + search + "%"; args.add(q); args.add(q); args.add(q); args.add(q); }
        if (status != null && !status.isEmpty()) { sql.append(" AND lh.status = ?"); args.add(status); }
        if (from != null) { sql.append(" AND lh.created_at >= ?"); args.add(vietnamMidnightUtc(from)); }
        if (to != null) { sql.append(" AND lh.created_at < ?"); args.add(vietnamMidnightUtc(to.plusDays(1))); }
        sql.append(" ORDER BY lh.created_at DESC, lh.login_id DESC LIMIT ? OFFSET ?"); args.add(limit); args.add(offset);
        return query(sql.toString(), args);
    }

    public int countLoginHistory(String search, String status, LocalDate from, LocalDate to)
            throws SQLException, ClassNotFoundException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM login_history lh LEFT JOIN users u ON u.user_id = lh.user_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (search != null && !search.isEmpty()) { sql.append(" AND (lh.attempted_email LIKE ? OR u.username LIKE ? OR u.email LIKE ? OR u.full_name LIKE ?)"); String q = "%" + search + "%"; args.add(q); args.add(q); args.add(q); args.add(q); }
        if (status != null && !status.isEmpty()) { sql.append(" AND lh.status = ?"); args.add(status); }
        if (from != null) { sql.append(" AND lh.created_at >= ?"); args.add(vietnamMidnightUtc(from)); }
        if (to != null) { sql.append(" AND lh.created_at < ?"); args.add(vietnamMidnightUtc(to.plusDays(1))); }
        return count(sql.toString(), args);
    }

    public List<Map<String, Object>> auditHistory(String search, String action, String status,
            LocalDate from, LocalDate to, int limit, int offset) throws SQLException, ClassNotFoundException {
        StringBuilder sql = new StringBuilder("SELECT a.log_id, a.user_id, COALESCE(u.full_name, u.email, '—') AS actor, "
                + "a.actor_role, a.action, a.resource_type, a.resource_id, a.http_method, a.ip_address, "
                + "a.user_agent, a.status, a.details, a.created_at FROM audit_logs a LEFT JOIN users u ON u.user_id = a.user_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        appendAuditFilters(sql, args, search, action, status, from, to);
        sql.append(" ORDER BY a.created_at DESC, a.log_id DESC LIMIT ? OFFSET ?"); args.add(limit); args.add(offset);
        return query(sql.toString(), args);
    }

    public int countAuditHistory(String search, String action, String status, LocalDate from, LocalDate to)
            throws SQLException, ClassNotFoundException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM audit_logs a LEFT JOIN users u ON u.user_id = a.user_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        appendAuditFilters(sql, args, search, action, status, from, to);
        return count(sql.toString(), args);
    }

    private static void appendAuditFilters(StringBuilder sql, List<Object> args, String search,
            String action, String status, LocalDate from, LocalDate to) {
        if (search != null && !search.isEmpty()) { sql.append(" AND (u.full_name LIKE ? OR u.email LIKE ? OR u.username LIKE ? OR a.resource_id LIKE ?)"); String q = "%" + search + "%"; args.add(q); args.add(q); args.add(q); args.add(q); }
        if (action != null && !action.isEmpty()) { sql.append(" AND a.action = ?"); args.add(action); }
        if (status != null && !status.isEmpty()) { sql.append(" AND a.status = ?"); args.add(status); }
        if (from != null) { sql.append(" AND a.created_at >= ?"); args.add(vietnamMidnightUtc(from)); }
        if (to != null) { sql.append(" AND a.created_at < ?"); args.add(vietnamMidnightUtc(to.plusDays(1))); }
    }

    private static int count(String sql, List<Object> args) throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    private static List<Map<String, Object>> query(String sql, List<Object> args) throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args); try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = new ArrayList<>();
                int n = rs.getMetaData().getColumnCount();
                while (rs.next()) { Map<String, Object> row = new LinkedHashMap<>(); for (int i = 1; i <= n; i++) row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i)); rows.add(row); }
                return rows;
            }
        }
    }

    private static void bind(PreparedStatement ps, List<Object> args) throws SQLException {
        for (int i = 0; i < args.size(); i++) {
            Object value = args.get(i);
            if (value instanceof Timestamp) ps.setTimestamp(i + 1, (Timestamp) value, Calendar.getInstance(TimeZone.getTimeZone("UTC")));
            else ps.setObject(i + 1, value);
        }
    }

    private static Timestamp vietnamMidnightUtc(LocalDate date) {
        LocalDateTime utc = date.atStartOfDay(VIETNAM).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        return Timestamp.from(utc.toInstant(ZoneOffset.UTC));
    }
}
