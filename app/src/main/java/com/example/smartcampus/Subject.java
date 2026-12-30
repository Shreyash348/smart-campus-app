package com.example.smartcampus;

import java.util.List;

public class Subject {
    private String name;
    private List<StudyNote> chapters;

    public Subject(String name, List<StudyNote> chapters) {
        this.name = name;
        this.chapters = chapters;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<StudyNote> getChapters() {
        return chapters;
    }
}
