package dao;

import common.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import model.UserDocument;

/** Read-only aggregate queries for the Manager operations dashboard. */
public class ManagerDashboardDAO {

    public Map<String, Object> careTaskSummary(LocalDate from, LocalDate to) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(status='DONE'),0) AS done, COALESCE(SUM(status='PENDING'),0) AS pending, "
                + "COALESCE(SUM(status='IN_PROGRESS'),0) AS in_progress, "
                + "COALESCE(SUM(status IN ('MISSED','REFUSED')),0) AS exceptions "
                + "FROM care_task WHERE scheduled_at >= ? AND scheduled_at < ?";
        return one(sql, java.sql.Timestamp.valueOf(from.atStartOfDay()), java.sql.Timestamp.valueOf(to.atStartOfDay()));
    }

    public Map<String, Object> healthRecordSummary(LocalDate from, LocalDate to) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) AS total, COALESCE(SUM(is_abnormal=1),0) AS abnormal "
                + "FROM health_record WHERE recorded_at >= ? AND recorded_at < ?";
        return one(sql, java.sql.Timestamp.valueOf(from.atStartOfDay()), java.sql.Timestamp.valueOf(to.atStartOfDay()));
    }

    public List<Map<String, Object>> workload(LocalDate from, LocalDate to) throws SQLException, ClassNotFoundException {
        String sql = "SELECT s.id AS staffId, u.full_name AS staffName, r.role_name AS roleName, COUNT(t.id) AS assigned, "
                + "COALESCE(SUM(t.status='DONE'),0) AS done, COALESCE(SUM(t.status IN ('MISSED','REFUSED')),0) AS exceptions "
                + "FROM care_task t JOIN staff s ON s.id=t.assigned_staff_id JOIN users u ON u.user_id=s.user_id "
                + "JOIN roles r ON r.role_id=u.role_id WHERE t.scheduled_at >= ? AND t.scheduled_at < ? "
                + "GROUP BY s.id,u.full_name,r.role_name ORDER BY assigned DESC,u.full_name LIMIT 10";
        return many(sql, java.sql.Timestamp.valueOf(from.atStartOfDay()), java.sql.Timestamp.valueOf(to.atStartOfDay()));
    }

    public List<Map<String, Object>> taskTrend(LocalDate from, LocalDate to) throws SQLException, ClassNotFoundException {
        String sql = "SELECT DATE_FORMAT(scheduled_at,'%Y-%m') AS monthKey, COUNT(*) AS total, "
                + "COALESCE(SUM(status='DONE'),0) AS done FROM care_task "
                + "WHERE scheduled_at >= ? AND scheduled_at < ? GROUP BY DATE_FORMAT(scheduled_at,'%Y-%m') ORDER BY monthKey";
        return many(sql, java.sql.Timestamp.valueOf(from.atStartOfDay()), java.sql.Timestamp.valueOf(to.atStartOfDay()));
    }

    public List<Map<String, Object>> healthTrend(LocalDate from, LocalDate to) throws SQLException, ClassNotFoundException {
        String sql = "SELECT DATE_FORMAT(recorded_at,'%Y-%m') AS monthKey, COUNT(*) AS total, "
                + "COALESCE(SUM(is_abnormal=1),0) AS abnormal FROM health_record "
                + "WHERE recorded_at >= ? AND recorded_at < ? GROUP BY DATE_FORMAT(recorded_at,'%Y-%m') ORDER BY monthKey";
        return many(sql, java.sql.Timestamp.valueOf(from.atStartOfDay()), java.sql.Timestamp.valueOf(to.atStartOfDay()));
    }

    public List<Map<String, Object>> staffProfiles() throws SQLException, ClassNotFoundException {
        String sql = "SELECT s.id AS staffId,u.user_id AS userId,u.full_name AS fullName,u.email,u.phone,u.status AS accountStatus, "
                + "r.role_name AS roleName,s.employment_status AS employmentStatus,ud.document_id AS documentId, "
                + "ud.document_type AS documentType,ud.original_filename AS originalFilename "
                + "FROM staff s JOIN users u ON u.user_id=s.user_id JOIN roles r ON r.role_id=u.role_id "
                + "LEFT JOIN user_documents ud ON ud.user_id=u.user_id "
                + "WHERE r.role_name IN ('MANAGER','DOCTOR','NURSE','CAREGIVER') "
                + "ORDER BY FIELD(r.role_name,'DOCTOR','NURSE','CAREGIVER','MANAGER'),u.full_name,ud.document_type,ud.document_id";
        return many(sql);
    }

    public UserDocument staffDocument(int documentId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT ud.* FROM user_documents ud JOIN staff s ON s.user_id=ud.user_id "
                + "JOIN users u ON u.user_id=s.user_id JOIN roles r ON r.role_id=u.role_id "
                + "WHERE ud.document_id=? AND r.role_name IN ('MANAGER','DOCTOR','NURSE','CAREGIVER')";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                UserDocument doc = new UserDocument();
                doc.setDocumentId(rs.getInt("document_id")); doc.setUserId(rs.getInt("user_id"));
                doc.setDocumentType(rs.getString("document_type")); doc.setStorageKey(rs.getString("storage_key"));
                doc.setOriginalFilename(rs.getString("original_filename")); doc.setContentType(rs.getString("content_type"));
                doc.setFileSize(rs.getLong("file_size")); doc.setCreatedAt(rs.getTimestamp("created_at"));
                return doc;
            }
        }
    }

    private Map<String, Object> one(String sql, Object... params) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> rows = many(sql, params);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    private List<Map<String, Object>> many(String sql, Object... params) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public Map<String, Object> accountSummary() throws SQLException, ClassNotFoundException {
        Map<String, Object> summary = new LinkedHashMap<>();
        String statusSql = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(status = 'ACTIVE'), 0) AS active, "
                + "COALESCE(SUM(status = 'PENDING'), 0) AS pending, "
                + "COALESCE(SUM(status = 'LOCKED'), 0) AS locked "
                + "FROM users";
        String roleSql = "SELECT r.role_name, COUNT(u.user_id) AS account_count "
                + "FROM roles r LEFT JOIN users u ON u.role_id = r.role_id "
                + "GROUP BY r.role_id, r.role_name ORDER BY r.role_id";
        try (Connection c = DBContext.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(statusSql); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.put("total", rs.getInt("total"));
                    summary.put("active", rs.getInt("active"));
                    summary.put("pending", rs.getInt("pending"));
                    summary.put("locked", rs.getInt("locked"));
                }
            }
            List<Map<String, Object>> roles = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(roleSql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> role = new LinkedHashMap<>();
                    role.put("name", rs.getString("role_name"));
                    role.put("count", rs.getInt("account_count"));
                    roles.add(role);
                }
            }
            summary.put("roles", roles);
        }
        return summary;
    }

    public Map<String, Object> roomSummary() throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) AS room_count, "
                + "COALESCE(SUM(bed_count > 0), 0) AS rooms_with_beds, "
                + "COALESCE(SUM(bed_count > 0 AND occupied_count = bed_count), 0) AS full_rooms, "
                + "COALESCE(SUM(bed_count), 0) AS total_beds, "
                + "COALESCE(SUM(occupied_count), 0) AS occupied_beds "
                + "FROM (SELECT r.id, "
                + "COUNT(CASE WHEN b.status IN ('AVAILABLE', 'OCCUPIED') THEN 1 END) AS bed_count, "
                + "COUNT(CASE WHEN b.status IN ('AVAILABLE', 'OCCUPIED') AND "
                + "(b.status = 'OCCUPIED' OR EXISTS (SELECT 1 FROM patient_assignment pa "
                + "WHERE pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL)) THEN 1 END) AS occupied_count "
                + "FROM room r LEFT JOIN bed b ON b.room_id = r.id "
                + "WHERE r.room_type = 'PATIENT_ROOM' AND r.status = 'ACTIVE' GROUP BY r.id) room_usage";
        Map<String, Object> summary = new LinkedHashMap<>();
        try (Connection c = DBContext.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                summary.put("roomCount", rs.getInt("room_count"));
                summary.put("roomsWithBeds", rs.getInt("rooms_with_beds"));
                summary.put("fullRooms", rs.getInt("full_rooms"));
                summary.put("totalBeds", rs.getInt("total_beds"));
                summary.put("occupiedBeds", rs.getInt("occupied_beds"));
            }
        }
        return summary;
    }
}
