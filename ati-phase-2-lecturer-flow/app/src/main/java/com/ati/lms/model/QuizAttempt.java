package com.ati.lms.model;

/** A student's completed quiz attempt with the auto-calculated score. */
public class QuizAttempt {
    private String id;
    private String uid;
    private String quizId;
    private String moduleId;
    private int score;
    private int total;
    private long timestamp;

    public QuizAttempt() {}

    public QuizAttempt(String uid, String quizId, String moduleId, int score, int total, long timestamp) {
        this.uid = uid;
        this.quizId = quizId;
        this.moduleId = moduleId;
        this.score = score;
        this.total = total;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }
    public String getModuleId() { return moduleId; }
    public void setModuleId(String moduleId) { this.moduleId = moduleId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
