package com.darkmatter.nexora.models;

public class Tool {
    private final String id;
    private final String title;
    private final String description;
    private final String category;
    private final String keywords;

    public Tool(String id, String title, String description, String category, String keywords) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.keywords = keywords;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getKeywords() { return keywords; }
}
