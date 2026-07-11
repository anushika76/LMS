package com.ati.lms.util;

/** App-wide constant values (Firestore collection names, fixed courses, etc.). */
public final class Constants {

    private Constants() {}

    // Roles
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_LECTURER = "LECTURER";

    // Firestore collections
    public static final String COL_USERS = "users";
    public static final String COL_COURSES = "courses";
    public static final String COL_MODULES = "modules";
    public static final String COL_NOTES = "notes";
    public static final String COL_PAST_PAPERS = "pastPapers";
    public static final String COL_QUIZZES = "quizzes";
    public static final String COL_QUESTIONS = "questions";
    public static final String COL_QUIZ_ATTEMPTS = "quizAttempts";
    public static final String COL_NOTICES = "notices";
    public static final String COL_ASSIGNMENTS = "assignments";

    // The 5 fixed courses
    public static final String[] COURSES = { "HNDIT", "HNDM", "HNDE", "HNDTHM", "HNDA" };

    public static final String[] YEARS = { "1st Year", "2nd Year" };
    public static final String[] SEMESTERS = { "Semester 1", "Semester 2" };
}
