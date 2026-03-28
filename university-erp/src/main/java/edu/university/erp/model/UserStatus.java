package edu.university.erp.model;

/**
 * Enum representing user account status
 */
public enum UserStatus {
    ACTIVE("Active"),
    LOCKED("Locked"),
    INACTIVE("Inactive");

    private final String displayName;

    UserStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static UserStatus fromString(String text) {
        for (UserStatus status : UserStatus.values()) {
            if (status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        return ACTIVE; // Default
    }
}
