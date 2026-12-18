package dao;

import common.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.AdmissionCapacity;
import model.FamilyRequest;
import model.OptionItem;

public class CapacityDAO {

    public AdmissionCapacity getAdmissionCapacity() throws SQLException, ClassNotFoundException {
        AdmissionCapacity cap = new AdmissionCapacity();
        String sql = "SELECT total_beds, occupied_beds, free_beds, caregiver_slots, "
                + "active_patients, free_caregiver_slots, can_admit_more "
                + "FROM v_admission_capacity";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                cap.setTotalBeds(rs.getInt("total_beds"));
                cap.setOccupiedBeds(rs.getInt("occupied_beds"));
                cap.setFreeBeds(rs.getInt("free_beds"));
                cap.setCaregiverSlots(rs.getInt("caregiver_slots"));
                cap.setActivePatients(rs.getInt("active_patients"));
                cap.setFreeCaregiverSlots(rs.getInt("free_caregiver_slots"));
                cap.setCanAdmitMore(rs.getInt("can_admit_more"));
            }
        }
        return cap;
    }

    public Integer findStaffIdByUserId(int userId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT id FROM staff WHERE user_id = ? LIMIT 1";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        }
    }

    public Integer findUserIdByStaffId(int staffId) throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            return findUserIdByStaffId(conn, staffId);
        }
    }

    public Integer findUserIdByStaffId(Connection conn, int staffId) throws SQLException {
        String sql = "SELECT user_id FROM staff WHERE id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : null;
            }
        }
    }

    public List<OptionItem> findAvailableBeds() throws SQLException, ClassNotFoundException {
        List<OptionItem> list = new ArrayList<>();
        String sql = "SELECT b.id, r.room_code, r.name AS room_name, r.floor_no, r.capacity, b.bed_number "
                + "FROM bed b JOIN room r ON b.room_id = r.id "
                + "WHERE b.status = 'AVAILABLE' AND r.room_type = 'PATIENT_ROOM' AND r.status = 'ACTIVE' "
                + "ORDER BY r.floor_no ASC, r.room_code ASC, b.bed_number ASC";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int cap = rs.getObject("capacity") == null ? 0 : rs.getInt("capacity");
                String floor = rs.getObject("floor_no") == null ? "" : ("Tầng " + rs.getInt("floor_no") + " - ");
                String capText = cap > 0 ? (" (" + cap + " giường)") : "";
                String label = floor + rs.getString("room_name") + " - Giường " + rs.getString("bed_number") + capText;
                OptionItem item = new OptionItem(rs.getInt("id"), rs.getString("room_code"), label, rs.getString("bed_number"), null);
                item.setCapacity(cap);
                list.add(item);
            }
        }
        return list;
    }

    public List<OptionItem> findStaffOptionsByRoles(String... roles)
            throws SQLException, ClassNotFoundException {
        List<OptionItem> list = new ArrayList<>();
        if (roles == null || roles.length == 0) {
            return list;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < roles.length; i++) {
            if (i > 0) {
                placeholders.append(",");
            }
            placeholders.append("?");
        }
        String sql = "SELECT st.id AS staff_id, u.full_name, r.role_name AS role, st.max_patients, "
                + "COUNT(pa.id) AS current_patients, st.user_id "
                + "FROM staff st "
                + "JOIN users u ON st.user_id = u.user_id "
                + "JOIN roles r ON u.role_id = r.role_id "
                + "LEFT JOIN patient_assignment pa ON pa.staff_id = st.id "
                + "  AND pa.to_date IS NULL AND pa.assign_type = r.role_name "
                + "WHERE st.employment_status = 'WORKING' AND u.status = 'ACTIVE' "
                + "  AND r.role_name IN (" + placeholders + ") "
                + "GROUP BY st.id, u.full_name, r.role_name, st.max_patients, st.user_id "
                + "ORDER BY r.role_name ASC, current_patients ASC, u.full_name ASC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < roles.length; i++) {
                ps.setString(i + 1, roles[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int current = rs.getInt("current_patients");
                    Object maxObj = rs.getObject("max_patients");
                    String load = maxObj == null ? (current + " BN") : (current + "/" + maxObj + " BN");
                    String label = rs.getString("full_name") + " [" + rs.getString("role") + " - " + load + "]";
                    list.add(new OptionItem(
                            rs.getInt("staff_id"),
                            rs.getString("role"),
                            label,
                            String.valueOf(rs.getInt("user_id")),
                            load
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Phê duyệt tiếp nhận bệnh nhân theo transaction:
     * 1) Khóa kiểm tra giường (nếu chọn) còn AVAILABLE
     * 2) Tạo hồ sơ patient
     * 3) Tạo liên kết patient_family
     * 4) Tạo patient_assignment cho BED / DOCTOR / CAREGIVER và cập nhật bed.status = OCCUPIED
     * 5) Cập nhật family_request thành ACCEPTED
     * 6) Ghi notification cho Family và nhân viên được phân công
     */
    public int acceptAdmissionTransactional(
            FamilyRequest req,
            Integer managerStaffId,
            String cognitiveLevel,
            Integer mmseScore,
            String mobilityLevel,
            String selfCareLevel,
            String wanderingRisk,
            String fallRisk,
            String relationship,
            Integer bedId,
            Integer doctorStaffId,
            Integer caregiverStaffId,
            String capacityNote,
            String responseMessage
    ) throws SQLException, ClassNotFoundException {
        NotificationDAO notifDAO = new NotificationDAO();

        try (Connection conn = DBContext.getConnection()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            boolean oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                // 1. Check request still open
                String lockReqSql = "SELECT status, request_type, patient_id, patient_name, patient_dob, "
                        + "patient_gender, content, family_user_id FROM family_request WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockReqSql)) {
                    ps.setInt(1, req.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tìm thấy yêu cầu tiếp nhận.");
                        }
                        String curStatus = rs.getString("status");
                        if ("ACCEPTED".equals(curStatus) || "RESOLVED".equals(curStatus)
                                || "REJECTED".equals(curStatus) || "CLOSED".equals(curStatus)) {
                            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó (" + curStatus + ").");
                        }
                        if (!"ADMISSION".equals(rs.getString("request_type"))) {
                            throw new IllegalArgumentException("Yêu cầu không phải đăng ký nhập viện.");
                        }
                        req.setPatientName(rs.getString("patient_name"));
                        req.setPatientDob(rs.getDate("patient_dob"));
                        req.setPatientGender(rs.getString("patient_gender"));
                        req.setContent(rs.getString("content"));
                        req.setFamilyUserId(rs.getInt("family_user_id"));
                    }
                }

                Integer heldBedId = BedReservationDAO.findReservedBedId(conn, req.getId());
                Integer effectiveBedId = bedId != null ? bedId : heldBedId;
                boolean usingHeldBed = heldBedId != null && heldBedId.equals(effectiveBedId);

                // A held bed is already excluded from free_beds, but is usable by its own request.
                BedReservationDAO.lockCaregiverCapacity(conn);
                int otherHolds = BedReservationDAO.activeHoldCount(conn);
                String capSql = "SELECT free_beds, free_caregiver_slots, can_admit_more FROM v_admission_capacity";
                try (PreparedStatement ps = conn.prepareStatement(capSql); ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt("free_caregiver_slots") <= 0
                            || (heldBedId == null && rs.getInt("free_caregiver_slots") <= otherHolds)
                            || (heldBedId == null && rs.getInt("can_admit_more") <= 0)) {
                        int fb = rs.getRow() > 0 ? rs.getInt("free_beds") : 0;
                        int fs = rs.getRow() > 0 ? rs.getInt("free_caregiver_slots") : 0;
                        throw new IllegalStateException("Sức chứa thực tế không đủ để tiếp nhận thêm bệnh nhân "
                                + "(Giường trống: " + fb + ", Slot Caregiver trống: " + fs + ").");
                    }
                }
                if (effectiveBedId == null) {
                    effectiveBedId = BedReservationDAO.chooseAvailableBed(conn, req);
                    usingHeldBed = heldBedId != null && heldBedId.equals(effectiveBedId);
                }
                if (effectiveBedId == null) {
                    throw new IllegalStateException("Không còn giường trống phù hợp để tiếp nhận.");
                }
                String bedSql = "SELECT b.status, b.bed_number, r.room_code, r.name AS room_name, "
                        + "r.status AS room_status, r.room_type FROM bed b "
                        + "JOIN room r ON r.id = b.room_id WHERE b.id = ? FOR UPDATE";
                String bedLabel;
                try (PreparedStatement ps = conn.prepareStatement(bedSql)) {
                    ps.setInt(1, effectiveBedId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"ACTIVE".equals(rs.getString("room_status"))
                                || !"PATIENT_ROOM".equals(rs.getString("room_type"))
                                || !(usingHeldBed
                                        ? "OCCUPIED".equals(rs.getString("status"))
                                        : "AVAILABLE".equals(rs.getString("status")))) {
                            throw new IllegalStateException(usingHeldBed
                                    ? "Giường giữ chỗ không còn hợp lệ. Vui lòng kiểm tra lại."
                                    : "Giường đã chọn không còn trống hoặc phòng chưa sẵn sàng.");
                        }
                        bedLabel = rs.getString("room_code") + " - " + rs.getString("room_name")
                                + " / Giường " + rs.getString("bed_number");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id FROM patient_assignment WHERE bed_id = ? AND assign_type = 'BED' AND to_date IS NULL")) {
                    ps.setInt(1, effectiveBedId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) throw new IllegalStateException("Giường đã có bệnh nhân.");
                    }
                }

                // 3. Generate unique patient_code (max 20 chars) and insert patient
                String patientCode = generateNextPatientCode(conn);
                int newPatientId;
                String insertPatientSql = "INSERT INTO patient "
                        + "(patient_code, full_name, date_of_birth, gender, id_card_no, address, admission_status, admitted_at, "
                        + "cognitive_level, mmse_score, medical_history, mobility_level, self_care_level, wandering_risk, fall_risk) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'ADMITTED', NOW(), ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertPatientSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, patientCode);
                    ps.setString(2, req.getPatientName());
                    ps.setDate(3, req.getPatientDob());
                    ps.setString(4, req.getPatientGender() == null ? "O" : req.getPatientGender());
                    setNullableString(ps, 5, req.getIdCardNo());
                    setNullableString(ps, 6, req.getAddress());
                    ps.setString(7, cognitiveLevel);
                    if (mmseScore == null) {
                        ps.setNull(8, Types.INTEGER);
                    } else {
                        ps.setInt(8, mmseScore);
                    }
                    ps.setString(9, req.getContentBody());
                    ps.setString(10, mobilityLevel);
                    ps.setString(11, selfCareLevel);
                    ps.setString(12, wanderingRisk);
                    ps.setString(13, fallRisk);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không tạo được mã bệnh nhân mới.");
                        }
                        newPatientId = keys.getInt(1);
                    }
                }

                // 4. Link Family -> Patient
                String insertFamilySql = "INSERT INTO patient_family "
                        + "(patient_id, family_user_id, relationship, is_primary, notify_level) "
                        + "VALUES (?, ?, ?, 1, 'ALL')";
                try (PreparedStatement ps = conn.prepareStatement(insertFamilySql)) {
                    ps.setInt(1, newPatientId);
                    ps.setInt(2, req.getFamilyUserId());
                    ps.setString(3, (relationship == null || relationship.trim().isEmpty()) ? "Người thân" : relationship.trim());
                    ps.executeUpdate();
                }

                // 5. Assign BED if selected (release previous hold if Manager switched beds)
                if (effectiveBedId != null) {
                    if (heldBedId != null && !heldBedId.equals(effectiveBedId)) {
                        BedReservationDAO.release(conn, req.getId());
                    } else if (heldBedId != null) {
                        BedReservationDAO.complete(conn, req.getId());
                    }
                    insertAssignment(conn, newPatientId, "BED", effectiveBedId, null, managerStaffId, "Phân giường khi tiếp nhận");
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE bed SET status = 'OCCUPIED' WHERE id = ?")) {
                        ps.setInt(1, effectiveBedId);
                        ps.executeUpdate();
                    }
                }

                // 6. Auto-resolve DOCTOR, NURSE & CAREGIVER from room_staff for the assigned room
                Integer roomDoctorId = null;
                Integer roomNurseId = null;
                Integer roomCaregiverId = null;
                String roomStaffSql = "SELECT rs.staff_role, rs.staff_id FROM room_staff rs "
                        + "JOIN bed b ON b.room_id = rs.room_id "
                        + "WHERE b.id = ? AND rs.to_date IS NULL AND rs.staff_role IN ('DOCTOR', 'NURSE', 'CAREGIVER')";
                try (PreparedStatement ps = conn.prepareStatement(roomStaffSql)) {
                    ps.setInt(1, effectiveBedId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String role = rs.getString("staff_role");
                            int sid = rs.getInt("staff_id");
                            if ("DOCTOR".equals(role)) {
                                roomDoctorId = sid;
                            } else if ("NURSE".equals(role)) {
                                roomNurseId = sid;
                            } else if ("CAREGIVER".equals(role)) {
                                roomCaregiverId = sid;
                            }
                        }
                    }
                }
                Integer finalDoctorId = doctorStaffId != null ? doctorStaffId
                        : (roomDoctorId != null ? roomDoctorId : req.getDoctorId());
                Integer finalCaregiverId = caregiverStaffId != null ? caregiverStaffId
                        : (roomCaregiverId != null ? roomCaregiverId : req.getAssignedStaffId());

                if (finalDoctorId != null) {
                    insertAssignment(conn, newPatientId, "DOCTOR", null, finalDoctorId, managerStaffId,
                            doctorStaffId == null && roomDoctorId != null ? "Bác sĩ phụ trách phòng" : "Bác sĩ phụ trách tiếp nhận");
                    Integer docUserId = findUserIdByStaffId(conn, finalDoctorId);
                    if (docUserId != null) {
                        notifDAO.createNotification(conn, docUserId, "TASK_ASSIGNED",
                                "Phân công bệnh nhân mới: " + req.getPatientName(),
                                "Bệnh nhân " + req.getPatientName() + " (" + patientCode + ") vừa được tiếp nhận.",
                                "patient", newPatientId);
                    }
                }
                if (roomNurseId != null) {
                    insertAssignment(conn, newPatientId, "NURSE", null, roomNurseId, managerStaffId, "Y tá phụ trách phòng");
                    Integer nurseUserId = findUserIdByStaffId(conn, roomNurseId);
                    if (nurseUserId != null) {
                        notifDAO.createNotification(conn, nurseUserId, "TASK_ASSIGNED",
                                "Phân công theo dõi y tế bệnh nhân: " + req.getPatientName(),
                                "Bệnh nhân " + req.getPatientName() + " (" + patientCode + ") vừa được tiếp nhận vào phòng bạn phụ trách.",
                                "patient", newPatientId);
                    }
                }
                if (finalCaregiverId != null) {
                    insertAssignment(conn, newPatientId, "CAREGIVER", null, finalCaregiverId, managerStaffId,
                            caregiverStaffId == null && roomCaregiverId != null ? "Điều dưỡng phụ trách phòng" : "Điều dưỡng phụ trách khi tiếp nhận");
                    Integer cgUserId = findUserIdByStaffId(conn, finalCaregiverId);
                    if (cgUserId != null) {
                        notifDAO.createNotification(conn, cgUserId, "TASK_ASSIGNED",
                                "Phân công chăm sóc bệnh nhân: " + req.getPatientName(),
                                "Bạn được phân công chăm sóc bệnh nhân " + req.getPatientName() + " (" + patientCode + ").",
                                "patient", newPatientId);
                    }
                }

                // 7. Update family_request -> ACCEPTED
                String updateReqSql = "UPDATE family_request SET "
                        + "patient_id = ?, "
                        + "received_by = COALESCE(?, received_by), "
                        + "doctor_id = COALESCE(?, doctor_id), "
                        + "assigned_staff_id = COALESCE(?, assigned_staff_id), "
                        + "capacity_note = COALESCE(NULLIF(?, ''), capacity_note), "
                        + "response = ?, "
                        + "responded_at = NOW(), "
                        + "status = 'ACCEPTED' "
                        + "WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateReqSql)) {
                    ps.setInt(1, newPatientId);
                    setNullableInt(ps, 2, managerStaffId);
                    setNullableInt(ps, 3, finalDoctorId);
                    setNullableInt(ps, 4, finalCaregiverId);
                    ps.setString(5, capacityNote == null ? "" : capacityNote.trim());
                    ps.setString(6, responseMessage);
                    ps.setInt(7, req.getId());
                    ps.executeUpdate();
                }

                // 8. Notify Family
                notifDAO.createNotification(conn, req.getFamilyUserId(), "REQUEST_UPDATE",
                        "Yêu cầu tiếp nhận đã được chấp nhận (" + patientCode + ")",
                        "Hồ sơ bệnh nhân " + req.getPatientName() + " đã được tạo với mã " + patientCode
                        + " tại " + bedLabel + ". " + responseMessage,
                        "family_request", req.getId());

                conn.commit();
                return newPatientId;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }
        }
    }

    private String generateNextPatientCode(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 AS next_seq FROM patient";
        int seq = 1;
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                seq = rs.getInt("next_seq");
            }
        }
        return String.format("BN%05d", seq);
    }

    private void insertAssignment(Connection conn, int patientId, String assignType,
            Integer bedId, Integer staffId, Integer assignedBy, String note) throws SQLException {
        String sql = "INSERT INTO patient_assignment (patient_id, assign_type, bed_id, staff_id, from_date, assigned_by, note) "
                + "VALUES (?, ?, ?, ?, CURDATE(), ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setString(2, assignType);
            setNullableInt(ps, 3, bedId);
            setNullableInt(ps, 4, staffId);
            setNullableInt(ps, 5, assignedBy);
            ps.setString(6, note);
            ps.executeUpdate();
        }
    }

    private static void setNullableInt(PreparedStatement ps, int idx, Integer val) throws SQLException {
        if (val == null) {
            ps.setNull(idx, Types.INTEGER);
        } else {
            ps.setInt(idx, val);
        }
    }

    private static void setNullableString(PreparedStatement ps, int idx, String val) throws SQLException {
        if (val == null || val.trim().isEmpty()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, val.trim());
        }
    }
}
