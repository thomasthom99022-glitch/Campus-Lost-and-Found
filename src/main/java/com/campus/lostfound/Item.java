package com.campus.lostfound;

public class Item {
    private final int id;
    private final String title, category, description, location, type, status, reporter;

    public Item(int id, String title, String category, String description, String location,
                String type, String status, String reporter) {
        this.id = id; this.title = title; this.category = category; this.description = description;
        this.location = location; this.type = type; this.status = status; this.reporter = reporter;
    }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public String getReporter() { return reporter; }
    @Override public String toString() {
        return "#" + id + " | " + type + " | " + title + " | " + category + " | " + location + " | " + status;
    }
}
