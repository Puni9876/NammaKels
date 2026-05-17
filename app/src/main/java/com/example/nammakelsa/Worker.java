package com.example.nammakelsa;

public class Worker {
    private String name;
    private String skill;
    private String rating;
    private String price;
    private String distance;
    private String phoneNumber;
    private boolean isAvailable;

    public Worker(String name, String skill, String rating, String price, String distance, String phoneNumber, boolean isAvailable) {
        this.name = name;
        this.skill = skill;
        this.rating = rating;
        this.price = price;
        this.distance = distance;
        this.phoneNumber = phoneNumber;
        this.isAvailable = isAvailable;
    }

    public String getName() { return name; }
    public String getSkill() { return skill; }
    public String getRating() { return rating; }
    public String getPrice() { return price; }
    public String getDistance() { return distance; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isAvailable() { return isAvailable; }
}
