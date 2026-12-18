package service;

import common.MedicalFileStorage;
import dao.*;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.AdmissionCapacity;
import model.FamilyRequest;
import model.Notification;
import model.OptionItem;
import model.Patient;
import model.PatientFamily;
import dao.ExamFormDAO;

public class AdmissionFamilyService {

    private static final Set<String> VALID_REQUEST_TYPES = new HashSet<>(
            Arrays.asList("ADMISSION", "CARE_REQUEST", "QUESTION", "BEHAVIOR_CHANGE"));
    private static final Set<String> VALID_GENDERS = new HashSet<>(Arrays.asList("M", "F", "O"));
    private static final Set<String> VALID_QUEUE_STATUSES = new HashSet<>(
            Arrays.asList("RECEIVED", "ASSESSING", "IN_PROGRESS", "RESOLVED", "CLOSED"));
    private static final Set<String> VALID_COGNITIVE = new HashSet<>(
            Arrays.asList("MILD", "MODERATE", "SEVERE"));
    private static final Set<String> VALID_MOBILITY = new HashSet<>(
            Arrays.asList("INDEPENDENT", "ASSISTED", "WHEELCHAIR", "BEDRIDDEN"));
    private static final Set<String> VALID_SELF_CARE = new HashSet<>(
            Arrays.asList("INDEPENDENT", "PARTIAL", "FULL_ASSISTANCE"));
    private static final Set<String> VALID_RISK = new HashSet<>(
            Arrays.asList("LOW", "MEDIUM", "HIGH"));
    private static final Set<String> VALID_ADMISSION_STATUS = new HashSet<>(
            Arrays.asList("ADMITTED", "DISCHARGED", "DECEASED"));
    private static final Set<String> VALID_NOTIFY_LEVEL = new HashSet<>(
            Arrays.asList("ALL", "INCIDENT_ONLY", "NONE"));
    private static final Map<String, String> ROOM_PREFERENCES;

    static {
        Map<String, String> prefs = new LinkedHashMap<>();
        prefs.put("STANDARD", "Phòng tiêu chuẩn (nhiều giường)");
        prefs.put("DOUBLE", "Phòng 2 giường (yên tĩnh)");
        prefs.put("SINGLE", "Phòng đơn (riêng tư, 1 giường)");
        ROOM_PREFERENCES = Collections.unmodifiableMap(prefs);
    }

    private final FamilyRequestDAO requestDAO = new FamilyRequestDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final CapacityDAO capacityDAO = new CapacityDAO();
    private final BedReservationDAO bedReservationDAO = new BedReservationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ExamFormDAO examDAO = new ExamFormDAO();


    // ==================== B1 & B2: FAMILY REQUESTS ====================

    public List<OptionItem> getRoomPreferenceOptions() {
        List<OptionItem> list = new ArrayList<>();
        for (Map.Entry<String, String> entry : ROOM_PREFERENCES.entrySet()) {
            list.add(new OptionItem(0, entry.getKey(), entry.getValue(), null, null));
        }
        return list;
    }

    public int submitFamilyRequest(int familyUserId, String requestType, Integer patientId,
                                   String patientName, String patientDobStr, String patientGender,
                                   String idCardNo, String address,
                                   String desiredAdmitDateStr, String stayType, String expectedDepartureDateStr,
                                   String roomPreference, String title, String content, Part pdfPart)
            throws SQLException, ClassNotFoundException, IOException {
        if (!VALID_REQUEST_TYPES.contains(requestType)) {

            throw new IllegalArgumentException("Loại yêu cầu không hợp lệ.");
        }
        String cleanTitle = requireText(title, "Vui lòng nhập tiêu đề yêu cầu.");
        String cleanContent = requireText(content, "Vui lòng nhập nội dung chi tiết.");

        FamilyRequest req = new FamilyRequest();
        req.setRequestType(requestType);
        req.setFamilyUserId(familyUserId);
        req.setTitle(cleanTitle);
        req.setContent(cleanContent);

        Map<String, String> exam = null; // dữ liệu Mẫu 03 đọc từ file Word
        if ("ADMISSION".equals(requestType)) {
            req.setPatientName(requireText(patientName, "Vui lòng nhập họ tên người cần tiếp nhận."));
            req.setPatientDob(parseBirthDate(patientDobStr, "Vui lòng chọn ngày sinh hợp lệ (năm 4 chữ số, không vượt quá hôm nay)."));
            if (!VALID_GENDERS.contains(patientGender)) {
                throw new IllegalArgumentException("Vui lòng chọn giới tính hợp lệ.");
            }
            req.setPatientGender(patientGender);
            String cleanIdCard = validateIdCard(idCardNo);
            String cleanAddress = validateAddress(address);
            Date admitDate = parseRequiredFutureOrCurrentDate(desiredAdmitDateStr,
                    "Vui lòng chọn ngày dự kiến vào viện hợp lệ (từ hôm nay đến năm 2099).");
            req.setDesiredAdmitDate(admitDate);
            req.setContent(buildStayContent(stayType, admitDate, expectedDepartureDateStr,
                    roomPreference, cleanIdCard, cleanAddress, cleanContent));
            req.setPatientId(null);
            exam = MedicalFileStorage.validateDocxPart(pdfPart); // null nếu không có file
        } else {
            req.setPatientId(validateCareRequestPatient(familyUserId, requestType, patientId));
        }
        int newId = "ADMISSION".equals(requestType)
                ? bedReservationDAO.createWithReservation(req, requestDAO)
                : requestDAO.insert(req);
        if ("ADMISSION".equals(requestType) && pdfPart != null && pdfPart.getSize() > 0 && newId > 0) {
            try {
                MedicalFileStorage.saveDocx(newId, pdfPart);
                if (exam != null) {
                    examDAO.save(newId, MedicalFileStorage.getOriginalFilename(newId), exam);
                }
            } catch (IOException | SQLException | ClassNotFoundException ex) {
                try {
                    requestDAO.cancelByFamily(newId, familyUserId);
                } catch (SQLException | ClassNotFoundException cleanupError) {
                    ex.addSuppressed(cleanupError);
                }
                throw ex;
            }
        }
        return newId;
    }

