package dao;

import common.DBContext;
import java.sql.*;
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
                    + "t.patient_condition, t.result_note, t.completed_at, "
                    + "p.full_name AS patient_name, p.patient_code, u.full_name AS staff_name "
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
        return query(TASK_SELECT + "WHERE t.assigned_staff_id = ? AND t.status IN ('PENDING','IN_PROGRESS') "
                + "ORDER BY t.scheduled_at", staffId);
    }

    public static Map<String, Object> findTask(int id) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> r = query(TASK_SELECT + "WHERE t.id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    /** Trả về 0 nếu nhiệm vụ không thuộc nhân viên này hoặc đã được ghi nhận. */
    public static int recordResult(int taskId, int staffId, String status, String condition, String note)
            throws SQLException, ClassNotFoundException {
        return update("UPDATE care_task SET status = ?, performed_by = ?, completed_at = ?, "
                        + "patient_condition = ?, result_note = ? "
                        + "WHERE id = ? AND assigned_staff_id = ? AND status IN ('PENDING','IN_PROGRESS')",
                status, staffId, LocalDateTime.now(VN_ZONE).format(SQL_DATETIME_FMT), condition, note, taskId, staffId);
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
        return query("SELECT id, patient_code, full_name FROM patient ORDER BY full_name");
    }

    public static int reassign(int taskId, int staffId, int managerStaffId) throws SQLException, ClassNotFoundException {
        return update("UPDATE care_task SET assigned_staff_id = ?, assigned_by = ? "
                + "WHERE id = ? AND status IN ('PENDING','IN_PROGRESS')", staffId, managerStaffId, taskId);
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
}