package com.example.smartcampus;

public class StudyNote1 {
    private String id;
    private String title;
    private String subject;
    private String fileUrl;
    private String fileType;
    private boolean isFavorite;
    private long lastOpenedTime;
    private long timestamp;

    public StudyNote1() {} // For Firebase

    public StudyNote1(String title, String subject, String fileUrl, String fileType) {
        this.title = title;
        this.subject = subject;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.isFavorite = false;
        this.lastOpenedTime = 0;
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public long getLastOpenedTime() { return lastOpenedTime; }
    public void setLastOpenedTime(long lastOpenedTime) { this.lastOpenedTime = lastOpenedTime; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
