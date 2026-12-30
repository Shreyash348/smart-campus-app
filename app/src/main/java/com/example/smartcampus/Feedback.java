package com.example.smartcampus;

public class Feedback {
    private String title;
    private String description;
    private String category;
    private String subject;
    private String userEmail;
    private long timestamp;

    public Feedback() {
        // Required for Firebase
    }

    public Feedback(String title, String description, String category, String subject, String userEmail, long timestamp) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.subject = subject;
        this.userEmail = userEmail;
        this.timestamp = timestamp;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
