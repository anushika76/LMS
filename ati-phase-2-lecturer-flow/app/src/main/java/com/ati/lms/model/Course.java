package com.ati.lms.model;

/** One of the 5 fixed courses (HNDIT, HNDM, HNDE, HNDTHM, HNDA). */
public class Course {
    private String id;
    private String code;        // e.g. HNDIT
    private String name;        // full display name

    public Course() {}

    public Course(String id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
