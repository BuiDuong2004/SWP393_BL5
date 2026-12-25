package dao;

import common.AuthGuard;
import common.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.OptionItem;
import model.Patient;
import model.PatientFamily;

public class PatientDAO {

    private static final String PATIENT_SELECT =
            "SELECT p.*, "
            + "(SELECT rm.name FROM patient_assignment pa JOIN bed b ON pa.bed_id = b.id JOIN room rm ON b.room_id = rm.id "
            + " WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL LIMIT 1) AS room_name, "
            + "(SELECT b.bed_number FROM patient_assignment pa JOIN bed b ON pa.bed_id = b.id "
            + " WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL LIMIT 1) AS bed_number, "
            + "(SELECT GROUP_CONCAT(DISTINCT u.full_name SEPARATOR ', ') FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id "
            + " WHERE pa.patient_id = p.id AND pa.assign_type = 'DOCTOR' AND pa.to_date IS NULL) AS doctor_name, "
            + "(SELECT GROUP_CONCAT(DISTINCT u.full_name SEPARATOR ', ') FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id "
            + " WHERE pa.patient_id = p.id AND pa.assign_type = 'NURSE' AND pa.to_date IS NULL) AS nurse_name, "
            + "(SELECT GROUP_CONCAT(DISTINCT u.full_name SEPARATOR ', ') FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id "
            + " WHERE pa.patient_id = p.id AND pa.assign_type = 'CAREGIVER' AND pa.to_date IS NULL) AS caregiver_name, "
            + "(SELECT GROUP_CONCAT(CONCAT(u.full_name, ' (', pf.relationship, ')') ORDER BY pf.is_primary DESC SEPARATOR ', ') "
            + " FROM patient_family pf JOIN users u ON pf.family_user_id = u.user_id WHERE pf.patient_id = p.id) AS primary_family_summary "
            + "FROM patient p ";

