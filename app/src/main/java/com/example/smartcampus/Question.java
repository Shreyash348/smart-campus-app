package com.example.smartcampus;

import java.io.Serializable;

public class Question implements Serializable {
    private String question;
    private String[] options;
    private int answerIndex;
    private int selectedOptionIndex = -1;

    public Question(String question, String[] options, int answerIndex) {
        this.question = question;
        this.options = options;
        this.answerIndex = answerIndex;
    }

    public String getQuestion() { return question; }
    public String[] getOptions() { return options; }
    public int getAnswerIndex() { return answerIndex; }
    public int getSelectedOptionIndex() { return selectedOptionIndex; }
    public void setSelectedOptionIndex(int selectedOptionIndex) { this.selectedOptionIndex = selectedOptionIndex; }
}