    public void editFamilyRequest(int requestId, int familyUserId, String requestType, Integer patientId,
                                  String patientName, String patientDobStr, String patientGender,
                                  String idCardNo, String address,
                                  String desiredAdmitDateStr, String stayType, String expectedDepartureDateStr,
                                  String roomPreference, String title, String content, Part pdfPart)
            throws SQLException, ClassNotFoundException, IOException {
        FamilyRequest existing = requestDAO.findById(requestId);
        if (existing == null || existing.getFamilyUserId() != familyUserId) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu thuộc tài khoản của bạn.");
        }
        if (!"SUBMITTED".equals(existing.getStatus())) {
            throw new IllegalStateException("Chỉ có thể chỉnh sửa yêu cầu khi trung tâm chưa tiếp nhận xử lý.");
        }
        String effectiveType = VALID_REQUEST_TYPES.contains(requestType) ? requestType : existing.getRequestType();
        if ("ADMISSION".equals(existing.getRequestType())) {
            effectiveType = "ADMISSION";
        }
        String cleanTitle = requireText(title, "Vui lòng nhập tiêu đề yêu cầu.");
        String cleanContent = requireText(content, "Vui lòng nhập nội dung chi tiết.");

        FamilyRequest updated = new FamilyRequest();
        updated.setId(requestId);
        updated.setFamilyUserId(familyUserId);
        updated.setRequestType(effectiveType);
        updated.setTitle(cleanTitle);
        updated.setContent(cleanContent);

