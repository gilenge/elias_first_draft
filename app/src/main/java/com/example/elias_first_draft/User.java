package com.example.elias_first_draft;

public class User {
    private String name;
    private int higestScore = 0;
    private String url;

    public User() {
    }

    public User(String name) {
        this.name = name;
    }

    public User(String url, String name) {
        this.url = url;
        this.name = name;
    }

    // GETTERS
    public String getName() {
        return name;
    }
    public int getHigestScore() {
        return higestScore;
    }
    public String getUrl() {
        return url;
    }

    // SETTERS
    public void setName(String name) {
        this.name = name;
    }
    public void setHigestScore(int higestScore) {
        this.higestScore = higestScore;
    }
    public void setUrl(String url) {
        this.url = url;
    }
}
