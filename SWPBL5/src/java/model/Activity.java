package model;

public class Activity {
    private int id;
    private String title;
    private String activityType;
    private String description;
    private int roomId;
    private String roomName;
    private String startTime;
    private String endTime;
    private int maxParticipants;
    private int createdBy;
    private int caregiverId;
    private String caregiverName;
    private String medicalNote;
    private String status;
    private int participantCount;
    public int getId() { return id; }
    public void setId(int value) { this.id = value; }
    public String getTitle() { return title; }
    public void setTitle(String value) { this.title = value; }
    public String getActivityType() { return activityType; }
    public void setActivityType(String value) { this.activityType = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int value) { this.roomId = value; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String value) { this.roomName = value; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String value) { this.startTime = value; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String value) { this.endTime = value; }
    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int value) { this.maxParticipants = value; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int value) { this.createdBy = value; }
    public int getCaregiverId() { return caregiverId; }
    public void setCaregiverId(int value) { this.caregiverId = value; }
    public String getCaregiverName() { return caregiverName; }
    public void setCaregiverName(String value) { this.caregiverName = value; }
    public String getMedicalNote() { return medicalNote; }
    public void setMedicalNote(String value) { this.medicalNote = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { this.status = value; }
    public int getParticipantCount() { return participantCount; }
    public void setParticipantCount(int value) { this.participantCount = value; }
}