    public List<Patient> searchPatients(String keyword, String admissionStatus)
            throws SQLException, ClassNotFoundException {
        List<Patient> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(PATIENT_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            sql.append("AND (p.patient_code LIKE ? OR p.full_name LIKE ? OR p.id_card_no LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (admissionStatus != null && !admissionStatus.trim().isEmpty()) {
            sql.append("AND p.admission_status = ? ");
            params.add(admissionStatus.trim());
        }
        sql.append("ORDER BY FIELD(p.admission_status,'ADMITTED','DISCHARGED','DECEASED'), p.created_at DESC");

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPatient(rs));
                }
            }
        }
        return list;
    }

    public Patient findById(int id) throws SQLException, ClassNotFoundException {
        String sql = PATIENT_SELECT + "WHERE p.id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPatient(rs) : null;
            }
        }
    }

    public List<Patient> findByFamilyUserId(int familyUserId) throws SQLException, ClassNotFoundException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT p.*, pf.relationship, pf.is_primary, pf.notify_level, "
                + "(SELECT rm.name FROM patient_assignment pa JOIN bed b ON pa.bed_id = b.id JOIN room rm ON b.room_id = rm.id "
                + " WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL LIMIT 1) AS room_name, "
                + "(SELECT b.bed_number FROM patient_assignment pa JOIN bed b ON pa.bed_id = b.id "
                + " WHERE pa.patient_id = p.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL LIMIT 1) AS bed_number, "
                + "(SELECT GROUP_CONCAT(DISTINCT u.full_name SEPARATOR ', ') FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id "
                + " WHERE pa.patient_id = p.id AND pa.assign_type = 'DOCTOR' AND pa.to_date IS NULL) AS doctor_name, "
                + "(SELECT GROUP_CONCAT(DISTINCT u.full_name SEPARATOR ', ') FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id "
                + " WHERE pa.patient_id = p.id AND pa.assign_type = 'NURSE' AND pa.to_date IS NULL) AS nurse_name, "
                + "(SELECT GROUP_CONCAT(DISTINCT u.full_name SEPARATOR ', ') FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id "
                + " WHERE pa.patient_id = p.id AND pa.assign_type = 'CAREGIVER' AND pa.to_date IS NULL) AS caregiver_name, "
                + "NULL AS primary_family_summary "
                + "FROM patient_family pf "
                + "JOIN patient p ON pf.patient_id = p.id "
                + "WHERE pf.family_user_id = ? "
                + "ORDER BY pf.is_primary DESC, p.admitted_at DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, familyUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Patient p = mapPatient(rs);
                    p.setRelationship(rs.getString("relationship"));
                    p.setPrimaryFamily(rs.getBoolean("is_primary"));
                    p.setNotifyLevel(rs.getString("notify_level"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    /**
     * Đảm bảo số CCCD chưa thuộc bệnh nhân đang nội trú / đã mất hoặc một đơn xin tiếp nhận đang mở khác.
     */
    public static void ensureIdCardAvailable(Connection conn, String idCardNo,
            Integer excludePatientId, Integer excludeRequestId) throws SQLException {
        if (idCardNo == null || idCardNo.trim().isEmpty()) {
            return;
        }
        String cleanCccd = idCardNo.replaceAll("\\s+", "");

        String patientSql = "SELECT id, patient_code, full_name, admission_status "
                + "FROM patient WHERE REPLACE(id_card_no, ' ', '') = ? "
                + "AND admission_status IN ('ADMITTED', 'DECEASED') "
                + (excludePatientId != null ? "AND id <> ? " : "")
                + "ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(patientSql)) {
            ps.setString(1, cleanCccd);
            if (excludePatientId != null) {
                ps.setInt(2, excludePatientId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("admission_status");
                    String code = rs.getString("patient_code");
                    String name = rs.getString("full_name");
                    if ("DECEASED".equals(status)) {
                        throw new IllegalArgumentException(
                                "Số CCCD này trùng với hồ sơ bệnh nhân đã mất trong hệ thống ("
                                + code + " - " + name + ").");
                    }
                    throw new IllegalArgumentException(
                            "Số CCCD này đang thuộc hồ sơ bệnh nhân đang nội trú ("
                            + code + " - " + name + ").");
                }
            }
        }

        String reqSql = "SELECT id, patient_name, content FROM family_request "
                + "WHERE request_type = 'ADMISSION' "
                + "AND status IN ('SUBMITTED', 'RECEIVED', 'ASSESSING', 'IN_PROGRESS') "
                + (excludeRequestId != null ? "AND id <> ? " : "")
                + "ORDER BY id DESC";
        try (PreparedStatement ps = conn.prepareStatement(reqSql)) {
            if (excludeRequestId != null) {
                ps.setInt(1, excludeRequestId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.FamilyRequest probe = new model.FamilyRequest();
                    probe.setContent(rs.getString("content"));
                    String existingCccd = probe.getIdCardNo();
                    if (existingCccd != null && cleanCccd.equals(existingCccd.replaceAll("\\s+", ""))) {
                        int existingId = rs.getInt("id");
                        String patientName = rs.getString("patient_name");
                        throw new IllegalArgumentException(
                                "Số CCCD này đang có yêu cầu xin tiếp nhận #" + existingId
                                + (patientName != null && !patientName.trim().isEmpty()
                                        ? " (" + patientName.trim() + ")" : "")
                                + " đang chờ xử lý.");
                    }
                }
            }
        }
    }

    public boolean updateProfile(Patient p) throws SQLException, ClassNotFoundException {
        String updatePatientSql = "UPDATE patient SET full_name = ?, date_of_birth = ?, gender = ?, "
                + "id_card_no = ?, address = ?, admission_status = ?, "
                + "discharged_at = CASE WHEN ? IN ('DISCHARGED','DECEASED') AND discharged_at IS NULL THEN NOW() "
                + "                     WHEN ? = 'ADMITTED' THEN NULL ELSE discharged_at END, "
                + "cognitive_level = ?, mmse_score = ?, medical_history = ?, allergies = ?, "
                + "mobility_level = ?, self_care_level = ?, diet_habits = ?, hobbies = ?, "
                + "wandering_risk = ?, fall_risk = ? "
                + "WHERE id = ?";
        String releaseBedSql = "UPDATE bed b "
                + "JOIN patient_assignment pa ON pa.bed_id = b.id "
                + "SET b.status = 'AVAILABLE' "
                + "WHERE pa.patient_id = ? AND pa.assign_type = 'BED' AND pa.to_date IS NULL AND b.status = 'OCCUPIED'";
        String closeAssignmentsSql = "UPDATE patient_assignment SET to_date = CURDATE() "
                + "WHERE patient_id = ? AND to_date IS NULL";

        try (Connection conn = DBContext.getConnection()) {
            boolean oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String currentIdCard = null;
                try (PreparedStatement psCur = conn.prepareStatement("SELECT id_card_no FROM patient WHERE id = ? FOR UPDATE")) {
                    psCur.setInt(1, p.getId());
                    try (ResultSet rsCur = psCur.executeQuery()) {
                        if (rsCur.next()) {
                            currentIdCard = rsCur.getString("id_card_no");
                        }
                    }
                }
                String newIdCard = p.getIdCardNo() == null ? "" : p.getIdCardNo().replaceAll("\\s+", "");
                String oldNormalized = currentIdCard == null ? "" : currentIdCard.replaceAll("\\s+", "");
                if (!newIdCard.isEmpty() && !newIdCard.equals(oldNormalized)) {
                    ensureIdCardAvailable(conn, newIdCard, p.getId(), null);
                }

                boolean updated;
                try (PreparedStatement ps = conn.prepareStatement(updatePatientSql)) {
                    ps.setString(1, p.getFullName());
                    ps.setDate(2, p.getDateOfBirth());
                    ps.setString(3, p.getGender());
                    ps.setString(4, emptyToNull(p.getIdCardNo()));
                    ps.setString(5, emptyToNull(p.getAddress()));
                    ps.setString(6, p.getAdmissionStatus());
                    ps.setString(7, p.getAdmissionStatus());
                    ps.setString(8, p.getAdmissionStatus());
                    ps.setString(9, p.getCognitiveLevel());
                    if (p.getMmseScore() == null) {
                        ps.setNull(10, Types.INTEGER);
                    } else {
                        ps.setInt(10, p.getMmseScore());
                    }
                    ps.setString(11, emptyToNull(p.getMedicalHistory()));
                    ps.setString(12, emptyToNull(p.getAllergies()));
                    ps.setString(13, p.getMobilityLevel());
                    ps.setString(14, p.getSelfCareLevel());
                    ps.setString(15, emptyToNull(p.getDietHabits()));
                    ps.setString(16, emptyToNull(p.getHobbies()));
                    ps.setString(17, p.getWanderingRisk());
                    ps.setString(18, p.getFallRisk());
                    ps.setInt(19, p.getId());
                    updated = ps.executeUpdate() > 0;
                }

                if (updated && ("DISCHARGED".equals(p.getAdmissionStatus()) || "DECEASED".equals(p.getAdmissionStatus()))) {
                    try (PreparedStatement psBed = conn.prepareStatement(releaseBedSql)) {
                        psBed.setInt(1, p.getId());
                        psBed.executeUpdate();
                    }
                    try (PreparedStatement psAssign = conn.prepareStatement(closeAssignmentsSql)) {
                        psAssign.setInt(1, p.getId());
                        psAssign.executeUpdate();
                    }
                }

                conn.commit();
                return updated;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public List<PatientFamily> findFamilyLinksByPatientId(int patientId)
            throws SQLException, ClassNotFoundException {
        List<PatientFamily> list = new ArrayList<>();
        String sql = "SELECT pf.*, u.full_name, u.email, u.phone "
                + "FROM patient_family pf "
                + "JOIN users u ON pf.family_user_id = u.user_id "
                + "WHERE pf.patient_id = ? "
                + "ORDER BY pf.is_primary DESC, pf.id ASC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PatientFamily pf = new PatientFamily();
                    pf.setId(rs.getInt("id"));
                    pf.setPatientId(rs.getInt("patient_id"));
                    pf.setFamilyUserId(rs.getInt("family_user_id"));
                    pf.setRelationship(rs.getString("relationship"));
                    pf.setPrimary(rs.getBoolean("is_primary"));
                    pf.setNotifyLevel(rs.getString("notify_level"));
                    pf.setFamilyName(rs.getString("full_name"));
                    pf.setFamilyEmail(rs.getString("email"));
                    pf.setFamilyPhone(rs.getString("phone"));
                    list.add(pf);
                }
            }
        }
        return list;
    }

    public void linkFamily(int patientId, int familyUserId, String relationship,
            boolean isPrimary, String notifyLevel) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO patient_family (patient_id, family_user_id, relationship, is_primary, notify_level) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE relationship = VALUES(relationship), is_primary = VALUES(is_primary), notify_level = VALUES(notify_level)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, familyUserId);
            ps.setString(3, relationship);
            ps.setBoolean(4, isPrimary);
            ps.setString(5, notifyLevel);
            ps.executeUpdate();
        }
    }

    public boolean unlinkFamily(int linkId, int patientId) throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            boolean oldAutoCommit = conn.getAutoCommit();
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                int totalLinks = 0;
                boolean targetFound = false;
                boolean targetPrimary = false;
                int anyRemainingPrimaryCount = 0;
                Integer fallbackLinkId = null;

                String lockSql = "SELECT id, is_primary FROM patient_family WHERE patient_id = ? ORDER BY id ASC FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setInt(1, patientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            totalLinks++;
                            int id = rs.getInt("id");
                            boolean primary = rs.getBoolean("is_primary");
                            if (id == linkId) {
                                targetFound = true;
                                targetPrimary = primary;
                            } else {
                                if (fallbackLinkId == null) {
                                    fallbackLinkId = id;
                                }
                                if (primary) {
                                    anyRemainingPrimaryCount++;
                                }
                            }
                        }
                    }
                }

                if (!targetFound) {
                    throw new IllegalArgumentException("Không tìm thấy liên kết Family cần gỡ.");
                }
                if (totalLinks <= 1) {
                    throw new IllegalArgumentException("Không thể gỡ tài khoản Family liên kết cuối cùng của bệnh nhân.");
                }

                boolean deleted;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM patient_family WHERE id = ? AND patient_id = ?")) {
                    ps.setInt(1, linkId);
                    ps.setInt(2, patientId);
                    deleted = ps.executeUpdate() > 0;
                }

                if (deleted && targetPrimary && anyRemainingPrimaryCount == 0 && fallbackLinkId != null) {
                    try (PreparedStatement psPromote = conn.prepareStatement("UPDATE patient_family SET is_primary = 1 WHERE id = ?")) {
                        psPromote.setInt(1, fallbackLinkId);
                        psPromote.executeUpdate();
                    }
                }

                conn.commit();
                return deleted;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public List<OptionItem> findActiveFamilyUsers() throws SQLException, ClassNotFoundException {
        List<OptionItem> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.email, u.phone "
                + "FROM users u JOIN roles r ON u.role_id = r.role_id "
                + "WHERE r.role_name = 'FAMILY' AND u.status = 'ACTIVE' "
                + "ORDER BY u.full_name ASC";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new OptionItem(
                        rs.getInt("user_id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        null
                ));
            }
        }
        return list;
    }

    public List<OptionItem> findRecentHealthRecords(int patientId, int limit)
            throws SQLException, ClassNotFoundException {
        List<OptionItem> list = new ArrayList<>();
        String sql = "SELECT hr.id, hr.record_type, hr.recorded_at, hr.systolic_bp, hr.diastolic_bp, "
                + "hr.heart_rate, hr.temperature, hr.spo2, hr.diagnosis, hr.content, hr.is_abnormal "
                + "FROM health_record hr WHERE hr.patient_id = ? "
                + "ORDER BY hr.recorded_at DESC LIMIT ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StringBuilder summary = new StringBuilder();
                    String bpSys = rs.getString("systolic_bp");
                    String bpDia = rs.getString("diastolic_bp");
                    if (bpSys != null && bpDia != null) {
                        summary.append("HA: ").append(bpSys).append("/").append(bpDia).append(" mmHg | ");
                    }
                    String temp = rs.getString("temperature");
                    if (temp != null) {
                        summary.append("Nhiệt độ: ").append(temp).append("°C | ");
                    }
                    String spo2 = rs.getString("spo2");
                    if (spo2 != null) {
                        summary.append("SpO2: ").append(spo2).append("% | ");
                    }
                    if (rs.getString("diagnosis") != null) {
                        summary.append(rs.getString("diagnosis")).append(" ");
                    }
                    if (rs.getString("content") != null) {
                        summary.append(rs.getString("content"));
                    }
                    list.add(new OptionItem(
                            rs.getInt("id"),
                            rs.getString("record_type"),
                            summary.toString().trim(),
                            AuthGuard.formatDateTime(rs, "recorded_at"),
                            rs.getBoolean("is_abnormal") ? "ABNORMAL" : "NORMAL"
                    ));
                }
            }
        }
        return list;
    }

    public List<OptionItem> findRecentCareTasks(int patientId, int limit)
            throws SQLException, ClassNotFoundException {
        List<OptionItem> list = new ArrayList<>();
        String sql = "SELECT ct.id, ct.task_type, ct.title, ct.status, ct.scheduled_at, ct.result_note "
                + "FROM care_task ct WHERE ct.patient_id = ? "
                + "ORDER BY ct.scheduled_at DESC LIMIT ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OptionItem(
                            rs.getInt("id"),
                            rs.getString("task_type"),
                            rs.getString("title"),
                            AuthGuard.formatDateTime(rs, "scheduled_at"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    public List<OptionItem> findRecentIncidents(int patientId, int limit)
            throws SQLException, ClassNotFoundException {
        List<OptionItem> list = new ArrayList<>();
        String sql = "SELECT i.id, i.incident_type, i.severity, i.occurred_at, i.description, i.status "
                + "FROM incident i WHERE i.patient_id = ? "
                + "ORDER BY i.occurred_at DESC LIMIT ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OptionItem(
                            rs.getInt("id"),
                            rs.getString("severity"),
                            rs.getString("description"),
                            AuthGuard.formatDateTime(rs, "occurred_at"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    private Patient mapPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setPatientCode(rs.getString("patient_code"));
        p.setFullName(rs.getString("full_name"));
        p.setDateOfBirth(AuthGuard.readDate(rs, "date_of_birth"));
        p.setGender(rs.getString("gender"));
        p.setIdCardNo(rs.getString("id_card_no"));
        p.setAddress(rs.getString("address"));
        p.setAdmissionStatus(rs.getString("admission_status"));
        p.setAdmittedAt(AuthGuard.readTimestamp(rs, "admitted_at"));
        p.setDischargedAt(AuthGuard.readTimestamp(rs, "discharged_at"));
        p.setCognitiveLevel(rs.getString("cognitive_level"));
        int mmse = rs.getInt("mmse_score");
        p.setMmseScore(rs.wasNull() ? null : mmse);
        p.setMedicalHistory(rs.getString("medical_history"));
        p.setAllergies(rs.getString("allergies"));
        p.setMobilityLevel(rs.getString("mobility_level"));
        p.setSelfCareLevel(rs.getString("self_care_level"));
        p.setDietHabits(rs.getString("diet_habits"));
        p.setHobbies(rs.getString("hobbies"));
        p.setWanderingRisk(rs.getString("wandering_risk"));
        p.setFallRisk(rs.getString("fall_risk"));
        p.setCreatedAt(AuthGuard.readTimestamp(rs, "created_at"));
        p.setUpdatedAt(AuthGuard.readTimestamp(rs, "updated_at"));

        p.setRoomName(rs.getString("room_name"));
        p.setBedNumber(rs.getString("bed_number"));
        p.setDoctorName(rs.getString("doctor_name"));
        p.setNurseName(rs.getString("nurse_name"));
        p.setCaregiverName(rs.getString("caregiver_name"));
        p.setPrimaryFamilySummary(rs.getString("primary_family_summary"));
        return p;
    }

    private static String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
