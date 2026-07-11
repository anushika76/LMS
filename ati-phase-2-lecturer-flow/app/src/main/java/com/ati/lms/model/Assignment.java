package com.ati.lms.model;

/** An assignment posted by a lecturer and visible to matching students. */
public class Assignment {
    private String id;
    private String title;
    private String course;       // HNDIT etc.
    private String year;         // 1st Year / 2nd Year
    private String semester;     // Semester 1 / Semester 2
    private String module;
    private String description;
    private long dueDate;        // epoch millis
    private long uploadedDate;   // epoch millis
    private String lecturerName;
    private String attachmentUrl;    // null if none
    private String attachmentName;

    public Assignment() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }
    public long getUploadedDate() { return uploadedDate; }
    public void setUploadedDate(long uploadedDate) { this.uploadedDate = uploadedDate; }
    public String getLecturerName() { return lecturerName; }
    public void setLecturerName(String lecturerName) { this.lecturerName = lecturerName; }
    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }
    public String getAttachmentName() { return attachmentName; }
    public void setAttachmentName(String attachmentName) { this.attachmentName = attachmentName; }

    /** Convenience helper for the student assignment card status label. */
    public boolean isOverdue() {
        return System.currentTimeMillis() > dueDate;
    }
}
