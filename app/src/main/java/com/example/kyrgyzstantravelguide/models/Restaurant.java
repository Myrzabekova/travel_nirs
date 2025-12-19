package com.example.kyrgyzstantravelguide.models;

public class Restaurant {
    private String name, description, address, cuisine, rating, priceRange, imageUrl, instagramUrl;
    private double latitude, longitude;

    public Restaurant(String name, String description, String address, String cuisine, String rating, String priceRange,
                      String imageUrl, String instagramUrl, double latitude, double longitude) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.cuisine = cuisine;
        this.rating = rating;
        this.priceRange = priceRange;
        this.imageUrl = imageUrl;
        this.instagramUrl = instagramUrl;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Геттеры
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getCuisine() { return cuisine; }
    public String getRating() { return rating; }
    public String getPriceRange() { return priceRange; }
    public String getImageUrl() { return imageUrl; }
    public String getInstagramUrl() { return instagramUrl; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}