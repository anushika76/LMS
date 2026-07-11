package com.ati.lms.model;

/** A course module within a Course -> Year -> Semester. */
public class Module {
    private String id;
    private String courseCode;   // HNDIT etc.
    private String year;         // 1st Year / 2nd Year
    private String semester;     // Semester 1 / Semester 2
    private String title;

    public Module() {}

    public Module(String id, String courseCode, String year, String semester, String title) {
        this.id = id;
        this.courseCode = courseCode;
        this.year = year;
        this.semester = semester;
        this.title = title;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
