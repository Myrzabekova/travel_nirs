package com.example.kyrgyzstantravelguide.models;

public class Hotel {
    private String name, description, location, rating, priceRange, imageUrl, instagramUrl;

    public Hotel(String name, String description, String location, String rating, String priceRange, String imageUrl, String instagramUrl) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.rating = rating;
        this.priceRange = priceRange;
        this.imageUrl = imageUrl;
        this.instagramUrl = instagramUrl;
    }

    // Геттеры
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getRating() { return rating; }
    public String getPriceRange() { return priceRange; }
    public String getImageUrl() { return imageUrl; }
    public String getInstagramUrl() { return instagramUrl; }
}