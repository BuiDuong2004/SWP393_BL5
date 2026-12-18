package dao;

import common.AuthGuard;
import common.DBContext;
import common.MedicalFileStorage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.FamilyRequest;

public class FamilyRequestDAO {

    private static final String BASE_SELECT =
            "SELECT fr.*, br.bed_id AS reserved_bed_id, "
            + "CONCAT(rr.room_code, ' - ', rr.name, ' / Giường ', rb.bed_number) AS reserved_bed_label, "
            + "fu.full_name AS family_name, fu.email AS family_email, fu.phone AS family_phone, "
            + "p.patient_code, p.full_name AS linked_patient_name, "
            + "um.full_name AS manager_name, ud.full_name AS doctor_name, us.full_name AS assigned_staff_name, "
            + "(SELECT pa.staff_id FROM patient_assignment pa WHERE pa.patient_id = fr.patient_id AND pa.assign_type = 'DOCTOR' AND pa.to_date IS NULL ORDER BY pa.id DESC LIMIT 1) AS patient_doctor_id, "
            + "(SELECT u.full_name FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id WHERE pa.patient_id = fr.patient_id AND pa.assign_type = 'DOCTOR' AND pa.to_date IS NULL ORDER BY pa.id DESC LIMIT 1) AS patient_doctor_name, "
            + "(SELECT pa.staff_id FROM patient_assignment pa WHERE pa.patient_id = fr.patient_id AND pa.assign_type = 'CAREGIVER' AND pa.to_date IS NULL ORDER BY pa.id DESC LIMIT 1) AS patient_caregiver_id, "
            + "(SELECT u.full_name FROM patient_assignment pa JOIN staff s ON pa.staff_id = s.id JOIN users u ON s.user_id = u.user_id WHERE pa.patient_id = fr.patient_id AND pa.assign_type = 'CAREGIVER' AND pa.to_date IS NULL ORDER BY pa.id DESC LIMIT 1) AS patient_caregiver_name, "
            + "(SELECT CONCAT(ar.room_code, ' - ', ar.name, ' / Giường ', ab.bed_number) "
            + "FROM patient_assignment apa JOIN bed ab ON ab.id = apa.bed_id "
            + "JOIN room ar ON ar.id = ab.room_id WHERE apa.patient_id = fr.patient_id "
            + "AND apa.assign_type = 'BED' AND apa.to_date IS NULL ORDER BY apa.id DESC LIMIT 1) AS assigned_bed_label "
            + "FROM family_request fr "
            + "LEFT JOIN bed_reservation br ON br.family_request_id = fr.id "
            + "LEFT JOIN bed rb ON rb.id = br.bed_id LEFT JOIN room rr ON rr.id = rb.room_id "
            + "JOIN users fu ON fr.family_user_id = fu.user_id "
            + "LEFT JOIN patient p ON fr.patient_id = p.id "
            + "LEFT JOIN staff sm ON fr.received_by = sm.id LEFT JOIN users um ON sm.user_id = um.user_id "
            + "LEFT JOIN staff sd ON fr.doctor_id = sd.id LEFT JOIN users ud ON sd.user_id = ud.user_id "
            + "LEFT JOIN staff ss ON fr.assigned_staff_id = ss.id LEFT JOIN users us ON ss.user_id = us.user_id ";

