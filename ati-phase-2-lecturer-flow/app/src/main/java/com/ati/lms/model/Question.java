package com.ati.lms.model;

import java.util.ArrayList;
import java.util.List;

/** A single multiple-choice question. correctIndex is the index into options. */
public class Question {
    private String id;
    private String text;
    private List<String> options = new ArrayList<>();
    private int correctIndex;

    public Question() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public int getCorrectIndex() { return correctIndex; }
    public void setCorrectIndex(int correctIndex) { this.correctIndex = correctIndex; }
}
