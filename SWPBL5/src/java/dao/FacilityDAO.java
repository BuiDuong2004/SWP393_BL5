package dao;

import java.sql.*;
import java.util.*;

/**
 * Tầng DAO thực thi các câu truy vấn JDBC trên các bảng room, bed, patient, patient_assignment, staff và users.
 */
public class FacilityDAO {
    /** Thực thi câu lệnh SELECT và ánh xạ mỗi dòng ResultSet thành Map (theo alias cột) để truyền lên Service/JSP. */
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

    /** Thực thi các câu lệnh thay đổi dữ liệu (INSERT, UPDATE, DELETE) và trả về số dòng bị ảnh hưởng. */
    public int update(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, values);
            return ps.executeUpdate();
        }
    }

    /** Gán lần lượt tham số vào các vị trí '?' trong PreparedStatement để tránh SQL Injection. */
    private void bind(PreparedStatement ps, Object[] values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
    }

    /** Lấy danh sách toàn bộ phòng (giữ tương thích cho Admin và test tích hợp). */
    public List<Map<String, Object>> rooms(Connection c) throws SQLException {
        return rooms(c, false);
    }

    /**
     * Lấy danh sách phòng (tùy chọn chỉ lấy PATIENT_ROOM - Phòng chăm sóc),
     * kèm bedCount, occupiedCount, availableCount và maintenanceCount.
     */
    public List<Map<String, Object>> rooms(Connection c, boolean onlyPatientRooms) throws SQLException {
        return query(c, "SELECT r.id, r.room_code AS roomCode, r.name, r.room_type AS roomType, "
                + "r.floor_no AS floorNo, r.capacity, r.status, COUNT(b.id) AS bedCount, "
                + "COALESCE(SUM(pa.id IS NOT NULL), 0) AS occupiedCount, "
                + "COALESCE(SUM(br.bed_id IS NOT NULL), 0) AS reservedCount, "
                + "COALESCE(SUM(b.status = 'AVAILABLE' AND pa.id IS NULL "
                + "AND r.status = 'ACTIVE' AND r.room_type = 'PATIENT_ROOM'), 0) AS availableCount, "
                + "COALESCE(SUM(b.status = 'MAINTENANCE'), 0) AS maintenanceCount "
                + "FROM room r LEFT JOIN bed b ON b.room_id = r.id "
                + "LEFT JOIN bed_reservation br ON br.bed_id = b.id "
                + "LEFT JOIN patient_assignment pa ON pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL "
                + "WHERE (? = 0 OR r.room_type = 'PATIENT_ROOM') "
                + "GROUP BY r.id ORDER BY r.floor_no, r.room_code", onlyPatientRooms ? 1 : 0);
    }

    /** Lấy danh sách giường (giữ tương thích cho Admin và test tích hợp). */
    public List<Map<String, Object>> beds(Connection c, int roomId, String status) throws SQLException {
        return beds(c, roomId, status, false);
    }

    /**
     * Lấy danh sách giường (lọc tùy chọn theo roomId, status và chỉ phòng PATIENT_ROOM),
     * nối thêm thông tin phòng và bệnh nhân đang nằm (nếu có phân công BED với to_date IS NULL).
     */
    public List<Map<String, Object>> beds(Connection c, int roomId, String status, boolean onlyPatientRooms) throws SQLException {
        return query(c, "SELECT b.id, b.room_id AS roomId, b.bed_number AS bedNumber, "
                + "CASE WHEN br.bed_id IS NOT NULL THEN 'RESERVED' ELSE b.status END AS status, "
                + "br.family_request_id AS reservationRequestId, fr.patient_name AS reservationPatientName, "
                + "r.room_code AS roomCode, r.name AS roomName, r.status AS roomStatus, r.room_type AS roomType, "
                + "pa.id AS assignmentId, pa.from_date AS fromDate, p.id AS patientId, "
                + "p.patient_code AS patientCode, p.full_name AS patientName "
                + "FROM bed b JOIN room r ON r.id = b.room_id "
                + "LEFT JOIN bed_reservation br ON br.bed_id = b.id "
                + "LEFT JOIN family_request fr ON fr.id = br.family_request_id "
                + "LEFT JOIN patient_assignment pa ON pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL "
                + "LEFT JOIN patient p ON p.id = pa.patient_id "
                + "WHERE (? = 0 OR r.id = ?) AND (? = '' OR CASE WHEN br.bed_id IS NOT NULL THEN 'RESERVED' ELSE b.status END = ?) "
                + "AND (? = 0 OR r.room_type = 'PATIENT_ROOM') "
                + "ORDER BY r.room_code, b.bed_number",
                roomId, roomId, status, status, onlyPatientRooms ? 1 : 0);
    }

    /** Lấy danh sách bệnh nhân đang nội trú (ADMITTED) nhưng chưa được gán giường hiện tại (dùng cho modal Bố trí). */
    public List<Map<String, Object>> unassignedPatients(Connection c) throws SQLException {
        return query(c, "SELECT p.id, p.patient_code AS patientCode, p.full_name AS fullName FROM patient p "
                + "WHERE p.admission_status = 'ADMITTED' AND NOT EXISTS (SELECT 1 FROM patient_assignment pa "
                + "WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL) ORDER BY p.full_name");
    }

    /** Truy vấn lịch sử phân công giường (giữ tương thích cho Admin và test tích hợp). */
    public List<Map<String, Object>> history(Connection c, int roomId, String patientSearch, int page) throws SQLException {
        return history(c, roomId, patientSearch, page, false);
    }

    /**
     * Truy vấn lịch sử bố trí/chuyển/giải phóng giường (assign_type = 'BED'), lọc theo phòng và mã/tên bệnh nhân.
     * Lấy 51 bản ghi mỗi trang (LIMIT 51) để tầng Service biết còn trang tiếp theo hay không.
     */
    public List<Map<String, Object>> history(Connection c, int roomId, String patientSearch, int page, boolean onlyPatientRooms) throws SQLException {
        return query(c, "SELECT pa.id, pa.patient_id AS patientId, p.patient_code AS patientCode, p.full_name AS patientName, "
                + "r.room_code AS roomCode, b.bed_number AS bedNumber, pa.from_date AS fromDate, pa.to_date AS toDate, "
                + "pa.note, u.full_name AS assignedBy "
                + "FROM patient_assignment pa JOIN patient p ON p.id = pa.patient_id "
                + "JOIN bed b ON b.id = pa.bed_id JOIN room r ON r.id = b.room_id "
                + "LEFT JOIN staff s ON s.id = pa.assigned_by LEFT JOIN users u ON u.user_id = s.user_id "
                + "WHERE pa.assign_type = 'BED' AND (? = 0 OR r.id = ?) "
                + "AND (? = 0 OR r.room_type = 'PATIENT_ROOM') "
                + "AND (? = '' OR LOCATE(?, p.patient_code) > 0 OR LOCATE(?, p.full_name) > 0) "
                + "ORDER BY pa.id DESC LIMIT 51 OFFSET ?", roomId, roomId, onlyPatientRooms ? 1 : 0,
                patientSearch, patientSearch, patientSearch, (page - 1) * 50);
    }

    /** Lấy danh sách nhân sự đang phụ trách từng phòng (nếu bảng room_staff đã được tạo). */
    public List<Map<String, Object>> activeRoomStaffIfAvailable(Connection c) throws SQLException {
        List<Map<String, Object>> exists = query(c,
                "SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'room_staff'");
        if (exists.isEmpty()) return Collections.emptyList();
        return query(c, "SELECT rs.room_id AS roomId, rs.staff_role AS staffRole, u.full_name AS fullName "
                + "FROM room_staff rs JOIN staff s ON s.id = rs.staff_id JOIN users u ON u.user_id = s.user_id "
                + "WHERE rs.to_date IS NULL ORDER BY rs.room_id, FIELD(rs.staff_role,'DOCTOR','NURSE','CAREGIVER')");
    }
}
