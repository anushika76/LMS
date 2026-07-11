package com.ati.lms.model;

import java.util.ArrayList;
import java.util.List;

/** An MCQ quiz belonging to a module. Questions are stored in a subcollection. */
public class Quiz {
    private String id;
    private String moduleId;
    private String title;
    private List<Question> questions = new ArrayList<>();

    public Quiz() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getModuleId() { return moduleId; }
    public void setModuleId(String moduleId) { this.moduleId = moduleId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
}
