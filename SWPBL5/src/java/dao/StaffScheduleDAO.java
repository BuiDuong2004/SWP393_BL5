package dao;

import java.sql.*;
import java.util.*;

/**
 * Tầng DAO cho phân công nhân viên theo phòng (room_staff), lịch trực 3 ca (work_shift),
 * nguyện vọng nghỉ phép (shift_leave_preference) và đổi ca (shift_swap_request).
 */
public class StaffScheduleDAO {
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

    /** Kiểm tra các bảng mở rộng (room_staff, shift_week_schedule...) đã được tạo chưa. */
    public boolean hasRequiredTables(Connection c) throws SQLException {
        List<Map<String, Object>> rows = query(c,
                "SELECT COUNT(*) AS n FROM information_schema.tables "
                + "WHERE table_schema = DATABASE() "
                + "AND table_name IN ('room_staff','shift_week_schedule','shift_leave_preference','shift_swap_request')");
        return !rows.isEmpty() && ((Number) rows.get(0).get("n")).intValue() == 4;
    }

    /** Danh sách nhân viên y tế (DOCTOR, NURSE, CAREGIVER) kèm tải bệnh nhân đang phụ trách. */
    public List<Map<String, Object>> medicalStaff(Connection c) throws SQLException {
        return query(c, "SELECT s.id, s.user_id AS userId, s.staff_code AS staffCode, s.job_title AS jobTitle, "
                + "s.specialty, s.license_no AS licenseNo, s.max_patients AS maxPatients, "
                + "s.employment_status AS employmentStatus, u.full_name AS fullName, u.email, u.status AS userStatus, "
                + "r.role_name AS roleName, "
                + "(SELECT COUNT(*) FROM patient_assignment pa WHERE pa.staff_id = s.id AND pa.to_date IS NULL "
                + " AND pa.assign_type IN ('DOCTOR','NURSE','CAREGIVER')) AS currentPatients "
                + "FROM staff s JOIN users u ON u.user_id = s.user_id JOIN roles r ON r.role_id = u.role_id "
                + "WHERE r.role_name IN ('DOCTOR','NURSE','CAREGIVER') "
                + "ORDER BY FIELD(r.role_name,'DOCTOR','NURSE','CAREGIVER'), u.full_name");
    }

    /** Danh sách phòng chăm sóc kèm thông tin bệnh nhân đang nằm và nhân sự phụ trách hiện tại. */
    public List<Map<String, Object>> careRoomsWithStaff(Connection c) throws SQLException {
        return query(c, "SELECT r.id, r.room_code AS roomCode, r.name, r.floor_no AS floorNo, r.capacity, r.status, "
                + "(SELECT COUNT(*) FROM bed b WHERE b.room_id = r.id) AS bedCount, "
                + "(SELECT COUNT(*) FROM patient_assignment pa JOIN bed b ON b.id = pa.bed_id "
                + " WHERE b.room_id = r.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL) AS patientCount, "
                + "MAX(CASE WHEN rs.staff_role = 'DOCTOR' THEN rs.staff_id END) AS doctorId, "
                + "MAX(CASE WHEN rs.staff_role = 'DOCTOR' THEN u.full_name END) AS doctorName, "
                + "MAX(CASE WHEN rs.staff_role = 'NURSE' THEN rs.staff_id END) AS nurseId, "
                + "MAX(CASE WHEN rs.staff_role = 'NURSE' THEN u.full_name END) AS nurseName, "
                + "MAX(CASE WHEN rs.staff_role = 'CAREGIVER' THEN rs.staff_id END) AS caregiverId, "
                + "MAX(CASE WHEN rs.staff_role = 'CAREGIVER' THEN u.full_name END) AS caregiverName "
                + "FROM room r "
                + "LEFT JOIN room_staff rs ON rs.room_id = r.id AND rs.to_date IS NULL "
                + "LEFT JOIN staff s ON s.id = rs.staff_id "
                + "LEFT JOIN users u ON u.user_id = s.user_id "
                + "WHERE r.room_type = 'PATIENT_ROOM' "
                + "GROUP BY r.id ORDER BY r.floor_no, r.room_code");
    }

    /** Lịch sử phân công nhân viên theo phòng gần nhất. */
    public List<Map<String, Object>> roomStaffHistory(Connection c) throws SQLException {
        return query(c, "SELECT rs.id, r.room_code AS roomCode, r.name AS roomName, rs.staff_role AS staffRole, "
                + "u.full_name AS staffName, s.staff_code AS staffCode, rs.from_date AS fromDate, rs.to_date AS toDate, "
                + "rs.note, ua.full_name AS assignedByName "
                + "FROM room_staff rs "
                + "JOIN room r ON r.id = rs.room_id "
                + "JOIN staff s ON s.id = rs.staff_id "
                + "JOIN users u ON u.user_id = s.user_id "
                + "LEFT JOIN staff sa ON sa.id = rs.assigned_by "
                + "LEFT JOIN users ua ON ua.user_id = sa.user_id "
                + "ORDER BY rs.id DESC LIMIT 60");
    }

