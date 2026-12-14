package service;

import common.DBContext;
import dao.FacilityDAO;
import java.sql.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/** Business rules and atomic state transitions for inpatient beds. */
public class FacilityService {
    @FunctionalInterface
    public interface ConnectionProvider {
        Connection open() throws SQLException, ClassNotFoundException;
    }

    @FunctionalInterface
    private interface Work { void run(Connection c) throws SQLException; }

    private final ConnectionProvider connections;
    private final FacilityDAO dao = new FacilityDAO();

    public FacilityService() { this(DBContext::getConnection); }
    public FacilityService(ConnectionProvider connections) { this.connections = connections; }

    public Map<String, Object> overview(int roomId, String bedStatus, String patientSearch, int page)
            throws SQLException, ClassNotFoundException {
        if (roomId < 0 || page < 1 || page > 100000) {
            throw new IllegalArgumentException("Bộ lọc hoặc số trang không hợp lệ.");
        }
        if (!bedStatus.isEmpty()) choice(bedStatus, "Trạng thái giường", "AVAILABLE", "OCCUPIED", "MAINTENANCE");
        try (Connection c = connections.open()) {
            // Keep the room/bed/patient lists consistent while concurrent managers make changes.
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            c.setAutoCommit(false);
            Map<String, Object> data = new LinkedHashMap<>();
            List<Map<String, Object>> rooms = dao.rooms(c);
            if (roomId > 0 && rooms.stream().noneMatch(r -> number(r, "id") == roomId)) {
                throw new IllegalArgumentException("Phòng không tồn tại.");
            }
            data.put("rooms", rooms);
            data.put("beds", dao.beds(c, roomId, bedStatus));
            data.put("allBeds", dao.beds(c, 0, ""));
            data.put("patients", dao.unassignedPatients(c));
            List<Map<String, Object>> history = dao.history(c, roomId, patientSearch, page);
            data.put("hasNext", history.size() > 50);
            data.put("history", new ArrayList<>(history.subList(0, Math.min(50, history.size()))));
            int totalBeds = 0, occupied = 0, available = 0;
            for (Map<String, Object> room : rooms) {
                totalBeds += number(room, "bedCount");
                occupied += number(room, "occupiedCount");
                available += number(room, "availableCount");
            }
            data.put("roomCount", rooms.size());
            data.put("bedCount", totalBeds);
            data.put("occupiedCount", occupied);
            data.put("availableCount", available);
            c.commit();
            return data;
        }
    }

    public void saveRoom(int id, String code, String name, String type, Integer floor, int capacity, String status)
            throws SQLException, ClassNotFoundException {
        if (id < 0) throw new IllegalArgumentException("Phòng không hợp lệ.");
        String roomCode = required(code, 20, "Mã phòng");
        String roomName = required(name, 100, "Tên phòng");
        choice(type, "Loại phòng", "PATIENT_ROOM", "MEDICAL", "REHAB", "ACTIVITY", "DINING", "OTHER");
        choice(status, "Trạng thái phòng", "ACTIVE", "MAINTENANCE", "CLOSED");
        if (capacity < 1 || capacity > 65535) throw new IllegalArgumentException("Sức chứa phải từ 1 đến 65535.");
        if (floor != null && (floor < -128 || floor > 127)) throw new IllegalArgumentException("Tầng phải từ -128 đến 127.");
        transaction(c -> {
            if (id == 0) {
                dao.update(c, "INSERT INTO room(room_code, name, room_type, floor_no, capacity, status) VALUES (?, ?, ?, ?, ?, ?)",
                        roomCode, roomName, type, floor, capacity, status);
                return;
            }
            lockRoom(c, id);
            List<Map<String, Object>> beds = dao.query(c, "SELECT id, status FROM bed WHERE room_id = ? FOR UPDATE", id);
            if (beds.size() > capacity) throw new IllegalArgumentException("Sức chứa không được nhỏ hơn số giường hiện có.");
            if (!beds.isEmpty() && !"PATIENT_ROOM".equals(type)) {
                throw new IllegalArgumentException("Phòng có giường nội trú phải giữ loại PATIENT_ROOM.");
            }
            boolean occupied = beds.stream().anyMatch(b -> "OCCUPIED".equals(b.get("status")))
                    || !dao.query(c, "SELECT pa.id FROM patient_assignment pa JOIN bed b ON b.id = pa.bed_id "
                    + "WHERE b.room_id = ? AND pa.assign_type = 'BED' AND pa.to_date IS NULL", id).isEmpty();
            if (occupied && !"ACTIVE".equals(status)) {
                throw new IllegalArgumentException("Không thể đóng hoặc bảo trì phòng đang có bệnh nhân.");
            }
            dao.update(c, "UPDATE room SET room_code = ?, name = ?, room_type = ?, floor_no = ?, capacity = ?, status = ? WHERE id = ?",
                    roomCode, roomName, type, floor, capacity, status, id);
        });
    }

