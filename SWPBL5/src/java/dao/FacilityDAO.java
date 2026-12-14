package dao;

import java.sql.*;
import java.util.*;

/** JDBC queries for the existing room, bed and patient_assignment schema. */
public class FacilityDAO {
    public List<Map<String, Object>> query(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, values);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = new ArrayList<>();
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        row.put(meta.getColumnLabel(i), rs.getObject(i));
                    }
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    public int update(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, values);
            return ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Object[] values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
    }

    public List<Map<String, Object>> rooms(Connection c) throws SQLException {
        return query(c, "SELECT r.id, r.room_code AS roomCode, r.name, r.room_type AS roomType, "
                + "r.floor_no AS floorNo, r.capacity, r.status, COUNT(b.id) AS bedCount, "
                + "COALESCE(SUM(b.status = 'OCCUPIED' OR pa.id IS NOT NULL), 0) AS occupiedCount, "
                + "COALESCE(SUM(b.status = 'AVAILABLE' AND pa.id IS NULL "
                + "AND r.status = 'ACTIVE' AND r.room_type = 'PATIENT_ROOM'), 0) AS availableCount "
                + "FROM room r LEFT JOIN bed b ON b.room_id = r.id "
                + "LEFT JOIN patient_assignment pa ON pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL "
                + "GROUP BY r.id ORDER BY r.floor_no, r.room_code");
    }

    public List<Map<String, Object>> beds(Connection c, int roomId, String status) throws SQLException {
        return query(c, "SELECT b.id, b.room_id AS roomId, b.bed_number AS bedNumber, b.status, "
                + "r.room_code AS roomCode, r.name AS roomName, r.status AS roomStatus, r.room_type AS roomType, "
                + "pa.id AS assignmentId, pa.from_date AS fromDate, p.id AS patientId, "
                + "p.patient_code AS patientCode, p.full_name AS patientName "
                + "FROM bed b JOIN room r ON r.id = b.room_id "
                + "LEFT JOIN patient_assignment pa ON pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL "
                + "LEFT JOIN patient p ON p.id = pa.patient_id "
                + "WHERE (? = 0 OR r.id = ?) AND (? = '' OR b.status = ?) ORDER BY r.room_code, b.bed_number",
                roomId, roomId, status, status);
    }

    public List<Map<String, Object>> unassignedPatients(Connection c) throws SQLException {
        return query(c, "SELECT p.id, p.patient_code AS patientCode, p.full_name AS fullName FROM patient p "
                + "WHERE p.admission_status = 'ADMITTED' AND NOT EXISTS (SELECT 1 FROM patient_assignment pa "
                + "WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL) ORDER BY p.full_name");
    }

    public List<Map<String, Object>> history(Connection c, int roomId, String patientSearch, int page) throws SQLException {
        return query(c, "SELECT pa.id, pa.patient_id AS patientId, p.patient_code AS patientCode, p.full_name AS patientName, "
                + "r.room_code AS roomCode, b.bed_number AS bedNumber, pa.from_date AS fromDate, pa.to_date AS toDate, "
                + "pa.note, u.full_name AS assignedBy "
                + "FROM patient_assignment pa JOIN patient p ON p.id = pa.patient_id "
                + "JOIN bed b ON b.id = pa.bed_id JOIN room r ON r.id = b.room_id "
                + "LEFT JOIN staff s ON s.id = pa.assigned_by LEFT JOIN users u ON u.user_id = s.user_id "
                + "WHERE pa.assign_type = 'BED' AND (? = 0 OR r.id = ?) "
                + "AND (? = '' OR LOCATE(?, p.patient_code) > 0 OR LOCATE(?, p.full_name) > 0) "
                + "ORDER BY pa.id DESC LIMIT 51 OFFSET ?", roomId, roomId,
                patientSearch, patientSearch, patientSearch, (page - 1) * 50);
    }
}