    /** Lấy danh sách ca trực trong khoảng [fromDate, toDate]. */
    public List<Map<String, Object>> shiftsBetween(Connection c, java.sql.Date fromDate, java.sql.Date toDate) throws SQLException {
        return query(c, "SELECT ws.id, ws.staff_id AS staffId, ws.shift_date AS shiftDate, ws.shift_type AS shiftType, "
                + "ws.start_time AS startTime, ws.end_time AS endTime, ws.status, ws.note, "
                + "CASE WHEN ws.shift_type = 'NIGHT' AND ws.status IN ('SCHEDULED','WORKING','DONE','COMPLETED') "
                + " THEN DATE_ADD(ws.shift_date, INTERVAL 1 DAY) END AS restDate, "
                + "u.full_name AS staffName, s.staff_code AS staffCode, r.role_name AS roleName, "
                + "u.status AS userStatus, s.employment_status AS employmentStatus, "
                + "EXISTS (SELECT 1 FROM shift_swap_request sr WHERE sr.status IN ('PENDING_PEER','PENDING_MANAGER') "
                + " AND (sr.requester_shift_id = ws.id OR sr.target_shift_id = ws.id)) AS swapPending, "
                + "(SELECT GROUP_CONCAT(DISTINCT rm.room_code ORDER BY rm.room_code SEPARATOR ', ') "
                + " FROM room_staff rs JOIN room rm ON rm.id = rs.room_id "
                + " WHERE rs.staff_id = ws.staff_id AND rs.from_date <= ws.shift_date "
                + " AND (rs.to_date IS NULL OR rs.to_date > ws.shift_date)) AS roomCodes "
                + "FROM work_shift ws "
                + "JOIN staff s ON s.id = ws.staff_id "
                + "JOIN users u ON u.user_id = s.user_id "
                + "JOIN roles r ON r.role_id = u.role_id "
                + "WHERE ws.shift_date BETWEEN ? AND ? "
                + "ORDER BY ws.shift_date, FIELD(ws.shift_type,'MORNING','AFTERNOON','NIGHT'), "
                + "FIELD(r.role_name,'DOCTOR','NURSE','CAREGIVER'), u.full_name",
                fromDate, toDate);
    }

    /** Phân phòng và nghỉ phép theo từng ngày hành chính, không tạo ca trực trong work_shift. */
    public List<Map<String, Object>> officeDays(Connection c, java.sql.Date monday, Integer staffId) throws SQLException {
        return query(c, "SELECT d.workDate, s.id AS staffId, u.full_name AS staffName, r.role_name AS roleName, "
                + "EXISTS (SELECT 1 FROM shift_leave_preference lv WHERE lv.staff_id = s.id "
                + " AND lv.leave_date = d.workDate AND lv.status = 'APPROVED' "
                + " AND lv.shift_type IN ('ALL_DAY','MORNING')) AS onLeave, "
                + "(SELECT GROUP_CONCAT(DISTINCT rm.room_code ORDER BY rm.room_code SEPARATOR ', ') "
                + " FROM room_staff rs JOIN room rm ON rm.id = rs.room_id "
                + " WHERE rs.staff_id = s.id AND rs.from_date <= d.workDate "
                + " AND (rs.to_date IS NULL OR rs.to_date > d.workDate)) AS roomCodes "
                + "FROM (SELECT DATE_ADD(CAST(? AS DATE), INTERVAL offsets.n DAY) AS workDate "
                + " FROM (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4) offsets) d "
                + "CROSS JOIN staff s JOIN users u ON u.user_id = s.user_id JOIN roles r ON r.role_id = u.role_id "
                + "WHERE u.status = 'ACTIVE' AND s.employment_status = 'WORKING' "
                + "AND (s.hire_date IS NULL OR s.hire_date <= d.workDate) "
                + "AND r.role_name IN ('DOCTOR','NURSE','CAREGIVER') AND (? IS NULL OR s.id = ?) "
                + "ORDER BY d.workDate, FIELD(r.role_name,'DOCTOR','NURSE','CAREGIVER'), u.full_name, s.id",
                monday, staffId, staffId);
    }

