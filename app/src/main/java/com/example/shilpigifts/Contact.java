package com.example.shilpigifts;

public class Contact {
    private String id;
    private String name;
    private String number;
    private String imageUrl;
    private String podobi;

    public Contact(String id, String name, String number, String imageUrl, String podobi) {
        this.id = id;
        this.name = name;
        this.number = number;
        this.imageUrl = imageUrl;
        this.podobi = podobi;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getNumber() { return number; }
    public String getImageUrl() { return imageUrl; }
    public String getPodobi() { return podobi; }
}

