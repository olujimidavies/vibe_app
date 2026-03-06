package com.vibe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents an activity or event (things to DO, not places to GO).
 * Kept separate from Place intentionally.
 */
public class Activity {

    private Long id;
    private String externalId;
    private String name;
    private String description;
    private String address;
    private double latitude;
    private double longitude;
    private String activityType;
    private String photoUrl;
    private LocalDateTime eventDate;
    private BigDecimal price;
    private String url;
    private double distanceKm;

    // Review aggregates
    private Double avgVibeRating;
    private int vibeReviewCount;

    public Activity() {}

    // ── Getters & Setters ──────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime eventDate) { this.eventDate = eventDate; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public Double getAvgVibeRating() { return avgVibeRating; }
    public void setAvgVibeRating(Double avgVibeRating) { this.avgVibeRating = avgVibeRating; }

    public int getVibeReviewCount() { return vibeReviewCount; }
    public void setVibeReviewCount(int vibeReviewCount) { this.vibeReviewCount = vibeReviewCount; }

    public boolean isFree() {
        return price == null || price.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isUpcoming() {
        return eventDate == null || eventDate.isAfter(LocalDateTime.now());
    }
}