    /** Night duty grants the following morning off, including weekday room duty. */
    public List<Map<String, Object>> nightRestMornings(Connection c, java.sql.Date fromDate,
            java.sql.Date toDate, Integer staffId) throws SQLException {
        return query(c, "SELECT ws.id AS nightShiftId, ws.staff_id AS staffId, "
                + "ws.shift_date AS nightDate, DATE_ADD(ws.shift_date, INTERVAL 1 DAY) AS restDate, "
                + "u.full_name AS staffName, r.role_name AS roleName, "
                + "rm.room_code AS roomCode, rm.name AS roomName "
                + "FROM work_shift ws "
                + "JOIN staff s ON s.id = ws.staff_id JOIN users u ON u.user_id = s.user_id "
                + "JOIN roles r ON r.role_id = u.role_id "
                + "LEFT JOIN room_staff rs ON rs.staff_id = ws.staff_id "
                + " AND rs.from_date <= DATE_ADD(ws.shift_date, INTERVAL 1 DAY) "
                + " AND (rs.to_date IS NULL OR rs.to_date > DATE_ADD(ws.shift_date, INTERVAL 1 DAY)) "
                + "LEFT JOIN room rm ON rm.id = rs.room_id "
                + "WHERE ws.shift_type = 'NIGHT' AND ws.status IN ('SCHEDULED','WORKING','DONE','COMPLETED') "
                + "AND ws.shift_date BETWEEN ? AND ? AND (? IS NULL OR ws.staff_id = ?) "
                + "ORDER BY ws.shift_date, u.full_name, rm.room_code",
                fromDate, toDate, staffId, staffId);
    }

    /** Lấy danh sách nguyện vọng nghỉ phép (lọc tùy chọn theo staffId). */
    public List<Map<String, Object>> leavePreferences(Connection c, Integer staffId) throws SQLException {
        return query(c, "SELECT slp.id, slp.staff_id AS staffId, slp.leave_date AS leaveDate, slp.shift_type AS shiftType, "
                + "slp.reason, slp.status, slp.created_at AS createdAt, "
                + "u.full_name AS staffName, s.staff_code AS staffCode, r.role_name AS roleName, "
                + "ur.full_name AS reviewedByName "
                + "FROM shift_leave_preference slp "
                + "JOIN staff s ON s.id = slp.staff_id "
                + "JOIN users u ON u.user_id = s.user_id "
                + "JOIN roles r ON r.role_id = u.role_id "
                + "LEFT JOIN staff sr ON sr.id = slp.reviewed_by "
                + "LEFT JOIN users ur ON ur.user_id = sr.user_id "
                + "WHERE (? IS NULL OR slp.staff_id = ?) "
                + "ORDER BY CASE WHEN slp.status = 'PENDING' THEN 0 ELSE 1 END, slp.leave_date DESC, slp.id DESC LIMIT 60",
                staffId, staffId);
    }

    /** Lấy danh sách yêu cầu đổi ca (lọc tùy chọn theo staffId liên quan đến người gửi hoặc người nhận). */
    public List<Map<String, Object>> swapRequests(Connection c, Integer staffId) throws SQLException {
        return query(c, "SELECT ssr.id, ssr.requester_shift_id AS requesterShiftId, ssr.target_shift_id AS targetShiftId, "
                + "ssr.requester_staff_id AS requesterStaffId, ssr.target_staff_id AS targetStaffId, "
                + "ssr.reason, ssr.status, ssr.created_at AS createdAt, "
                + "u1.full_name AS requesterName, r1.role_name AS roleName, "
                + "ws1.shift_date AS reqDate, ws1.shift_type AS reqShiftType, "
                + "u2.full_name AS targetName, "
                + "ws2.shift_date AS tgtDate, ws2.shift_type AS tgtShiftType, "
                + "um.full_name AS reviewedByName "
                + "FROM shift_swap_request ssr "
                + "JOIN work_shift ws1 ON ws1.id = ssr.requester_shift_id "
                + "JOIN work_shift ws2 ON ws2.id = ssr.target_shift_id "
                + "JOIN staff s1 ON s1.id = ssr.requester_staff_id JOIN users u1 ON u1.user_id = s1.user_id JOIN roles r1 ON r1.role_id = u1.role_id "
                + "JOIN staff s2 ON s2.id = ssr.target_staff_id JOIN users u2 ON u2.user_id = s2.user_id "
                + "LEFT JOIN staff sm ON sm.id = ssr.reviewed_by LEFT JOIN users um ON um.user_id = sm.user_id "
                + "WHERE (? IS NULL OR ssr.requester_staff_id = ? OR ssr.target_staff_id = ?) "
                + "ORDER BY CASE WHEN ssr.status IN ('PENDING_MANAGER','PENDING_PEER') THEN 0 ELSE 1 END, ssr.id DESC LIMIT 60",
                staffId, staffId, staffId);
    }
}
