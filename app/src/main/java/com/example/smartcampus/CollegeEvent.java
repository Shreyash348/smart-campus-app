package com.example.smartcampus;

import java.util.ArrayList;
import java.util.List;

public class CollegeEvent {
    private String eventId;
    private String title;
    private String description;
    private String date;
    private String time;
    private String location;
    private String teacherEmail;
    private List<String> participants;

    public CollegeEvent() {
        this.participants = new ArrayList<>();
    }

    public CollegeEvent(String eventId, String title, String description, String date, String time, String location, String teacherEmail) {
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.teacherEmail = teacherEmail;
        this.participants = new ArrayList<>();
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getTeacherEmail() { return teacherEmail; }
    public void setTeacherEmail(String teacherEmail) { this.teacherEmail = teacherEmail; }
    public List<String> getParticipants() { return participants; }
    public void setParticipants(List<String> participants) { this.participants = participants; }
}
