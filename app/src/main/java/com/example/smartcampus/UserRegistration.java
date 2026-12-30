package com.example.smartcampus;

public class UserRegistration {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private long timestamp;

    public UserRegistration() {}

    public UserRegistration(String userId, String name, String email, String phone, long timestamp) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.timestamp = timestamp;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
