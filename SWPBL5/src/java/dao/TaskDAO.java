package dao;

import common.DBContext;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TaskDAO {

    private static final DateTimeFormatter SQL_DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static void bindParams(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            // Gửi DATETIME dạng chuỗi local để serverTimezone=UTC trên DBContext không dịch lệch -7 giờ.
            if (p instanceof Timestamp) {
                p = ((Timestamp) p).toLocalDateTime().format(SQL_DATETIME_FMT);
            }
            ps.setObject(i + 1, p);
        }
    }

    // ---- hàm dùng chung: chạy SELECT, trả về danh sách dòng (key = tên cột) ----
    private static List<Map<String, Object>> query(String sql, Object... params)
            throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        Object v = rs.getObject(i);
                        if (v instanceof LocalDateTime) { // JSP cần java.sql.Timestamp để định dạng ngày
                            v = Timestamp.valueOf((LocalDateTime) v);
                        }
                        row.put(md.getColumnLabel(i).toLowerCase(), v);
                    }
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    private static int update(String sql, Object... params) throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bindParams(ps, params);
            return ps.executeUpdate();
        }
    }

    private static final String TASK_SELECT =
            "SELECT t.id, t.title, t.task_type, t.status, t.scheduled_at, t.assigned_staff_id, "
                    + "t.patient_condition, t.result_note, t.completed_at, IF(t.is_danger = 1, 1, 0) AS is_danger, "
                    + "p.full_name AS patient_name, p.patient_code, p.doctor_note, p.doctor_note_at, "
                    + "u.full_name AS staff_name "
                    + "FROM care_task t JOIN patient p ON p.id = t.patient_id "
                    + "JOIN staff s ON s.id = t.assigned_staff_id JOIN users u ON u.user_id = s.user_id ";

    // ---- C5 (giữ lại để màn C5 vẫn chạy) ----
    public static List<Map<String, Object>> listTasks(int staffId, Timestamp from, Timestamp to)
            throws SQLException, ClassNotFoundException {
        return query(TASK_SELECT + "WHERE t.assigned_staff_id = ? AND t.scheduled_at >= ? AND t.scheduled_at < ? "
                + "ORDER BY t.scheduled_at", staffId, from, to);
    }

    // ---- C6 ----
    /** Nhiệm vụ chưa làm của một nhân viên. */
    public static List<Map<String, Object>> openTasksOf(int staffId) throws SQLException, ClassNotFoundException {
        return query(TASK_SELECT + "WHERE t.assigned_staff_id = ? "
                + "AND (t.status IN ('PENDING','IN_PROGRESS','MISSED') OR (t.status = 'DONE' AND t.is_danger = 1)) "
                + "ORDER BY t.scheduled_at", staffId);
    }

    public static Map<String, Object> findTask(int id) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> r = query(TASK_SELECT + "WHERE t.id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    /** Trả về 0 nếu nhiệm vụ không thuộc nhân viên này hoặc đã được ghi nhận. */
    public static int recordResult(int taskId, int staffId, String status, boolean danger, String condition, String note)
            throws SQLException, ClassNotFoundException {
        return update("UPDATE care_task SET status = ?, is_danger = ?, performed_by = ?, completed_at = ?, "
                        + "patient_condition = ?, result_note = ? "
                        + "WHERE id = ? AND assigned_staff_id = ? "
                        + "AND (status IN ('PENDING','IN_PROGRESS','MISSED') OR (status = 'DONE' AND is_danger = 1))",
                status, danger ? 1 : 0, staffId, new Timestamp(System.currentTimeMillis()),
                condition, note, taskId, staffId);
    }

    // ---- C4 ----
    public static List<Map<String, Object>> tasksOfDay(Timestamp from, Timestamp to)
            throws SQLException, ClassNotFoundException {
        return query(TASK_SELECT + "WHERE t.scheduled_at >= ? AND t.scheduled_at < ? ORDER BY t.scheduled_at", from, to);
    }

    public static List<Map<String, Object>> careStaff() throws SQLException, ClassNotFoundException {
        return query("SELECT s.id, u.full_name, r.role_name FROM staff s "
                + "JOIN users u ON u.user_id = s.user_id JOIN roles r ON r.role_id = u.role_id "
                + "WHERE r.role_name IN ('NURSE','CAREGIVER') ORDER BY u.full_name");
    }

    public static List<Map<String, Object>> patients() throws SQLException, ClassNotFoundException {
        return query("SELECT p.id, p.patient_code, p.full_name, "
                + "(SELECT GROUP_CONCAT(DISTINCT rs.staff_id ORDER BY FIELD(rs.staff_role,'NURSE','CAREGIVER'), rs.id SEPARATOR ',') "
                + "FROM patient_assignment pa "
                + "JOIN bed b ON b.id = pa.bed_id "
                + "JOIN room_staff rs ON rs.room_id = b.room_id "
                + "WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL "
                + "AND rs.to_date IS NULL AND rs.staff_role IN ('NURSE','CAREGIVER')) AS room_staff_ids "
                + "FROM patient p ORDER BY p.full_name");
    }

    public static int reassign(int taskId, int staffId, int managerStaffId) throws SQLException, ClassNotFoundException {
        return update("UPDATE care_task SET assigned_staff_id = ?, assigned_by = ? "
                + "WHERE id = ? AND status IN ('PENDING','IN_PROGRESS')", staffId, managerStaffId, taskId);
    }

    public static List<Map<String, Object>> patientsForDoctor(int staffId)
            throws SQLException, ClassNotFoundException {
        return query("SELECT DISTINCT p.id, p.patient_code, p.full_name "
                + "FROM patient p "
                + "WHERE EXISTS ("
                + "  SELECT 1 FROM patient_assignment pa "
                + "  LEFT JOIN bed b ON b.id = pa.bed_id "
                + "  LEFT JOIN room_staff rs ON rs.room_id = b.room_id AND rs.to_date IS NULL "
                + "  WHERE pa.patient_id = p.id AND pa.to_date IS NULL "
                + "    AND (pa.staff_id = ? OR (pa.assign_type = 'BED' AND rs.staff_id = ?))"
                + ") ORDER BY p.full_name", staffId, staffId);
    }

    public static boolean hasTaskInHour(int staffId, Timestamp at)
            throws SQLException, ClassNotFoundException {
        return !query("SELECT id FROM care_task WHERE assigned_staff_id = ? "
                + "AND DATE_FORMAT(scheduled_at, '%Y-%m-%d %H') = DATE_FORMAT(?, '%Y-%m-%d %H') "
                + "AND status <> 'CANCELLED' LIMIT 1", staffId, at).isEmpty();
    }

    public static int create(int patientId, String title, Timestamp at, int staffId, int managerStaffId)
            throws SQLException, ClassNotFoundException {
        return update("INSERT INTO care_task (patient_id, task_type, title, scheduled_at, assigned_staff_id, assigned_by) "
                + "VALUES (?, 'OTHER', ?, ?, ?, ?)", patientId, title, at, staffId, managerStaffId);
    }

    // ---- Lịch sử chăm sóc theo bệnh nhân ----
    public static List<Map<String, Object>> historyOf(int patientId, Timestamp from, Timestamp to, String status)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT t.id, t.title, t.task_type, t.status, t.scheduled_at, t.completed_at, "
                + "IF(t.is_danger = 1, 1, 0) AS is_danger, "
                + "t.patient_condition, t.result_note, au.full_name AS staff_name, pu.full_name AS performer_name "
                + "FROM care_task t "
                + "JOIN staff a ON a.id = t.assigned_staff_id JOIN users au ON au.user_id = a.user_id "
                + "LEFT JOIN staff p ON p.id = t.performed_by LEFT JOIN users pu ON pu.user_id = p.user_id "
                + "WHERE t.patient_id = ? AND t.scheduled_at >= ? AND t.scheduled_at < ? ";
        if (status != null && !status.isEmpty()) {
            return query(sql + "AND t.status = ? ORDER BY t.scheduled_at DESC", patientId, from, to, status);
        }
        return query(sql + "ORDER BY t.scheduled_at DESC", patientId, from, to);
    }
    // ---- Mẫu nhiệm vụ lặp lại ----

    /** Sinh nhiệm vụ của ngày d từ các mẫu còn hiệu lực. Gọi nhiều lần không bị trùng (UNIQUE template_id + giờ). */
    public static int generateForDate(LocalDate d) throws SQLException, ClassNotFoundException {
        return update("INSERT IGNORE INTO care_task "
                        + "(patient_id, task_type, title, scheduled_at, assigned_staff_id, assigned_by, template_id) "
                        + "SELECT p.id, t.task_type, t.title, TIMESTAMP(?, t.time_of_day), "
                        + "COALESCE(("
                        + "SELECT rs.staff_id FROM patient_assignment pa "
                        + "JOIN bed b ON b.id = pa.bed_id "
                        + "JOIN room_staff rs ON rs.room_id = b.room_id "
                        + "WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL "
                        + "AND rs.to_date IS NULL "
                        + "AND rs.staff_role = IF(t.task_type = 'MOBILITY', 'CAREGIVER', 'NURSE') "
                        + "ORDER BY rs.id LIMIT 1), t.assigned_staff_id), "
                        + "t.created_by, t.id "
                        + "FROM care_task_template t "
                        + "JOIN patient p ON (t.patient_id IS NULL OR p.id = t.patient_id) "
                        + "WHERE t.active = 1 AND t.start_date <= ? AND (t.end_date IS NULL OR t.end_date >= ?) "
                        + "AND FIND_IN_SET(?, t.days_of_week) > 0",
                d.toString(), d.toString(), d.toString(), String.valueOf(d.getDayOfWeek().getValue()));
    }

    public static List<Map<String, Object>> templates() throws SQLException, ClassNotFoundException {
        return query("SELECT t.id, t.title, t.task_type, t.time_of_day, t.days_of_week, t.start_date, t.end_date, "
                + "COALESCE(p.full_name, 'Tất cả bệnh nhân') AS patient_name, p.patient_code, u.full_name AS staff_name "
                + "FROM care_task_template t LEFT JOIN patient p ON p.id = t.patient_id "
                + "JOIN staff s ON s.id = t.assigned_staff_id JOIN users u ON u.user_id = s.user_id "
                + "WHERE t.active = 1 ORDER BY t.time_of_day, t.id");
    }

    /** patientId = null nghĩa là áp dụng cho tất cả bệnh nhân. */
    public static int createTemplate(Integer patientId, String type, String title, java.sql.Time time, String days,
                                     java.sql.Date start, java.sql.Date end, int staffId, int creatorId)
            throws SQLException, ClassNotFoundException {
        return update("INSERT INTO care_task_template "
                        + "(patient_id, task_type, title, time_of_day, days_of_week, start_date, end_date, assigned_staff_id, created_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                patientId, type, title, time, days, start, end, staffId, creatorId);
    }
    /** Dừng mẫu: các nhiệm vụ đã làm giữ nguyên, nhiệm vụ chưa làm từ bây giờ trở đi bị hủy. */
    public static int stopTemplate(int templateId) throws SQLException, ClassNotFoundException {
        int n = update("UPDATE care_task_template SET active = 0 WHERE id = ?", templateId);
        update("UPDATE care_task SET status = 'CANCELLED' "
                + "WHERE template_id = ? AND status = 'PENDING' AND scheduled_at > NOW()", templateId);
        return n;
    }
    public static Map<String, Object> findPatient(int id) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> r = query("SELECT id, patient_code, full_name, doctor_note, doctor_note_at "
                + "FROM patient WHERE id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    /** note = null để xóa ghi chú. */
    public static int saveDoctorNote(int patientId, String note, int doctorStaffId)
            throws SQLException, ClassNotFoundException {
        return update("UPDATE patient SET doctor_note = ?, doctor_note_at = ?, doctor_note_by = ? WHERE id = ?",
                note, note == null ? null : new Timestamp(System.currentTimeMillis()),
                note == null ? null : doctorStaffId, patientId);
    }
}