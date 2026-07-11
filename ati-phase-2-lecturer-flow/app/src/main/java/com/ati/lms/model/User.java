package com.ati.lms.model;

/** A registered user (student or lecturer). Mapped to Firestore 'users'. */
public class User {
    private String uid;
    private String name;
    private String email;
    private String role;            // STUDENT or LECTURER

    // Student enrolment (null for lecturers)
    private String enrolledCourse;
    private String enrolledYear;
    private String enrolledSemester;

    // Lecturer profile (null for students)
    private String position;        // Senior Lecturer / Visiting Lecturer / Instructor
    private String photoUrl;

    public User() {}               // required empty constructor for Firestore

    public User(String uid, String name, String email, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEnrolledCourse() { return enrolledCourse; }
    public void setEnrolledCourse(String enrolledCourse) { this.enrolledCourse = enrolledCourse; }
    public String getEnrolledYear() { return enrolledYear; }
    public void setEnrolledYear(String enrolledYear) { this.enrolledYear = enrolledYear; }
    public String getEnrolledSemester() { return enrolledSemester; }
    public void setEnrolledSemester(String enrolledSemester) { this.enrolledSemester = enrolledSemester; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
