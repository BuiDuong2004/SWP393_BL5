package model;

import java.sql.Date;
import java.sql.Timestamp;

public class FamilyRequest {

    private int id;
    private String requestType;
    private int familyUserId;
    private Integer patientId;
    private String patientName;
    private Date patientDob;
    private String patientGender;
    private Date desiredAdmitDate;
    private String title;
    private String content;
    private String status;
    private Integer receivedBy;
    private Integer doctorId;
    private Integer assignedStaffId;
    private String capacityNote;
    private String assessmentNote;
    private Timestamp assessedAt;
    private String response;
    private Timestamp respondedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined display fields
    private String familyName;
    private String familyEmail;
    private String familyPhone;
    private String patientCode;
    private String linkedPatientName;
    private String managerName;
    private String doctorName;
    private String assignedStaffName;
    private Integer patientDoctorId;
    private String patientDoctorName;
    private Integer patientNurseId;
    private String patientNurseName;
    private Integer patientCaregiverId;
    private String patientCaregiverName;

    // Parsed stay type, expected departure date, room/bed, CCCD & address (stored cleanly inside content)
    private String stayType = "LONG_TERM"; // LONG_TERM or SHORT_TERM
    private Date expectedDepartureDate;
    private String roomPreference;
    private Integer preferredBedId;
    private String preferredBedLabel;
    private Integer reservedBedId;
    private String reservedBedLabel;
    private String assignedBedLabel;
    private String idCardNo;
    private String address;
    private String contentBody;

    // Parsed clinical evaluation fields (stored inside assessmentNote for ADMISSION)
    private boolean hasClinicalScores;
    private String cognitiveLevel = "MODERATE";
    private Integer mmseScore;
    private String mobilityLevel = "ASSISTED";
    private String selfCareLevel = "PARTIAL";
    private String wanderingRisk = "MEDIUM";
    private String fallRisk = "MEDIUM";
    private String admissionAdvice; // INPATIENT or OUTPATIENT
    private String clinicalNoteBody;

    // File attachment metadata (stored on disk via MedicalFileStorage)
    private boolean hasAttachment;
    private String attachmentName;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public int getFamilyUserId() {
        return familyUserId;
    }

    public void setFamilyUserId(int familyUserId) {
        this.familyUserId = familyUserId;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Date getPatientDob() {
        return patientDob;
    }

    public void setPatientDob(Date patientDob) {
        this.patientDob = patientDob;
    }

    public String getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(String patientGender) {
        this.patientGender = patientGender;
    }

    public Date getDesiredAdmitDate() {
        return desiredAdmitDate;
    }

    public void setDesiredAdmitDate(Date desiredAdmitDate) {
        this.desiredAdmitDate = desiredAdmitDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
        parseStayMetadata(content);
    }

    private void parseStayMetadata(String raw) {
        this.stayType = "LONG_TERM";
        this.expectedDepartureDate = null;
        this.roomPreference = null;
        this.preferredBedId = null;
        this.preferredBedLabel = null;
        this.idCardNo = null;
        this.address = null;
        this.contentBody = raw;
        if (raw == null) {
            return;
        }
        String trimmed = raw.trim();
        String prefix = "Hình thức lưu trú:";
        if (!trimmed.startsWith(prefix)) {
            return;
        }
        int nl = trimmed.indexOf('\n');
        String header = nl >= 0 ? trimmed.substring(prefix.length(), nl).trim() : trimmed.substring(prefix.length()).trim();
        String body = nl >= 0 ? trimmed.substring(nl + 1).trim() : "";

        for (String part : header.split("\\|")) {
            String p = part.trim();
            if (p.startsWith("Ngắn ngày")) {
                this.stayType = "SHORT_TERM";
            } else if (p.startsWith("Lâu dài")) {
                this.stayType = "LONG_TERM";
            } else if (p.startsWith("Dự kiến rời viện:")) {
                String dateStr = p.substring("Dự kiến rời viện:".length()).trim();
                if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    try {
                        this.expectedDepartureDate = Date.valueOf(dateStr);
                    } catch (IllegalArgumentException ignored) {
                        // ignore invalid
                    }
                }
            } else if (p.startsWith("Nhu cầu phòng:")) {
                String val = p.substring("Nhu cầu phòng:".length()).trim();
                if (!val.isEmpty()) {
                    this.roomPreference = val;
                }
            } else if (p.startsWith("Giường mong muốn:")) {
                String val = p.substring("Giường mong muốn:".length()).trim();
                if (val.startsWith("#")) {
                    int dash = val.indexOf(" - ");
                    if (dash > 1) {
                        String idPart = val.substring(1, dash).trim();
                        String lblPart = val.substring(dash + 3).trim().replaceAll("\\s*\\([^)]*\\)", "").trim();
                        if (idPart.matches("\\d+")) {
                            this.preferredBedId = Integer.parseInt(idPart);
                        }
                        if (!lblPart.isEmpty()) {
                            this.preferredBedLabel = lblPart;
                        }
                    }
                }
            } else if (p.startsWith("CCCD:")) {
                String val = p.substring("CCCD:".length()).trim();
                if (!val.isEmpty()) {
                    this.idCardNo = val;
                }
            } else if (p.startsWith("Địa chỉ:")) {
                String val = p.substring("Địa chỉ:".length()).trim();
                if (!val.isEmpty()) {
                    this.address = val;
                }
            }
        }
        this.contentBody = body;
    }