    public int insert(FamilyRequest req) throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            return insert(conn, req);
        }
    }

    public int insert(Connection conn, FamilyRequest req) throws SQLException {
        String sql = "INSERT INTO family_request "
                + "(request_type, family_user_id, patient_id, patient_name, patient_dob, patient_gender, "
                + "desired_admit_date, title, content, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'SUBMITTED')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, req.getRequestType());
            ps.setInt(2, req.getFamilyUserId());
            setNullableInt(ps, 3, req.getPatientId());
            setNullableString(ps, 4, req.getPatientName());
            setNullableDate(ps, 5, req.getPatientDob());
            setNullableString(ps, 6, req.getPatientGender());
            setNullableDate(ps, 7, req.getDesiredAdmitDate());
            ps.setString(8, req.getTitle());
            ps.setString(9, req.getContent());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public List<FamilyRequest> findByFamilyUserId(int familyUserId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        return findByFamilyUserId(familyUserId, typeFilter, statusFilter, null, null);
    }

    public List<FamilyRequest> findByFamilyUserId(int familyUserId, String typeFilter, String statusFilter,
            Date fromDate, Date toDate) throws SQLException, ClassNotFoundException {
        List<FamilyRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE fr.family_user_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(familyUserId);
        appendTypeStatusFilters(sql, params, typeFilter, statusFilter);
        if (fromDate != null) {
            sql.append("AND fr.created_at >= ? ");
            params.add(Timestamp.valueOf(fromDate.toLocalDate().atStartOfDay()));
        }
        if (toDate != null) {
            sql.append("AND fr.created_at < ? ");
            params.add(Timestamp.valueOf(toDate.toLocalDate().plusDays(1).atStartOfDay()));
        }
        sql.append("ORDER BY fr.created_at DESC, fr.id DESC");
        return executeQuery(sql.toString(), params, list);
    }

    public List<FamilyRequest> findQueue(String typeFilter, String statusFilter, String keyword)
            throws SQLException, ClassNotFoundException {
        List<FamilyRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE fr.request_type <> 'ADMISSION' ");
        List<Object> params = new ArrayList<>();
        appendTypeStatusFilters(sql, params, typeFilter, statusFilter);
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            sql.append("AND (fr.title LIKE ? OR fr.patient_name LIKE ? OR fu.full_name LIKE ? OR p.full_name LIKE ? OR p.patient_code LIKE ?) ");
            for (int i = 0; i < 5; i++) {
                params.add(like);
            }
        }
        sql.append("ORDER BY fr.created_at DESC, fr.id DESC");
        return executeQuery(sql.toString(), params, list);
    }

    public int[] countCareRequestSummary() throws SQLException, ClassNotFoundException {
        String sql = "SELECT "
                + "SUM(CASE WHEN status = 'SUBMITTED' THEN 1 ELSE 0 END) AS submitted_cnt, "
                + "SUM(CASE WHEN status IN ('RECEIVED','ASSESSING','IN_PROGRESS') THEN 1 ELSE 0 END) AS in_progress_cnt, "
                + "SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_cnt "
                + "FROM family_request "
                + "WHERE request_type <> 'ADMISSION'";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new int[]{
                    rs.getInt("submitted_cnt"),
                    rs.getInt("in_progress_cnt"),
                    rs.getInt("resolved_cnt")
                };
            }
        }
        return new int[]{0, 0, 0};
    }

    public List<FamilyRequest> findAdmissionDecisions(String statusFilter)
            throws SQLException, ClassNotFoundException {
        List<FamilyRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT)
                .append("WHERE fr.request_type = 'ADMISSION' ");
        List<Object> params = new ArrayList<>();
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            String st = statusFilter.trim();
            if ("ACTIVE".equals(st)) {
                sql.append("AND fr.status IN ('RECEIVED','ASSESSING','IN_PROGRESS') ");
            } else if ("DONE".equals(st)) {
                sql.append("AND fr.status IN ('ACCEPTED','RESOLVED') ");
            } else if ("ENDED".equals(st)) {
                sql.append("AND fr.status IN ('REJECTED','CLOSED') ");
            } else {
                sql.append("AND fr.status = ? ");
                params.add(st);
            }
        }
        sql.append("ORDER BY fr.created_at DESC, fr.id DESC");
        return executeQuery(sql.toString(), params, list);
    }

    public List<FamilyRequest> findForDoctor(Integer doctorStaffId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        List<FamilyRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT)
                .append("WHERE (");
        List<Object> params = new ArrayList<>();
        if (doctorStaffId != null) {
            sql.append("fr.doctor_id = ? OR (fr.doctor_id IS NULL AND fr.request_type = 'ADMISSION' AND fr.status IN ('SUBMITTED','RECEIVED','ASSESSING'))");
            params.add(doctorStaffId);
        } else {
            sql.append("fr.request_type = 'ADMISSION' OR fr.status IN ('ASSESSING','RECEIVED','IN_PROGRESS')");
        }
        sql.append(") ");
        appendTypeStatusFilters(sql, params, typeFilter, statusFilter);
        sql.append("ORDER BY fr.created_at DESC, fr.id DESC");
        return executeQuery(sql.toString(), params, list);
    }

    public List<FamilyRequest> findCareConsultationsForDoctor(Integer doctorStaffId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        return findCareRequestsByAssigneeColumn("doctor_id", doctorStaffId, typeFilter, statusFilter);
    }

    public List<FamilyRequest> findCareRequestsForAssignedStaff(Integer staffId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        return findCareRequestsByAssigneeColumn("assigned_staff_id", staffId, typeFilter, statusFilter);
    }

    private List<FamilyRequest> findCareRequestsByAssigneeColumn(String columnName, Integer staffId,
            String typeFilter, String statusFilter) throws SQLException, ClassNotFoundException {
        List<FamilyRequest> list = new ArrayList<>();
        if (staffId == null) {
            return list;
        }
        StringBuilder sql = new StringBuilder(BASE_SELECT)
                .append("WHERE fr.request_type <> 'ADMISSION' AND fr.").append(columnName).append(" = ? ");
        List<Object> params = new ArrayList<>();
        params.add(staffId);
        appendTypeStatusFilters(sql, params, typeFilter, statusFilter);
        sql.append("ORDER BY fr.created_at DESC, fr.id DESC");
        return executeQuery(sql.toString(), params, list);
    }

    public FamilyRequest findById(int id) throws SQLException, ClassNotFoundException {
        String sql = BASE_SELECT + "WHERE fr.id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean receiveAndAssign(int requestId, Integer managerStaffId, Integer doctorStaffId,
            Integer assignedStaffId, String newStatus, String capacityNote, String managerResponse)
            throws SQLException, ClassNotFoundException {
        String sql = "UPDATE family_request SET "
                + "received_by = COALESCE(?, received_by), "
                + "doctor_id = ?, "
                + "assigned_staff_id = ?, "
                + "status = ?, "
                + "capacity_note = COALESCE(NULLIF(?, ''), capacity_note), "
                + "response = COALESCE(NULLIF(?, ''), response), "
                + "responded_at = CASE WHEN NULLIF(?, '') IS NOT NULL THEN NOW() ELSE responded_at END "
                + "WHERE id = ?";
        return statusUpdate(requestId, newStatus, sql, ps -> {
            setNullableInt(ps, 1, managerStaffId);
            setNullableInt(ps, 2, doctorStaffId);
            setNullableInt(ps, 3, assignedStaffId);
            ps.setString(4, newStatus);
            ps.setString(5, capacityNote == null ? "" : capacityNote.trim());
            String resp = managerResponse == null ? "" : managerResponse.trim();
            ps.setString(6, resp);
            ps.setString(7, resp);
            ps.setInt(8, requestId);
        });
    }

    public boolean saveDoctorAssessment(int requestId, Integer doctorStaffId, String assessmentNote,
            String responseNote, String nextStatus) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE family_request SET "
                + "doctor_id = COALESCE(?, doctor_id), "
                + "assessment_note = ?, "
                + "assessed_at = NOW(), "
                + "response = COALESCE(NULLIF(?, ''), response), "
                + "responded_at = CASE WHEN NULLIF(?, '') IS NOT NULL THEN NOW() ELSE responded_at END, "
                + "status = ? "
                + "WHERE id = ?";
        return statusUpdate(requestId, nextStatus, sql, ps -> {
            setNullableInt(ps, 1, doctorStaffId);
            ps.setString(2, assessmentNote);
            String resp = responseNote == null ? "" : responseNote.trim();
            ps.setString(3, resp);
            ps.setString(4, resp);
            ps.setString(5, nextStatus);
            ps.setInt(6, requestId);
        });
    }

    public boolean saveStaffReply(int requestId, Integer staffId, String staffNote,
            String responseNote, String nextStatus) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE family_request SET "
                + "assigned_staff_id = COALESCE(?, assigned_staff_id), "
                + "capacity_note = ?, "
                + "response = COALESCE(NULLIF(?, ''), response), "
                + "responded_at = CASE WHEN NULLIF(?, '') IS NOT NULL THEN NOW() ELSE responded_at END, "
                + "status = ? "
                + "WHERE id = ?";
        return statusUpdate(requestId, nextStatus, sql, ps -> {
            setNullableInt(ps, 1, staffId);
            ps.setString(2, staffNote);
            String resp = responseNote == null ? "" : responseNote.trim();
            ps.setString(3, resp);
            ps.setString(4, resp);
            ps.setString(5, nextStatus);
            ps.setInt(6, requestId);
        });
    }

    public boolean rejectRequest(int requestId, Integer managerStaffId, String capacityNote, String response)
            throws SQLException, ClassNotFoundException {
        String sql = "UPDATE family_request SET "
                + "received_by = COALESCE(?, received_by), "
                + "capacity_note = COALESCE(NULLIF(?, ''), capacity_note), "
                + "response = ?, "
                + "responded_at = NOW(), "
                + "status = 'REJECTED' "
                + "WHERE id = ? AND status NOT IN ('ACCEPTED','RESOLVED','REJECTED','CLOSED')";
        return terminalUpdate(requestId, sql, ps -> {
            setNullableInt(ps, 1, managerStaffId);
            ps.setString(2, capacityNote == null ? "" : capacityNote.trim());
            ps.setString(3, response);
            ps.setInt(4, requestId);
        });
    }

    public boolean updateByFamily(FamilyRequest req) throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            return updateByFamily(conn, req);
        }
    }

    public boolean updateByFamily(Connection conn, FamilyRequest req) throws SQLException {
        String sql = "UPDATE family_request SET "
                + "request_type = ?, patient_id = ?, patient_name = ?, patient_dob = ?, "
                + "patient_gender = ?, desired_admit_date = ?, title = ?, content = ? "
                + "WHERE id = ? AND family_user_id = ? AND status = 'SUBMITTED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.getRequestType());
            setNullableInt(ps, 2, req.getPatientId());
            setNullableString(ps, 3, req.getPatientName());
            setNullableDate(ps, 4, req.getPatientDob());
            setNullableString(ps, 5, req.getPatientGender());
            setNullableDate(ps, 6, req.getDesiredAdmitDate());
            ps.setString(7, req.getTitle());
            ps.setString(8, req.getContent());
            ps.setInt(9, req.getId());
            ps.setInt(10, req.getFamilyUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cancelByFamily(int requestId, int familyUserId) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE family_request SET "
                + "status = 'CLOSED', "
                + "response = 'Gia đình đã hủy yêu cầu.', "
                + "responded_at = NOW() "
                + "WHERE id = ? AND family_user_id = ? AND status IN ('SUBMITTED','RECEIVED','ASSESSING','IN_PROGRESS')";
        return terminalUpdate(requestId, sql, ps -> {
            ps.setInt(1, requestId);
            ps.setInt(2, familyUserId);
        });
    }

    public boolean completeOutpatientConsultation(int requestId, Integer managerStaffId, String responseMessage)
            throws SQLException, ClassNotFoundException {
        String sql = "UPDATE family_request SET "
                + "received_by = COALESCE(?, received_by), "
                + "response = ?, "
                + "responded_at = NOW(), "
                + "status = 'RESOLVED' "
                + "WHERE id = ? AND request_type = 'ADMISSION' AND status NOT IN ('ACCEPTED','REJECTED','CLOSED')";
        return terminalUpdate(requestId, sql, ps -> {
            setNullableInt(ps, 1, managerStaffId);
            ps.setString(2, responseMessage);
            ps.setInt(3, requestId);
        });
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    private boolean statusUpdate(int requestId, String nextStatus, String sql, StatementBinder binder)
            throws SQLException, ClassNotFoundException {
        if ("RESOLVED".equals(nextStatus) || "REJECTED".equals(nextStatus) || "CLOSED".equals(nextStatus)) {
            return terminalUpdate(requestId, sql, binder);
        }
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean terminalUpdate(int requestId, String sql, StatementBinder binder)
            throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                binder.bind(ps);
                boolean updated = ps.executeUpdate() > 0;
                if (updated) BedReservationDAO.release(conn, requestId);
                conn.commit();
                return updated;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private void appendTypeStatusFilters(StringBuilder sql, List<Object> params,
            String typeFilter, String statusFilter) {
        if (typeFilter != null && !typeFilter.trim().isEmpty()) {
            sql.append("AND fr.request_type = ? ");
            params.add(typeFilter.trim());
        }
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            String st = statusFilter.trim();
            if ("ACTIVE".equals(st)) {
                sql.append("AND fr.status IN ('RECEIVED','ASSESSING','IN_PROGRESS') ");
            } else if ("DONE".equals(st)) {
                sql.append("AND fr.status IN ('ACCEPTED','RESOLVED') ");
            } else if ("ENDED".equals(st)) {
                sql.append("AND fr.status IN ('REJECTED','CLOSED') ");
            } else {
                sql.append("AND fr.status = ? ");
                params.add(st);
            }
        }
    }

    private List<FamilyRequest> executeQuery(String sql, List<Object> params, List<FamilyRequest> list)
            throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private FamilyRequest mapRow(ResultSet rs) throws SQLException {
        FamilyRequest fr = new FamilyRequest();
        fr.setId(rs.getInt("id"));
        fr.setRequestType(rs.getString("request_type"));
        fr.setFamilyUserId(rs.getInt("family_user_id"));
        fr.setPatientId(getNullableInt(rs, "patient_id"));
        fr.setPatientName(rs.getString("patient_name"));
        fr.setPatientDob(AuthGuard.readDate(rs, "patient_dob"));
        fr.setPatientGender(rs.getString("patient_gender"));
        fr.setDesiredAdmitDate(AuthGuard.readDate(rs, "desired_admit_date"));
        fr.setTitle(rs.getString("title"));
        fr.setContent(rs.getString("content"));
        fr.setStatus(rs.getString("status"));
        fr.setReceivedBy(getNullableInt(rs, "received_by"));
        fr.setDoctorId(getNullableInt(rs, "doctor_id"));
        fr.setAssignedStaffId(getNullableInt(rs, "assigned_staff_id"));
        fr.setCapacityNote(rs.getString("capacity_note"));
        fr.setAssessmentNote(rs.getString("assessment_note"));
        fr.setAssessedAt(AuthGuard.readTimestamp(rs, "assessed_at"));
        fr.setResponse(rs.getString("response"));
        fr.setRespondedAt(AuthGuard.readTimestamp(rs, "responded_at"));
        fr.setCreatedAt(AuthGuard.readTimestamp(rs, "created_at"));
        fr.setUpdatedAt(AuthGuard.readTimestamp(rs, "updated_at"));

        fr.setFamilyName(rs.getString("family_name"));
        fr.setFamilyEmail(rs.getString("family_email"));
        fr.setFamilyPhone(rs.getString("family_phone"));
        fr.setPatientCode(rs.getString("patient_code"));
        fr.setLinkedPatientName(rs.getString("linked_patient_name"));
        fr.setManagerName(rs.getString("manager_name"));
        fr.setDoctorName(rs.getString("doctor_name"));
        fr.setAssignedStaffName(rs.getString("assigned_staff_name"));
        fr.setPatientDoctorId(getNullableInt(rs, "patient_doctor_id"));
        fr.setPatientDoctorName(rs.getString("patient_doctor_name"));
        fr.setPatientCaregiverId(getNullableInt(rs, "patient_caregiver_id"));
        fr.setPatientCaregiverName(rs.getString("patient_caregiver_name"));
        fr.setReservedBedId(getNullableInt(rs, "reserved_bed_id"));
        fr.setReservedBedLabel(rs.getString("reserved_bed_label"));
        fr.setAssignedBedLabel(rs.getString("assigned_bed_label"));
        boolean hasPdf = MedicalFileStorage.hasDocx(fr.getId());
        fr.setHasAttachment(hasPdf);
        if (hasPdf) {
            fr.setAttachmentName(MedicalFileStorage.getOriginalFilename(fr.getId()));
        }
        return fr;
    }

    private static Integer getNullableInt(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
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

    private static void setNullableDate(PreparedStatement ps, int idx, Date val) throws SQLException {
        if (val == null) {
            ps.setNull(idx, Types.DATE);
        } else {
            ps.setDate(idx, val);
        }
    }
}