    public void saveBed(int id, int roomId, String number, String status) throws SQLException, ClassNotFoundException {
        if (id < 0 || roomId <= 0) throw new IllegalArgumentException("Giường hoặc phòng không hợp lệ.");
        String bedNumber = required(number, 10, "Số giường");
        // OCCUPIED can only be produced by assigning a patient, never by a manual status edit.
        choice(status, "Trạng thái giường", "AVAILABLE", "MAINTENANCE", "OCCUPIED");
        transaction(c -> {
            Map<String, Object> room = lockRoom(c, roomId);
            if (!"PATIENT_ROOM".equals(room.get("room_type"))) {
                throw new IllegalArgumentException("Chỉ phòng PATIENT_ROOM mới được có giường nội trú.");
            }
            if (id == 0) {
                if ("OCCUPIED".equals(status)) throw new IllegalArgumentException("Hãy bố trí bệnh nhân để sử dụng giường.");
                int count = number(one(c, "SELECT COUNT(*) AS n FROM bed WHERE room_id = ?", roomId), "n");
                if (count >= number(room, "capacity")) throw new IllegalArgumentException("Số giường đã đạt sức chứa của phòng.");
                dao.update(c, "INSERT INTO bed(room_id, bed_number, status) VALUES (?, ?, ?)", roomId, bedNumber, status);
                return;
            }
            Map<String, Object> bed = one(c, "SELECT * FROM bed WHERE id = ? FOR UPDATE", id);
            if (number(bed, "room_id") != roomId) throw new IllegalArgumentException("Giường không thuộc phòng đã chọn.");
            boolean occupied = !dao.query(c, "SELECT id FROM patient_assignment WHERE bed_id = ? "
                    + "AND assign_type = 'BED' AND to_date IS NULL", id).isEmpty();
            if (occupied && !"OCCUPIED".equals(status)) {
                throw new IllegalArgumentException("Giường đang có bệnh nhân. Hãy chuyển hoặc giải phóng giường trước.");
            }
            if (!occupied && "OCCUPIED".equals(status)) throw new IllegalArgumentException("Hãy bố trí bệnh nhân để sử dụng giường.");
            if ("OCCUPIED".equals(bed.get("status")) && !occupied) {
                throw new IllegalArgumentException("Trạng thái giường không khớp phân công. Cần kiểm tra dữ liệu trước khi chỉnh sửa.");
            }
            dao.update(c, "UPDATE bed SET bed_number = ?, status = ? WHERE id = ?", bedNumber, status, id);
        });
    }

    public void assign(int patientId, int bedId, int userId, String note) throws SQLException, ClassNotFoundException {
        positive(patientId, bedId);
        String savedNote = optional(note, 255);
        transaction(c -> {
            int roomId = number(one(c, "SELECT room_id FROM bed WHERE id = ?", bedId), "room_id");
            Map<String, Object> room = lockRoom(c, roomId);
            Map<String, Object> bed = one(c, "SELECT * FROM bed WHERE id = ? FOR UPDATE", bedId);
            Map<String, Object> patient = one(c, "SELECT * FROM patient WHERE id = ? FOR UPDATE", patientId);
            if (!"ADMITTED".equals(patient.get("admission_status"))) throw new IllegalArgumentException("Chỉ bố trí giường cho bệnh nhân đang nội trú.");
            if (!dao.query(c, "SELECT id FROM patient_assignment WHERE patient_id = ? AND assign_type = 'BED' AND to_date IS NULL FOR UPDATE", patientId).isEmpty()) {
                throw new IllegalArgumentException("Bệnh nhân đã có giường. Hãy dùng chức năng chuyển giường.");
            }
            ensureAvailable(c, room, bed);
            insertAssignment(c, patientId, bedId, actor(c, userId), savedNote);
            dao.update(c, "UPDATE bed SET status = 'OCCUPIED' WHERE id = ?", bedId);
        });
    }

