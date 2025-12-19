package com.example.kyrgyzstantravelguide.models;

public class Tour {
    private String name, description, location;
    private double latitude, longitude;
    private String difficulty, duration;
    private String imageUrl, transportInfo, whatToTake, howToGetThere;

    public Tour(String name, String description, String location, double latitude, double longitude, String difficulty, String duration,
                String imageUrl, String transportInfo, String whatToTake, String howToGetThere) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.difficulty = difficulty;
        this.duration = duration;
        this.imageUrl = imageUrl;
        this.transportInfo = transportInfo;
        this.whatToTake = whatToTake;
        this.howToGetThere = howToGetThere;
    }

    // Геттеры
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getDifficulty() { return difficulty; }
    public String getDuration() { return duration; }
    public String getImageUrl() { return imageUrl; }
    public String getTransportInfo() { return transportInfo; }
    public String getWhatToTake() { return whatToTake; }
    public String getHowToGetThere() { return howToGetThere; }
}