    public String getIdCardNo() {
        return idCardNo;
    }

    public String getAddress() {
        return address;
    }

    public String getStayType() {
        return stayType;
    }

    public Date getExpectedDepartureDate() {
        return expectedDepartureDate;
    }

    public String getRoomPreference() {
        return roomPreference;
    }

    /** Kiểm tra phòng có sức chứa bedRoomCapacity có khớp với nhu cầu phòng gia đình đã chọn hay không. */
    public boolean matchesRoomPreference(int bedRoomCapacity) {
        if (roomPreference == null || bedRoomCapacity <= 0) {
            return false;
        }
        if (roomPreference.contains("đơn")) {
            return bedRoomCapacity == 1;
        }
        if (roomPreference.contains("2 giường")) {
            return bedRoomCapacity == 2;
        }
        if (roomPreference.contains("tiêu chuẩn")) {
            return bedRoomCapacity >= 3;
        }
        return false;
    }

    public Integer getPreferredBedId() {
        return preferredBedId;
    }

    public Integer getReservedBedId() {
        return reservedBedId;
    }

    public void setReservedBedId(Integer reservedBedId) {
        this.reservedBedId = reservedBedId;
    }

    public String getReservedBedLabel() {
        return reservedBedLabel;
    }

    public void setReservedBedLabel(String reservedBedLabel) {
        this.reservedBedLabel = reservedBedLabel;
    }

    public String getAssignedBedLabel() {
        return assignedBedLabel;
    }

    public void setAssignedBedLabel(String assignedBedLabel) {
        this.assignedBedLabel = assignedBedLabel;
    }

    public String getPreferredBedLabel() {
        return preferredBedLabel;
    }