    public void transfer(int assignmentId, int targetBedId, int userId, String note) throws SQLException, ClassNotFoundException {
        positive(assignmentId, targetBedId);
        String savedNote = optional(note, 180);
        transaction(c -> {
            Map<String, Object> old = one(c, "SELECT * FROM patient_assignment WHERE id = ? AND assign_type = 'BED'", assignmentId);
            int oldBedId = number(old, "bed_id");
            if (oldBedId == targetBedId) throw new IllegalArgumentException("Giường mới phải khác giường hiện tại.");
            int sourceRoomId = number(one(c, "SELECT room_id FROM bed WHERE id = ?", oldBedId), "room_id");
            int targetRoomId = number(one(c, "SELECT room_id FROM bed WHERE id = ?", targetBedId), "room_id");
            // Every mutation locks rooms first, in ID order, including transfers between rooms.
            Map<Integer, Map<String, Object>> rooms = new HashMap<>();
            for (int roomId : new TreeSet<>(Arrays.asList(sourceRoomId, targetRoomId))) rooms.put(roomId, lockRoom(c, roomId));
            Map<String, Object> target = one(c, "SELECT * FROM bed WHERE id = ? FOR UPDATE", targetBedId);
            one(c, "SELECT id FROM bed WHERE id = ? FOR UPDATE", oldBedId);
            int patientId = number(old, "patient_id");
            Map<String, Object> patient = one(c, "SELECT * FROM patient WHERE id = ? FOR UPDATE", patientId);
            if (!"ADMITTED".equals(patient.get("admission_status"))) throw new IllegalArgumentException("Bệnh nhân không còn nội trú; hãy giải phóng giường.");
            Map<String, Object> current = one(c, "SELECT * FROM patient_assignment WHERE id = ? FOR UPDATE", assignmentId);
            ensureCurrent(current);
            ensureAvailable(c, rooms.get(targetRoomId), target);
            int staffId = actor(c, userId);
            endAssignment(c, current);
            dao.update(c, "UPDATE bed SET status = 'AVAILABLE' WHERE id = ?", oldBedId);
            insertAssignment(c, patientId, targetBedId, staffId, "Chuyển từ giường #" + oldBedId + suffix(savedNote));
            dao.update(c, "UPDATE bed SET status = 'OCCUPIED' WHERE id = ?", targetBedId);
        });
    }

    public void release(int assignmentId, int userId) throws SQLException, ClassNotFoundException {
        positive(assignmentId);
        transaction(c -> {
            Map<String, Object> old = one(c, "SELECT * FROM patient_assignment WHERE id = ? AND assign_type = 'BED'", assignmentId);
            int bedId = number(old, "bed_id");
            int roomId = number(one(c, "SELECT room_id FROM bed WHERE id = ?", bedId), "room_id");
            lockRoom(c, roomId);
            one(c, "SELECT id FROM bed WHERE id = ? FOR UPDATE", bedId);
            one(c, "SELECT id FROM patient WHERE id = ? FOR UPDATE", number(old, "patient_id"));
            Map<String, Object> current = one(c, "SELECT * FROM patient_assignment WHERE id = ? FOR UPDATE", assignmentId);
            ensureCurrent(current);
            actor(c, userId);
            endAssignment(c, current);
            dao.update(c, "UPDATE bed SET status = 'AVAILABLE' WHERE id = ?", bedId);
        });
    }

    private void ensureAvailable(Connection c, Map<String, Object> room, Map<String, Object> bed) throws SQLException {
        if (!"PATIENT_ROOM".equals(room.get("room_type")) || !"ACTIVE".equals(room.get("status"))) {
            throw new IllegalArgumentException("Chỉ bố trí vào phòng bệnh đang hoạt động.");
        }
        if (!"AVAILABLE".equals(bed.get("status")) || !dao.query(c,
                "SELECT id FROM patient_assignment WHERE bed_id = ? AND assign_type = 'BED' AND to_date IS NULL FOR UPDATE", bed.get("id")).isEmpty()) {
            throw new IllegalArgumentException("Giường đã được sử dụng hoặc đang bảo trì. Hãy chọn giường trống khác.");
        }
    }

