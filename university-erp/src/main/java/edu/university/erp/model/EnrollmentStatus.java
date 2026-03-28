package edu.university.erp.model;

/**
 * Enum representing enrollment status
 */
public enum EnrollmentStatus {
    ENROLLED("Enrolled"),
    DROPPED("Dropped"),
    COMPLETED("Completed");

    private final String displayName;

    EnrollmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static EnrollmentStatus fromString(String text) {
        for (EnrollmentStatus status : EnrollmentStatus.values()) {
            if (status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        return ENROLLED; // Default
    }
}
