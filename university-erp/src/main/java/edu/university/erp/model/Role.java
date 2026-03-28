package edu.university.erp.model;

/**
 * Enum representing user roles in the system
 */
public enum Role {
    STUDENT("Student"),
    INSTRUCTOR("Instructor"),
    ADMIN("Admin");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        for (Role role : Role.values()) {
            if (role.name().equalsIgnoreCase(text)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No role with text " + text + " found");
    }
}
