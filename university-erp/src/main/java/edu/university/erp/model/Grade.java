package edu.university.erp.model;

/**
 * Represents a single assessment component grade for an enrollment.
 */
public class Grade {

    private static final double DEFAULT_MAX_SCORE = 100.0;

    private int gradeId;
    private int enrollmentId;
    private String component;
    private double score;
    private double maxScore;

    public Grade() {
        this.maxScore = DEFAULT_MAX_SCORE;
    }

    public Grade(int enrollmentId, String component, double score) {
        this.enrollmentId = enrollmentId;
        setComponent(component);
        this.score = score;
        this.maxScore = DEFAULT_MAX_SCORE;
    }

    public int getGradeId() {
        return gradeId;
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = normalizeComponent(component);
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }

    private String normalizeComponent(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return "Grade{" +
                "enrollmentId=" + enrollmentId +
                ", component='" + component + '\'' +
                ", score=" + score +
                '}';
    }
}


