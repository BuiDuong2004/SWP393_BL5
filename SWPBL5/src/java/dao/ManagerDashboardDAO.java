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

/** Read-only aggregate queries for the Manager operations dashboard. */
public class ManagerDashboardDAO {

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
