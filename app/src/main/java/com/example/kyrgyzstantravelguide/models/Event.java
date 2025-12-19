package com.example.kyrgyzstantravelguide.models;

public class Event {
    private String name, description, date, time, location, category;

    public Event(String name, String description, String date, String time, String location, String category) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.category = category;
    }

    // Геттеры
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
}