    private int actor(Connection c, int userId) throws SQLException {
        List<Map<String, Object>> rows = dao.query(c, "SELECT s.id FROM staff s JOIN users u ON u.user_id = s.user_id "
                + "JOIN roles r ON r.role_id = u.role_id WHERE u.user_id = ? AND u.status = 'ACTIVE' "
                + "AND r.role_name = 'MANAGER' AND s.employment_status = 'WORKING'", userId);
        if (rows.isEmpty()) throw new IllegalArgumentException("Manager cần có hồ sơ nhân viên đang làm việc để ghi nhận người phân công.");
        return number(rows.get(0), "id");
    }

    private void insertAssignment(Connection c, int patient, int bed, int actor, String note) throws SQLException {
        dao.update(c, "INSERT INTO patient_assignment(patient_id, assign_type, bed_id, from_date, assigned_by, note) "
                + "VALUES (?, 'BED', ?, ?, ?, ?)", patient, bed, today(), actor, note);
    }

    private void endAssignment(Connection c, Map<String, Object> current) throws SQLException {
        java.sql.Date date = today();
        if (((java.sql.Date) current.get("from_date")).after(date)) throw new IllegalArgumentException("Phân công có ngày bắt đầu trong tương lai; hãy kiểm tra dữ liệu.");
        // Closing a stay preserves its original bed, assigner, start date and complete note.
        dao.update(c, "UPDATE patient_assignment SET to_date = ? WHERE id = ? AND to_date IS NULL", date, current.get("id"));
    }

    private static java.sql.Date today() { return java.sql.Date.valueOf(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))); }
    private static String suffix(String note) { return note.isEmpty() ? "" : ": " + note; }
    private void ensureCurrent(Map<String, Object> row) {
        if (row.get("to_date") != null) throw new IllegalArgumentException("Phân công đã kết thúc. Hãy tải lại trang trước khi thao tác.");
    }
    private Map<String, Object> lockRoom(Connection c, int id) throws SQLException { return one(c, "SELECT * FROM room WHERE id = ? FOR UPDATE", id); }
    private Map<String, Object> one(Connection c, String sql, Object... values) throws SQLException {
        List<Map<String, Object>> rows = dao.query(c, sql, values);
        if (rows.isEmpty()) throw new IllegalArgumentException("Dữ liệu không tồn tại hoặc đã được thay đổi. Hãy tải lại trang.");
        return rows.get(0);
    }
    private static int number(Map<String, Object> row, String key) { return ((Number) row.get(key)).intValue(); }
    private static void positive(int... values) {
        for (int value : values) if (value <= 0) throw new IllegalArgumentException("Vui lòng chọn dữ liệu hợp lệ.");
    }
    private static void choice(String value, String label, String... choices) {
        if (!Arrays.asList(choices).contains(value)) throw new IllegalArgumentException(label + " không hợp lệ.");
    }
    private static String required(String value, int max, String label) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty() || text.length() > max) throw new IllegalArgumentException(label + " phải có từ 1 đến " + max + " ký tự.");
        return text;
    }
    private static String optional(String value, int max) {
        String text = value == null ? "" : value.trim();
        if (text.length() > max) throw new IllegalArgumentException("Ghi chú tối đa " + max + " ký tự.");
        return text;
    }

    private void transaction(Work work) throws SQLException, ClassNotFoundException {
        try (Connection c = connections.open()) {
            // Locking reads see the latest committed state after a competing operation finishes.
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                work.run(c);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                if (ex instanceof SQLException) {
                    SQLException sql = (SQLException) ex;
                    if (sql.getErrorCode() == 1062) throw new IllegalArgumentException("Mã phòng, số giường hoặc phân công đã tồn tại. Hãy tải lại dữ liệu.", ex);
                    if (sql.getErrorCode() == 1213 || sql.getErrorCode() == 1205) throw new IllegalArgumentException("Có thao tác đồng thời. Hãy tải lại trang và thử lại.", ex);
                }
                throw ex;
            }
        }
    }
}
