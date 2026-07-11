package com.ati.lms.model;

/** A study note (PDF/PPTX) attached to a module. */
public class Note {
    private String id;
    private String moduleId;
    private String title;
    private String fileUrl;     // Firebase Storage download URL
    private String fileType;    // pdf / pptx

    public Note() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getModuleId() { return moduleId; }
    public void setModuleId(String moduleId) { this.moduleId = moduleId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
}