    public String getContentBody() {
        return contentBody;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(Integer receivedBy) {
        this.receivedBy = receivedBy;
    }

    public Integer getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getAssignedStaffId() {
        return assignedStaffId;
    }

    public void setAssignedStaffId(Integer assignedStaffId) {
        this.assignedStaffId = assignedStaffId;
    }

    public String getCapacityNote() {
        return capacityNote;
    }

    /** Ghi chú phản hồi của Điều dưỡng/Caregiver cho các yêu cầu không phải ADMISSION. */
    public String getStaffReplyNote() {
        if ("ADMISSION".equals(requestType) || capacityNote == null || capacityNote.trim().isEmpty()) {
            return null;
        }
        return capacityNote.trim();
    }

    public void setCapacityNote(String capacityNote) {
        this.capacityNote = capacityNote;
    }

    public String getAssessmentNote() {
        return assessmentNote;
    }

    public void setAssessmentNote(String assessmentNote) {
        this.assessmentNote = assessmentNote;
        parseClinicalAssessmentNote(assessmentNote);
    }

    private void parseClinicalAssessmentNote(String raw) {
        this.hasClinicalScores = false;
        this.cognitiveLevel = "MODERATE";
        this.mmseScore = null;
        this.mobilityLevel = "ASSISTED";
        this.selfCareLevel = "PARTIAL";
        this.wanderingRisk = "MEDIUM";
        this.fallRisk = "MEDIUM";
        this.admissionAdvice = null;
        this.clinicalNoteBody = raw;

        if (raw == null) {
            return;
        }
        String trimmed = raw.trim();
        String prefix = "Đánh giá lâm sàng:";
        if (!trimmed.startsWith(prefix)) {
            return;
        }
        int nl = trimmed.indexOf('\n');
        String header = nl >= 0 ? trimmed.substring(prefix.length(), nl).trim() : trimmed.substring(prefix.length()).trim();
        String body = nl >= 0 ? trimmed.substring(nl + 1).trim() : "";

        for (String part : header.split("\\|")) {
            int eq = part.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = part.substring(0, eq).trim();
            String val = part.substring(eq + 1).trim();
            switch (key) {
                case "Nhận thức":
                    if ("MILD".equals(val) || "MODERATE".equals(val) || "SEVERE".equals(val)) {
                        this.cognitiveLevel = val;
                    }
                    break;
                case "MMSE":
                    String num = val.replace("/30", "").trim();
                    if (num.matches("\\d+")) {
                        int score = Integer.parseInt(num);
                        if (score >= 0 && score <= 30) {
                            this.mmseScore = score;
                        }
                    }
                    break;
                case "Đi lại":
                    if ("INDEPENDENT".equals(val) || "ASSISTED".equals(val) || "WHEELCHAIR".equals(val) || "BEDRIDDEN".equals(val)) {
                        this.mobilityLevel = val;
                    }
                    break;
                case "Tự chăm sóc":
                    if ("INDEPENDENT".equals(val) || "PARTIAL".equals(val) || "FULL_ASSISTANCE".equals(val)) {
                        this.selfCareLevel = val;
                    }
                    break;
                case "Đi lạc":
                    if ("LOW".equals(val) || "MEDIUM".equals(val) || "HIGH".equals(val)) {
                        this.wanderingRisk = val;
                    }
                    break;
                case "Té ngã":
                    if ("LOW".equals(val) || "MEDIUM".equals(val) || "HIGH".equals(val)) {
                        this.fallRisk = val;
                    }
                    break;
                case "Đề xuất":
                    if ("INPATIENT".equals(val) || "OUTPATIENT".equals(val)) {
                        this.admissionAdvice = val;
                    }
                    break;
                default:
                    break;
            }
        }
        this.hasClinicalScores = true;
        this.clinicalNoteBody = body;
    }

    public boolean isHasClinicalScores() {
        return hasClinicalScores;
    }

    public String getCognitiveLevel() {
        return cognitiveLevel;
    }

    public Integer getMmseScore() {
        return mmseScore;
    }

    public String getMobilityLevel() {
        return mobilityLevel;
    }

    public String getSelfCareLevel() {
        return selfCareLevel;
    }

    public String getWanderingRisk() {
        return wanderingRisk;
    }

    public String getFallRisk() {
        return fallRisk;
    }

    public String getClinicalNoteBody() {
        return clinicalNoteBody;
    }

    public String getAdmissionAdvice() {
        return admissionAdvice;
    }

    public boolean isHasAttachment() {
        return hasAttachment;
    }

    public void setHasAttachment(boolean hasAttachment) {
        this.hasAttachment = hasAttachment;
    }

    public String getAttachmentName() {
        return attachmentName;
    }

    public void setAttachmentName(String attachmentName) {
        this.attachmentName = attachmentName;
    }

    public boolean isCancelledByFamily() {
        return "CLOSED".equals(status) && response != null && response.contains("Gia đình đã hủy");
    }

    public Timestamp getAssessedAt() {
        return assessedAt;
    }

    public void setAssessedAt(Timestamp assessedAt) {
        this.assessedAt = assessedAt;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public Timestamp getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(Timestamp respondedAt) {
        this.respondedAt = respondedAt;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFamilyName() {
        return familyName;
    }

    public void setFamilyName(String familyName) {
        this.familyName = familyName;
    }

    public String getFamilyEmail() {
        return familyEmail;
    }

    public void setFamilyEmail(String familyEmail) {
        this.familyEmail = familyEmail;
    }

    public String getFamilyPhone() {
        return familyPhone;
    }

    public void setFamilyPhone(String familyPhone) {
        this.familyPhone = familyPhone;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }

    public String getLinkedPatientName() {
        return linkedPatientName;
    }

    public void setLinkedPatientName(String linkedPatientName) {
        this.linkedPatientName = linkedPatientName;
    }

    public Integer getPatientDoctorId() {
        return patientDoctorId;
    }

    public void setPatientDoctorId(Integer patientDoctorId) {
        this.patientDoctorId = patientDoctorId;
    }

    public String getPatientDoctorName() {
        return patientDoctorName;
    }

    public void setPatientDoctorName(String patientDoctorName) {
        this.patientDoctorName = patientDoctorName;
    }

    public Integer getPatientNurseId() {
        return patientNurseId;
    }

    public void setPatientNurseId(Integer patientNurseId) {
        this.patientNurseId = patientNurseId;
    }

    public String getPatientNurseName() {
        return patientNurseName;
    }

    public void setPatientNurseName(String patientNurseName) {
        this.patientNurseName = patientNurseName;
    }

    public Integer getPatientCaregiverId() {
        return patientCaregiverId;
    }

    public void setPatientCaregiverId(Integer patientCaregiverId) {
        this.patientCaregiverId = patientCaregiverId;
    }

    public String getPatientCaregiverName() {
        return patientCaregiverName;
    }

    public void setPatientCaregiverName(String patientCaregiverName) {
        this.patientCaregiverName = patientCaregiverName;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getAssignedStaffName() {
        return assignedStaffName;
    }

    public void setAssignedStaffName(String assignedStaffName) {
        this.assignedStaffName = assignedStaffName;
    }
}
