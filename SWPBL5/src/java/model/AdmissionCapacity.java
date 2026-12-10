package model;

public class AdmissionCapacity {

    private int totalBeds;
    private int occupiedBeds;
    private int freeBeds;
    private int caregiverSlots;
    private int activePatients;
    private int freeCaregiverSlots;
    private int canAdmitMore;

    public int getTotalBeds() {
        return totalBeds;
    }

    public void setTotalBeds(int totalBeds) {
        this.totalBeds = totalBeds;
    }

    public int getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(int occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }

    public int getFreeBeds() {
        return freeBeds;
    }

    public void setFreeBeds(int freeBeds) {
        this.freeBeds = freeBeds;
    }

    public int getCaregiverSlots() {
        return caregiverSlots;
    }

    public void setCaregiverSlots(int caregiverSlots) {
        this.caregiverSlots = caregiverSlots;
    }

    public int getActivePatients() {
        return activePatients;
    }

    public void setActivePatients(int activePatients) {
        this.activePatients = activePatients;
    }

    public int getFreeCaregiverSlots() {
        return freeCaregiverSlots;
    }

    public void setFreeCaregiverSlots(int freeCaregiverSlots) {
        this.freeCaregiverSlots = freeCaregiverSlots;
    }

    public int getCanAdmitMore() {
        return canAdmitMore;
    }

    public void setCanAdmitMore(int canAdmitMore) {
        this.canAdmitMore = canAdmitMore;
    }
}
