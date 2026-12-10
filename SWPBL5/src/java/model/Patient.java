package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Patient {

    private int id;
    private String patientCode;
    private String fullName;
    private Date dateOfBirth;
    private String gender;
    private String idCardNo;
    private String address;
    private String admissionStatus;
    private Timestamp admittedAt;
    private Timestamp dischargedAt;
    private String cognitiveLevel;
    private Integer mmseScore;
    private String medicalHistory;
    private String allergies;
    private String mobilityLevel;
    private String selfCareLevel;
    private String dietHabits;
    private String hobbies;
    private String wanderingRisk;
    private String fallRisk;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined display fields
    private String roomName;
    private String bedNumber;
    private String doctorName;
    private String nurseName;
    private String caregiverName;
    private String relationship;
    private boolean primaryFamily;
    private String notifyLevel;
    private String primaryFamilySummary;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getIdCardNo() {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAdmissionStatus() {
        return admissionStatus;
    }

    public void setAdmissionStatus(String admissionStatus) {
        this.admissionStatus = admissionStatus;
    }

    public Timestamp getAdmittedAt() {
        return admittedAt;
    }

    public void setAdmittedAt(Timestamp admittedAt) {
        this.admittedAt = admittedAt;
    }

    public Timestamp getDischargedAt() {
        return dischargedAt;
    }

    public void setDischargedAt(Timestamp dischargedAt) {
        this.dischargedAt = dischargedAt;
    }

    public String getCognitiveLevel() {
        return cognitiveLevel;
    }

    public void setCognitiveLevel(String cognitiveLevel) {
        this.cognitiveLevel = cognitiveLevel;
    }

    public Integer getMmseScore() {
        return mmseScore;
    }

    public void setMmseScore(Integer mmseScore) {
        this.mmseScore = mmseScore;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getMobilityLevel() {
        return mobilityLevel;
    }

    public void setMobilityLevel(String mobilityLevel) {
        this.mobilityLevel = mobilityLevel;
    }

    public String getSelfCareLevel() {
        return selfCareLevel;
    }

    public void setSelfCareLevel(String selfCareLevel) {
        this.selfCareLevel = selfCareLevel;
    }

    public String getDietHabits() {
        return dietHabits;
    }

    public void setDietHabits(String dietHabits) {
        this.dietHabits = dietHabits;
    }

    public String getHobbies() {
        return hobbies;
    }

    public void setHobbies(String hobbies) {
        this.hobbies = hobbies;
    }

    public String getWanderingRisk() {
        return wanderingRisk;
    }

    public void setWanderingRisk(String wanderingRisk) {
        this.wanderingRisk = wanderingRisk;
    }

    public String getFallRisk() {
        return fallRisk;
    }

    public void setFallRisk(String fallRisk) {
        this.fallRisk = fallRisk;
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

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getNurseName() {
        return nurseName;
    }

    public void setNurseName(String nurseName) {
        this.nurseName = nurseName;
    }

    public String getCaregiverName() {
        return caregiverName;
    }

    public void setCaregiverName(String caregiverName) {
        this.caregiverName = caregiverName;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public boolean isPrimaryFamily() {
        return primaryFamily;
    }

    public void setPrimaryFamily(boolean primaryFamily) {
        this.primaryFamily = primaryFamily;
    }

    public String getNotifyLevel() {
        return notifyLevel;
    }

    public void setNotifyLevel(String notifyLevel) {
        this.notifyLevel = notifyLevel;
    }

    public String getPrimaryFamilySummary() {
        return primaryFamilySummary;
    }

    public void setPrimaryFamilySummary(String primaryFamilySummary) {
        this.primaryFamilySummary = primaryFamilySummary;
    }
}