        Map<String, String> exam = null; // dữ liệu Mẫu 03 đọc từ file Word (null nếu không chọn file mới)
        if ("ADMISSION".equals(effectiveType)) {
            updated.setPatientName(requireText(patientName, "Vui lòng nhập họ tên người cần tiếp nhận."));
            updated.setPatientDob(parseBirthDate(patientDobStr, "Vui lòng chọn ngày sinh hợp lệ (từ 01/01/1900 đến hôm nay)."));
            if (!VALID_GENDERS.contains(patientGender)) {
                throw new IllegalArgumentException("Vui lòng chọn giới tính hợp lệ.");
            }
            updated.setPatientGender(patientGender);
            String cleanIdCard = validateIdCard(idCardNo);
            String cleanAddress = validateAddress(address);
            Date admitDate = parseRequiredFutureOrCurrentDate(desiredAdmitDateStr,
                    "Vui lòng chọn ngày dự kiến vào viện hợp lệ (từ hôm nay đến năm 2099).");
            updated.setDesiredAdmitDate(admitDate);
            updated.setContent(buildStayContent(stayType, admitDate, expectedDepartureDateStr,
                    roomPreference, cleanIdCard, cleanAddress, cleanContent));
            updated.setPatientId(null);
            exam = MedicalFileStorage.validateDocxPart(pdfPart);
        } else {
            updated.setPatientId(validateCareRequestPatient(familyUserId, effectiveType, patientId));
        }
        if ("ADMISSION".equals(effectiveType)) {
            bedReservationDAO.updateWithReservation(updated, requestDAO);
        } else if (!requestDAO.updateByFamily(updated)) {
            throw new IllegalStateException("Không thể cập nhật yêu cầu ở trạng thái hiện tại.");
        }
        if ("ADMISSION".equals(effectiveType) && pdfPart != null && pdfPart.getSize() > 0) {
            MedicalFileStorage.saveDocx(requestId, pdfPart);
            if (exam != null) {
                examDAO.save(requestId, MedicalFileStorage.getOriginalFilename(requestId), exam);
            }
        }
    }

    private static String validateIdCard(String raw) {
        String clean = requireText(raw, "Vui lòng nhập số CCCD (đúng 12 chữ số).").replaceAll("\\s+", "");
        if (!clean.matches("^\\d{12}$")) {
            throw new IllegalArgumentException("Số CCCD phải gồm đúng 12 chữ số.");
        }
        return clean;
    }

    private static String validateAddress(String raw) {
        String clean = requireText(raw, "Vui lòng nhập địa chỉ của người bệnh.")
                .replace("|", ",")
                .replace("\r", " ")
                .replace("\n", " ")
                .trim();
        if (clean.length() > 255) {
            throw new IllegalArgumentException("Địa chỉ không được vượt quá 255 ký tự.");
        }
        return clean;
    }

    private String buildStayContent(String stayType, Date admitDate, String departureDateStr,
            String roomPreference, String idCardNo, String address, String cleanContent) {
        boolean shortTerm = "SHORT_TERM".equals(stayType);
        StringBuilder header = new StringBuilder("Hình thức lưu trú: ")
                .append(shortTerm ? "Ngắn ngày" : "Lâu dài");

        boolean hasDep = departureDateStr != null && !departureDateStr.trim().isEmpty();
        if (shortTerm && !hasDep) {
            throw new IllegalArgumentException("Khi chọn gửi ngắn ngày, vui lòng nhập ngày dự kiến đón về / rời viện.");
        }
        if (hasDep) {
            Date depDate = parseRequiredFutureOrCurrentDate(departureDateStr,
                    "Ngày dự kiến đón về / rời viện không hợp lệ (năm tối đa 2099).");
            if (admitDate != null && depDate.toLocalDate().isBefore(admitDate.toLocalDate())) {
                throw new IllegalArgumentException("Ngày dự kiến đón về / rời viện phải bằng hoặc sau ngày dự kiến vào viện.");
            }
            header.append(" | Dự kiến rời viện: ").append(depDate.toLocalDate().toString());
        }
        if (roomPreference != null && !roomPreference.trim().isEmpty()) {
            String prefLabel = ROOM_PREFERENCES.get(roomPreference.trim());
            if (prefLabel == null) {
                throw new IllegalArgumentException("Nhu cầu phòng lựa chọn không hợp lệ.");
            }
            header.append(" | Nhu cầu phòng: ").append(prefLabel);
        }
        if (idCardNo != null && !idCardNo.isEmpty()) {
            header.append(" | CCCD: ").append(idCardNo);
        }
        if (address != null && !address.isEmpty()) {
            header.append(" | Địa chỉ: ").append(address);
        }
        return header.append("\n").append(cleanContent).toString();
    }

    public void cancelFamilyRequest(int requestId, int familyUserId)
            throws SQLException, ClassNotFoundException {
        FamilyRequest existing = requestDAO.findById(requestId);
        if (existing == null || existing.getFamilyUserId() != familyUserId) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu thuộc tài khoản của bạn.");
        }
        if (!requestDAO.cancelByFamily(requestId, familyUserId)) {
            throw new IllegalStateException("Không thể hủy yêu cầu đã hoàn tất hoặc đã chốt kết quả.");
        }
        if (existing.getReceivedBy() != null) {
            Integer mgrUserId = capacityDAO.findUserIdByStaffId(existing.getReceivedBy());
            if (mgrUserId != null) {
                notificationDAO.createNotification(mgrUserId, "REQUEST_UPDATE",
                        "Gia đình đã hủy yêu cầu #" + requestId,
                        existing.getTitle(), "family_request", requestId);
            }
        }
        if (existing.getDoctorId() != null) {
            Integer docUserId = capacityDAO.findUserIdByStaffId(existing.getDoctorId());
            if (docUserId != null) {
                notificationDAO.createNotification(docUserId, "REQUEST_UPDATE",
                        "Gia đình đã hủy lịch / yêu cầu #" + requestId,
                        existing.getTitle(), "family_request", requestId);
            }
        }
    }

    public FamilyRequest getRequestById(int id) throws SQLException, ClassNotFoundException {
        return requestDAO.findById(id);
    }

    public List<FamilyRequest> getFamilyRequests(int familyUserId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        return requestDAO.findByFamilyUserId(familyUserId, typeFilter, statusFilter);
    }

    public List<FamilyRequest> getFamilyRequests(int familyUserId, String typeFilter, String statusFilter,
            String fromDateStr, String toDateStr) throws SQLException, ClassNotFoundException {
        Date fromDate = parseOptionalFilterDate(fromDateStr, "Từ ngày không hợp lệ.");
        Date toDate = parseOptionalFilterDate(toDateStr, "Đến ngày không hợp lệ.");
        if (fromDate != null && toDate != null && fromDate.toLocalDate().isAfter(toDate.toLocalDate())) {
            throw new IllegalArgumentException("Mốc 'Đến ngày' phải bằng hoặc sau 'Từ ngày'.");
        }
        return requestDAO.findByFamilyUserId(familyUserId, typeFilter, statusFilter, fromDate, toDate);
    }

    private static Date parseOptionalFilterDate(String raw, String errMsg) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(raw.trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    // ==================== B3: MANAGER QUEUE ====================

    public List<FamilyRequest> getManagerQueue(String typeFilter, String statusFilter, String keyword)
            throws SQLException, ClassNotFoundException {
        if ("ADMISSION".equals(typeFilter)) {
            typeFilter = null;
        }
        return requestDAO.findQueue(typeFilter, statusFilter, keyword);
    }

    public int[] getCareRequestSummaryCounts() throws SQLException, ClassNotFoundException {
        return requestDAO.countCareRequestSummary();
    }

    public void managerReceiveAndAssign(int requestId, int managerUserId, Integer doctorStaffId,
            Integer assignedStaffId, String nextStatus, String capacityNote, String responseText)
            throws SQLException, ClassNotFoundException {
        FamilyRequest existing = requestDAO.findById(requestId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu #" + requestId);
        }
        if ("ADMISSION".equals(existing.getRequestType())) {
            throw new IllegalStateException("Đơn xin tiếp nhận được xử lý tại màn Tiếp nhận bệnh nhân.");
        }
        if ("ACCEPTED".equals(existing.getStatus())
                || "RESOLVED".equals(existing.getStatus())
                || "REJECTED".equals(existing.getStatus())
                || "CLOSED".equals(existing.getStatus())) {
            throw new IllegalStateException("Yêu cầu đã hoàn tất hoặc đóng, không thể thay đổi trạng thái nữa.");
        }
        String resp = responseText == null ? "" : responseText.trim();
        if ("AUTO".equals(nextStatus) || nextStatus == null || nextStatus.trim().isEmpty()) {
            boolean assignmentChanged = !Objects.equals(doctorStaffId, existing.getDoctorId())
                    || !Objects.equals(assignedStaffId, existing.getAssignedStaffId());
            boolean hasAnyAssignee = doctorStaffId != null || assignedStaffId != null;
            if (assignmentChanged && hasAnyAssignee) {
                nextStatus = "IN_PROGRESS";
            } else if (!resp.isEmpty()) {
                nextStatus = "RESOLVED";
            } else if (hasAnyAssignee) {
                nextStatus = "IN_PROGRESS";
            } else {
                throw new IllegalArgumentException("Vui lòng chỉ định Bác sĩ / Nhân viên thực hiện hoặc nhập phản hồi gửi gia đình.");
            }
        }
        if (!VALID_QUEUE_STATUSES.contains(nextStatus)) {
            throw new IllegalArgumentException("Trạng thái xử lý không hợp lệ.");
        }
        if ("RESOLVED".equals(nextStatus) && resp.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung phản hồi gửi gia đình trước khi chốt Đã phản hồi.");
        }
        if (doctorStaffId != null && doctorStaffId.equals(assignedStaffId)) {
            throw new IllegalArgumentException("Không thể chọn cùng một nhân sự cho cả hai vai trò.");
        }

        Integer managerStaffId = capacityDAO.findStaffIdByUserId(managerUserId);
        requestDAO.receiveAndAssign(requestId, managerStaffId, doctorStaffId, assignedStaffId,
                nextStatus, capacityNote, responseText);

        if (doctorStaffId != null && !doctorStaffId.equals(existing.getDoctorId())) {
            Integer docUserId = capacityDAO.findUserIdByStaffId(doctorStaffId);
            if (docUserId != null) {
                notificationDAO.createNotification(docUserId, "TASK_ASSIGNED",
                        "Yêu cầu cần bác sĩ đánh giá / tư vấn (#" + requestId + ")",
                        existing.getTitle(), "family_request", requestId);
            }
        }
        if (assignedStaffId != null && !assignedStaffId.equals(existing.getAssignedStaffId())) {
            Integer staffUserId = capacityDAO.findUserIdByStaffId(assignedStaffId);
            if (staffUserId != null) {
                notificationDAO.createNotification(staffUserId, "TASK_ASSIGNED",
                        "Yêu cầu gia đình cần xử lý (#" + requestId + ")",
                        existing.getTitle(), "family_request", requestId);
            }
        }
        if (!resp.isEmpty() || "RECEIVED".equals(nextStatus) || "RESOLVED".equals(nextStatus) || "CLOSED".equals(nextStatus)) {
            notificationDAO.createNotification(existing.getFamilyUserId(), "REQUEST_UPDATE",
                    "Cập nhật yêu cầu: " + existing.getTitle(),
                    resp.isEmpty() ? ("Trạng thái mới: " + nextStatus) : resp,
                    "family_request", requestId);
        }
    }

    // ==================== B4: DOCTOR ASSESSMENT & MANAGER ADMISSION DECISION ====================

    public List<FamilyRequest> getAdmissionRequests(String statusFilter)
            throws SQLException, ClassNotFoundException {
        return requestDAO.findAdmissionDecisions(statusFilter);
    }

    public List<FamilyRequest> getDoctorRequests(int doctorUserId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        if ("ADMISSION".equals(typeFilter)) {
            typeFilter = null;
        }
        Integer doctorStaffId = capacityDAO.findStaffIdByUserId(doctorUserId);
        return requestDAO.findCareConsultationsForDoctor(doctorStaffId, typeFilter, statusFilter);
    }

    public void saveDoctorAssessment(int requestId, int doctorUserId,
            String cognitiveLevel, String mmseScoreStr, String mobilityLevel,
            String selfCareLevel, String wanderingRisk, String fallRisk,
            String admissionAdvice, String assessmentNote, String responseNote, String nextStatus)
            throws SQLException, ClassNotFoundException {
        FamilyRequest existing = requestDAO.findById(requestId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu #" + requestId);
        }
        if ("ACCEPTED".equals(existing.getStatus())
                || "RESOLVED".equals(existing.getStatus())
                || "REJECTED".equals(existing.getStatus())
                || "CLOSED".equals(existing.getStatus())) {
            throw new IllegalStateException("Yêu cầu đã hoàn tất hoặc đóng, không thể chỉnh sửa đánh giá.");
        }
        if (!"ADMISSION".equals(existing.getRequestType()) && existing.getAssessedAt() != null) {
            throw new IllegalStateException("Bác sĩ đã gửi tư vấn cho yêu cầu này rồi.");
        }
        String cleanNote = requireText(assessmentNote, "Vui lòng nhập nội dung kết quả khám / đánh giá chuyên môn.");
        String targetStatus = nextStatus;
        String storedAssessmentNote = cleanNote;
        String effectiveResponse = responseNote;

        if ("ADMISSION".equals(existing.getRequestType())) {
            targetStatus = "ASSESSING";
            String cog = VALID_COGNITIVE.contains(cognitiveLevel) ? cognitiveLevel : "MODERATE";
            Integer mmse = parseOptionalMmse(mmseScoreStr);
            String mob = VALID_MOBILITY.contains(mobilityLevel) ? mobilityLevel : "ASSISTED";
            String sc = VALID_SELF_CARE.contains(selfCareLevel) ? selfCareLevel : "PARTIAL";
            String wr = VALID_RISK.contains(wanderingRisk) ? wanderingRisk : "MEDIUM";
            String fr = VALID_RISK.contains(fallRisk) ? fallRisk : "MEDIUM";
            String advice = ("OUTPATIENT".equals(admissionAdvice)) ? "OUTPATIENT" : "INPATIENT";
            String mmseLabel = mmse == null ? "Chưa đo" : (mmse + "/30");
            storedAssessmentNote = "Đánh giá lâm sàng: Nhận thức=" + cog
                    + " | MMSE=" + mmseLabel
                    + " | Đi lại=" + mob
                    + " | Tự chăm sóc=" + sc
                    + " | Đi lạc=" + wr
                    + " | Té ngã=" + fr
                    + " | Đề xuất=" + advice
                    + "\n" + cleanNote;
        } else if (existing.getAssignedStaffId() != null) {
            String staffNote = existing.getStaffReplyNote();
            if (staffNote == null) {
                targetStatus = "IN_PROGRESS";
                effectiveResponse = null;
            } else {
                targetStatus = "RESOLVED";
                if (effectiveResponse == null || effectiveResponse.trim().isEmpty()) {
                    effectiveResponse = combineCareReplies(cleanNote, staffNote);
                }
            }
        } else {
            targetStatus = "RESOLVED";
            if (effectiveResponse == null || effectiveResponse.trim().isEmpty()) {
                effectiveResponse = cleanNote;
            }
        }

        Integer doctorStaffId = capacityDAO.findStaffIdByUserId(doctorUserId);
        requestDAO.saveDoctorAssessment(requestId, doctorStaffId, storedAssessmentNote, effectiveResponse, targetStatus);

        if (existing.getReceivedBy() != null) {
            Integer mgrUserId = capacityDAO.findUserIdByStaffId(existing.getReceivedBy());
            if (mgrUserId != null) {
                String notifTitle;
                if ("ADMISSION".equals(existing.getRequestType())) {
                    notifTitle = "Bác sĩ đã gửi hồ sơ kết quả khám (#" + requestId + ")";
                } else if ("IN_PROGRESS".equals(targetStatus)) {
                    notifTitle = "Bác sĩ đã tư vấn (#" + requestId + "), chờ nhân viên hoàn tất";
                } else {
                    notifTitle = "Bác sĩ đã phản hồi tư vấn (#" + requestId + ")";
                }
                notificationDAO.createNotification(mgrUserId, "REQUEST_UPDATE",
                        notifTitle, cleanNote, "family_request", requestId);
            }
        }
        if ("ADMISSION".equals(existing.getRequestType())) {
            notificationDAO.createNotification(existing.getFamilyUserId(), "REQUEST_UPDATE",
                    "Đã có hồ sơ kết quả khám từ Bác sĩ: " + existing.getTitle(),
                    cleanNote, "family_request", requestId);
        } else if ("RESOLVED".equals(targetStatus)) {
            String msg = (effectiveResponse != null && !effectiveResponse.trim().isEmpty()) ? effectiveResponse.trim() : cleanNote;
            notificationDAO.createNotification(existing.getFamilyUserId(), "REQUEST_UPDATE",
                    "Bác sĩ phản hồi yêu cầu: " + existing.getTitle(),
                    msg, "family_request", requestId);
        }
    }

    public List<FamilyRequest> getStaffAssignedRequests(int staffUserId, String typeFilter, String statusFilter)
            throws SQLException, ClassNotFoundException {
        if ("ADMISSION".equals(typeFilter)) {
            typeFilter = null;
        }
        Integer staffId = capacityDAO.findStaffIdByUserId(staffUserId);
        return requestDAO.findCareRequestsForAssignedStaff(staffId, typeFilter, statusFilter);
    }

    public void saveStaffRequestReply(int requestId, int staffUserId, String staffNote)
            throws SQLException, ClassNotFoundException {
        FamilyRequest existing = requestDAO.findById(requestId);
        if (existing == null || "ADMISSION".equals(existing.getRequestType())) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu #" + requestId);
        }
        Integer staffId = capacityDAO.findStaffIdByUserId(staffUserId);
        if (staffId == null || !staffId.equals(existing.getAssignedStaffId())) {
            throw new IllegalStateException("Yêu cầu này không được phân công cho bạn.");
        }
        if ("ACCEPTED".equals(existing.getStatus())
                || "RESOLVED".equals(existing.getStatus())
                || "REJECTED".equals(existing.getStatus())
                || "CLOSED".equals(existing.getStatus())) {
            throw new IllegalStateException("Yêu cầu đã hoàn tất hoặc đóng, không thể chỉnh sửa nữa.");
        }
        if (existing.getStaffReplyNote() != null) {
            throw new IllegalStateException("Bạn đã gửi phản hồi cho yêu cầu này rồi.");
        }
        String cleanNote = requireText(staffNote, "Vui lòng nhập nội dung phản hồi hoặc kết quả thực hiện.");
        String storedStaffNote = cleanNote.length() > 250 ? (cleanNote.substring(0, 247) + "...") : cleanNote;

        boolean waitingForDoctor = existing.getDoctorId() != null && existing.getAssessedAt() == null;
        String targetStatus = waitingForDoctor ? "IN_PROGRESS" : "RESOLVED";
        String finalResponse = waitingForDoctor
                ? null
                : (existing.getDoctorId() != null
                        ? combineCareReplies(existing.getClinicalNoteBody(), cleanNote)
                        : cleanNote);

        requestDAO.saveStaffReply(requestId, staffId, storedStaffNote, finalResponse, targetStatus);

        if (existing.getReceivedBy() != null) {
            Integer mgrUserId = capacityDAO.findUserIdByStaffId(existing.getReceivedBy());
            if (mgrUserId != null) {
                String title = waitingForDoctor
                        ? ("Nhân viên đã phản hồi yêu cầu (#" + requestId + "), chờ Bác sĩ tư vấn")
                        : ("Nhân viên đã hoàn thành yêu cầu (#" + requestId + ")");
                notificationDAO.createNotification(mgrUserId, "REQUEST_UPDATE",
                        title, cleanNote, "family_request", requestId);
            }
        }
        if (waitingForDoctor && existing.getDoctorId() != null) {
            Integer docUserId = capacityDAO.findUserIdByStaffId(existing.getDoctorId());
            if (docUserId != null) {
                notificationDAO.createNotification(docUserId, "REQUEST_UPDATE",
                        "Nhân viên đã phản hồi (#" + requestId + "), chờ Bác sĩ tư vấn",
                        cleanNote, "family_request", requestId);
            }
        }
        if (!waitingForDoctor && finalResponse != null) {
            notificationDAO.createNotification(existing.getFamilyUserId(), "REQUEST_UPDATE",
                    "Yêu cầu đã hoàn thành: " + existing.getTitle(),
                    finalResponse, "family_request", requestId);
        }
    }

    private static String combineCareReplies(String doctorNote, String staffNote) {
        String doc = doctorNote == null ? "" : doctorNote.trim();
        String staff = staffNote == null ? "" : staffNote.trim();
        if (!doc.isEmpty() && !staff.isEmpty()) {
            return "BS: " + doc + "\nNV: " + staff;
        }
        return !doc.isEmpty() ? doc : staff;
    }

    public void completeOutpatientConsultation(int requestId, int managerUserId, String responseMessage)
            throws SQLException, ClassNotFoundException {
        FamilyRequest req = requestDAO.findById(requestId);
        if (req == null || !"ADMISSION".equals(req.getRequestType())) {
            throw new IllegalArgumentException("Hồ sơ khám không tồn tại.");
        }
        String cleanResp = requireText(responseMessage, "Vui lòng nhập nội dung tư vấn gửi gia đình.");
        Integer managerStaffId = capacityDAO.findStaffIdByUserId(managerUserId);
        boolean ok = requestDAO.completeOutpatientConsultation(requestId, managerStaffId, cleanResp);
        if (!ok) {
            throw new IllegalStateException("Không thể chốt tư vấn ở trạng thái hiện tại.");
        }
        notificationDAO.createNotification(req.getFamilyUserId(), "REQUEST_UPDATE",
                "Hoàn tất tư vấn (Không nhập nội trú): " + req.getTitle(),
                cleanResp, "family_request", requestId);
    }

    public int approveAdmission(int requestId, int managerUserId,
            String cognitiveLevel, String mmseScoreStr, String mobilityLevel, String selfCareLevel,
            String wanderingRisk, String fallRisk, String relationship,
            Integer bedId, Integer doctorStaffId, Integer caregiverStaffId,
            String capacityNote, String responseMessage) throws SQLException, ClassNotFoundException {
        FamilyRequest req = requestDAO.findById(requestId);
        if (req == null || !"ADMISSION".equals(req.getRequestType())) {
            throw new IllegalArgumentException("Yêu cầu tiếp nhận không tồn tại.");
        }
        String effectiveCog = VALID_COGNITIVE.contains(cognitiveLevel) ? cognitiveLevel : req.getCognitiveLevel();
        Integer effectiveMmse = (mmseScoreStr != null && !mmseScoreStr.trim().isEmpty())
                ? parseOptionalMmse(mmseScoreStr) : req.getMmseScore();
        String effectiveMob = VALID_MOBILITY.contains(mobilityLevel) ? mobilityLevel : req.getMobilityLevel();
        String effectiveSc = VALID_SELF_CARE.contains(selfCareLevel) ? selfCareLevel : req.getSelfCareLevel();
        String effectiveWr = VALID_RISK.contains(wanderingRisk) ? wanderingRisk : req.getWanderingRisk();
        String effectiveFr = VALID_RISK.contains(fallRisk) ? fallRisk : req.getFallRisk();

        String cleanResp = requireText(responseMessage, "Vui lòng nhập thông báo xác nhận gửi gia đình.");
        Integer managerStaffId = capacityDAO.findStaffIdByUserId(managerUserId);

        Integer effectiveDoctor = doctorStaffId != null ? doctorStaffId : req.getDoctorId();
        Integer effectiveCaregiver = caregiverStaffId != null ? caregiverStaffId : req.getAssignedStaffId();

        return capacityDAO.acceptAdmissionTransactional(
                req, managerStaffId, effectiveCog, effectiveMmse, effectiveMob, effectiveSc, effectiveWr, effectiveFr,
                relationship, bedId, effectiveDoctor, effectiveCaregiver, capacityNote, cleanResp
        );
    }

    public void rejectAdmissionOrRequest(int requestId, int managerUserId, String capacityNote, String reason)
            throws SQLException, ClassNotFoundException {
        FamilyRequest req = requestDAO.findById(requestId);
        if (req == null) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu #" + requestId);
        }
        String cleanReason = requireText(reason, "Vui lòng nhập lý do từ chối gửi gia đình.");
        Integer managerStaffId = capacityDAO.findStaffIdByUserId(managerUserId);
        boolean ok = requestDAO.rejectRequest(requestId, managerStaffId, capacityNote, cleanReason);
        if (!ok) {
            throw new IllegalStateException("Không thể từ chối yêu cầu ở trạng thái hiện tại.");
        }
        notificationDAO.createNotification(req.getFamilyUserId(), "REQUEST_UPDATE",
                "Yêu cầu không được chấp nhận: " + req.getTitle(),
                cleanReason, "family_request", requestId);
    }

    // ==================== B5: PATIENT LIST & PROFILE ====================

    public List<Patient> searchPatients(String keyword, String admissionStatus)
            throws SQLException, ClassNotFoundException {
        return patientDAO.searchPatients(keyword, admissionStatus);
    }

    public Patient getPatientById(int id) throws SQLException, ClassNotFoundException {
        return patientDAO.findById(id);
    }

    public void updatePatientProfile(int patientId, String fullName, String dobStr, String gender,
            String idCardNo, String address, String admissionStatus) throws SQLException, ClassNotFoundException {
        Patient p = patientDAO.findById(patientId);
        if (p == null) {
            throw new IllegalArgumentException("Không tìm thấy hồ sơ bệnh nhân.");
        }
        p.setFullName(requireText(fullName, "Họ tên bệnh nhân không được để trống."));
        p.setDateOfBirth(parseBirthDate(dobStr, "Ngày sinh không hợp lệ (năm từ 1900 đến hôm nay)."));
        p.setGender(VALID_GENDERS.contains(gender) ? gender : "O");

        String cleanIdCard = idCardNo == null ? null : idCardNo.trim();
        if (cleanIdCard != null && !cleanIdCard.isEmpty() && !cleanIdCard.matches("^\\d{9,12}$")) {
            throw new IllegalArgumentException("Số CCCD/CMND phải gồm từ 9 đến 12 chữ số.");
        }
        p.setIdCardNo((cleanIdCard == null || cleanIdCard.isEmpty()) ? null : cleanIdCard);

        String cleanAddress = address == null ? null : address.trim();
        if (cleanAddress != null && cleanAddress.length() > 255) {
            throw new IllegalArgumentException("Địa chỉ không được vượt quá 255 ký tự.");
        }
        p.setAddress((cleanAddress == null || cleanAddress.isEmpty()) ? null : cleanAddress);
        p.setAdmissionStatus(VALID_ADMISSION_STATUS.contains(admissionStatus) ? admissionStatus : p.getAdmissionStatus());

        patientDAO.updateProfile(p);
    }

    public List<PatientFamily> getPatientFamilies(int patientId) throws SQLException, ClassNotFoundException {
        return patientDAO.findFamilyLinksByPatientId(patientId);
    }

    public List<OptionItem> getActiveFamilyUsers() throws SQLException, ClassNotFoundException {
        return patientDAO.findActiveFamilyUsers();
    }

    public void linkFamily(int patientId, int familyUserId, String relationship,
            boolean isPrimary, String notifyLevel) throws SQLException, ClassNotFoundException {
        Patient p = patientDAO.findById(patientId);
        if (p == null) {
            throw new IllegalArgumentException("Không tìm thấy bệnh nhân.");
        }
        String rel = requireText(relationship, "Vui lòng nhập mối quan hệ (VD: Con trai, Vợ/Chồng...).");
        String nl = VALID_NOTIFY_LEVEL.contains(notifyLevel) ? notifyLevel : "ALL";
        patientDAO.linkFamily(patientId, familyUserId, rel, isPrimary, nl);
        notificationDAO.createNotification(familyUserId, "FAMILY_UPDATE",
                "Liên kết hồ sơ người thân: " + p.getFullName(),
                "Tài khoản của bạn đã được liên kết theo dõi hồ sơ bệnh nhân " + p.getFullName() + " (" + p.getPatientCode() + ").",
                "patient", patientId);
    }

    public void unlinkFamily(int linkId, int patientId) throws SQLException, ClassNotFoundException {
        patientDAO.unlinkFamily(linkId, patientId);
    }

    // ==================== B6: FAMILY PORTAL & SHARED DATA ====================

    public List<Patient> getLinkedPatientsForFamily(int familyUserId)
            throws SQLException, ClassNotFoundException {
        return patientDAO.findByFamilyUserId(familyUserId);
    }

    public List<Patient> getActiveLinkedPatientsForFamily(int familyUserId)
            throws SQLException, ClassNotFoundException {
        List<Patient> all = patientDAO.findByFamilyUserId(familyUserId);
        List<Patient> active = new java.util.ArrayList<>();
        for (Patient p : all) {
            if ("ADMITTED".equals(p.getAdmissionStatus())) {
                active.add(p);
            }
        }
        return active;
    }

    public List<Notification> getNotifications(int userId, int limit)
            throws SQLException, ClassNotFoundException {
        return notificationDAO.findByRecipient(userId, limit);
    }

    public int countUnreadNotifications(int userId) throws SQLException, ClassNotFoundException {
        return notificationDAO.countUnread(userId);
    }

    public void markNotificationRead(int notifId, int userId) throws SQLException, ClassNotFoundException {
        notificationDAO.markAsRead(notifId, userId);
    }

    public void markAllNotificationsRead(int userId) throws SQLException, ClassNotFoundException {
        notificationDAO.markAllAsRead(userId);
    }

    public List<OptionItem> getRecentHealthRecords(int patientId, int limit)
            throws SQLException, ClassNotFoundException {
        return patientDAO.findRecentHealthRecords(patientId, limit);
    }

    public List<OptionItem> getRecentCareTasks(int patientId, int limit)
            throws SQLException, ClassNotFoundException {
        return patientDAO.findRecentCareTasks(patientId, limit);
    }

    public List<OptionItem> getRecentIncidents(int patientId, int limit)
            throws SQLException, ClassNotFoundException {
        return patientDAO.findRecentIncidents(patientId, limit);
    }

    public AdmissionCapacity getAdmissionCapacity() throws SQLException, ClassNotFoundException {
        return capacityDAO.getAdmissionCapacity();
    }

    public List<OptionItem> getAvailableBeds() throws SQLException, ClassNotFoundException {
        return capacityDAO.findAvailableBeds();
    }

    public List<OptionItem> getDoctorOptions() throws SQLException, ClassNotFoundException {
        return capacityDAO.findStaffOptionsByRoles("DOCTOR");
    }

    public List<OptionItem> getCaregiverOptions() throws SQLException, ClassNotFoundException {
        return capacityDAO.findStaffOptionsByRoles("CAREGIVER");
    }

    public List<OptionItem> getAllClinicalStaffOptions() throws SQLException, ClassNotFoundException {
        return capacityDAO.findStaffOptionsByRoles("DOCTOR", "NURSE", "CAREGIVER");
    }

    public List<OptionItem> getCareStaffOptions() throws SQLException, ClassNotFoundException {
        return capacityDAO.findStaffOptionsByRoles("NURSE", "CAREGIVER");
    }

    // ==================== VALIDATION HELPERS ====================

    private Integer validateCareRequestPatient(int familyUserId, String requestType, Integer patientId)
            throws SQLException, ClassNotFoundException {
        boolean requiresPatient = "CARE_REQUEST".equals(requestType) || "BEHAVIOR_CHANGE".equals(requestType);
        if (patientId == null) {
            if (requiresPatient) {
                throw new IllegalArgumentException("Vui lòng chọn người thân đang ở viện cho loại yêu cầu này.");
            }
            return null;
        }
        List<Patient> owned = patientDAO.findByFamilyUserId(familyUserId);
        for (Patient p : owned) {
            if (p.getId() == patientId) {
                if (!"ADMITTED".equals(p.getAdmissionStatus())) {
                    throw new IllegalArgumentException("Chỉ có thể gửi yêu cầu cho người thân đang nội trú tại trung tâm.");
                }
                return patientId;
            }
        }
        throw new IllegalArgumentException("Bạn không có quyền chọn hồ sơ bệnh nhân này.");
    }

    private boolean familyOwnsPatient(int familyUserId, int patientId)
            throws SQLException, ClassNotFoundException {
        List<Patient> owned = patientDAO.findByFamilyUserId(familyUserId);
        for (Patient p : owned) {
            if (p.getId() == patientId) {
                return true;
            }
        }
        return false;
    }

    private static String requireText(String val, String message) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return val.trim();
    }

    private static Date parseBirthDate(String val, String message) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ngày sinh.");
        }
        String trimmed = val.trim();
        if (!trimmed.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new IllegalArgumentException("Ngày sinh không đúng định dạng (năm phải gồm 4 chữ số).");
        }
        LocalDate local;
        try {
            local = LocalDate.parse(trimmed);
        } catch (Exception e) {
            throw new IllegalArgumentException(message);
        }
        if (local.isBefore(LocalDate.of(1900, 1, 1))) {
            throw new IllegalArgumentException("Ngày sinh không được nhỏ hơn năm 1900 (từ 01/01/1900 trở đi).");
        }
        if (local.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày sinh không được lớn hơn ngày hiện tại.");
        }
        return Date.valueOf(local);
    }

    private static Date parseRequiredFutureOrCurrentDate(String val, String message) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        String trimmed = val.trim();
        if (!trimmed.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new IllegalArgumentException("Ngày dự kiến không đúng định dạng (năm phải gồm 4 chữ số).");
        }
        LocalDate local;
        try {
            local = LocalDate.parse(trimmed);
        } catch (Exception e) {
            throw new IllegalArgumentException(message);
        }
        if (local.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày dự kiến không được trước ngày hôm nay.");
        }
        if (local.getYear() > 2099) {
            throw new IllegalArgumentException(message);
        }
        return Date.valueOf(local);
    }

    private static Date parseRequiredDate(String val, String message) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        try {
            return Date.valueOf(val.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(message);
        }
    }

    private static Date parseOptionalDate(String val) {
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(val.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Định dạng ngày không hợp lệ.");
        }
    }

    private static Integer parseOptionalMmse(String val) {
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        try {
            int score = Integer.parseInt(val.trim());
            if (score < 0 || score > 30) {
                throw new IllegalArgumentException("Điểm MMSE phải nằm trong khoảng từ 0 đến 30.");
            }
            return score;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Điểm MMSE phải là số nguyên từ 0 đến 30.");
        }
    }
}
