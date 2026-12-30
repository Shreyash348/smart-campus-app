package com.example.smartcampus;

import java.util.List;

public class Subject1 {
    private String name;
    private List<StudyNote1> chapters;

    public Subject1(String name, List<StudyNote1> chapters) {
        this.name = name;
        this.chapters = chapters;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<StudyNote1> getChapters() {
        return chapters;
    }
}