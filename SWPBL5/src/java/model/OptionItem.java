package model;

/** Lightweight option item for dropdowns and summary rows (beds, staff, records). */
public class OptionItem {

    private int id;
    private String code;
    private String label;
    private String secondary;
    private String tertiary;
    private int capacity;

    public OptionItem() {
    }

    public OptionItem(int id, String code, String label, String secondary, String tertiary) {
        this.id = id;
        this.code = code;
        this.label = label;
        this.secondary = secondary;
        this.tertiary = tertiary;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getSecondary() {
        return secondary;
    }

    public void setSecondary(String secondary) {
        this.secondary = secondary;
    }

    public String getTertiary() {
        return tertiary;
    }

    public void setTertiary(String tertiary) {
        this.tertiary = tertiary;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
