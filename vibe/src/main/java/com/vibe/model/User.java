package com.vibe.model;

public class User {
    private int id;
    private String googleId;
    private String name;
    private String email;
    private String pictureUrl;
    private String personalityType;
    private String createdAt;

    public User() {}
    public User(String googleId, String name, String email, String pictureUrl) {
        this.googleId = googleId;
        this.name = name;
        this.email = email;
        this.pictureUrl = pictureUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPictureUrl() { return pictureUrl; }
    public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }
    public String getPersonalityType() { return personalityType; }
    public void setPersonalityType(String personalityType) { this.personalityType = personalityType; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
