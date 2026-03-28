package edu.university.erp.model;

/**
 * Settings entity (from ERP DB)
 * Stores system-wide configuration
 */
public class Settings {
    private int settingId;
    private String settingKey;
    private String settingValue;
    private String description;

    public Settings() {
    }

    public Settings(String settingKey, String settingValue, String description) {
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.description = description;
    }

    // Getters and Setters
    public int getSettingId() {
        return settingId;
    }

    public void setSettingId(int settingId) {
        this.settingId = settingId;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Settings{" +
                "key='" + settingKey + '\'' +
                ", value='" + settingValue + '\'' +
                '}';
    }
}
