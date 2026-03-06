package com.vibe.model;

import java.util.List;

public class Place {
    private String placeId;
    private String name;
    private String address;
    private double lat;
    private double lng;
    private double rating;
    private int userRatingsTotal;
    private String type;        // "place" or "activity"
    private String category;    // e.g. "restaurant", "park", "museum"
    private String photoUrl;
    private String openNow;
    private double distance;
    private List<String> matchingPersonalities;
    private int personalityMatchScore;

    public Place() {}

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getUserRatingsTotal() { return userRatingsTotal; }
    public void setUserRatingsTotal(int userRatingsTotal) { this.userRatingsTotal = userRatingsTotal; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getOpenNow() { return openNow; }
    public void setOpenNow(String openNow) { this.openNow = openNow; }
    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }
    public List<String> getMatchingPersonalities() { return matchingPersonalities; }
    public void setMatchingPersonalities(List<String> matchingPersonalities) { this.matchingPersonalities = matchingPersonalities; }
    public int getPersonalityMatchScore() { return personalityMatchScore; }
    public void setPersonalityMatchScore(int personalityMatchScore) { this.personalityMatchScore = personalityMatchScore; }
}
