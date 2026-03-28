package edu.university.erp.model;

/**
 * Course entity (from ERP DB)
 */
public class Course {
    private int courseId;
    private String code;
    private String title;
    private int credits;
    private String description;
    private int weightQuiz;      // e.g., 20
    private int weightMidterm;   // e.g., 30
    private int weightEndsem;    // e.g., 50

    public Course() {
    }

    public Course(String code, String title, int credits, int weightQuiz, int weightMidterm, int weightEndsem) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.weightQuiz = weightQuiz;
        this.weightMidterm = weightMidterm;
        this.weightEndsem = weightEndsem;
    }

    // Getters and Setters
    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getWeightQuiz() {
        return weightQuiz;
    }

    public void setWeightQuiz(int weightQuiz) {
        this.weightQuiz = weightQuiz;
    }

    public int getWeightMidterm() {
        return weightMidterm;
    }

    public void setWeightMidterm(int weightMidterm) {
        this.weightMidterm = weightMidterm;
    }

    public int getWeightEndsem() {
        return weightEndsem;
    }

    public void setWeightEndsem(int weightEndsem) {
        this.weightEndsem = weightEndsem;
    }

    @Override
    public String toString() {
        return "Course{" +
                "code='" + code + '\'' +
                ", title='" + title + '\'' +
                ", credits=" + credits +
                '}';
    }
}
