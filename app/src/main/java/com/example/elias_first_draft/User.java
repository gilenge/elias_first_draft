package com.example.elias_first_draft;

public class User {
    private String name;
    private int higestScore = 0;

    public User() {
    }

    public User(String name) {
        this.name = name;
    }

    // GETTERS
    public String getName() {
        return name;
    }
    public int getHigestScore() {
        return higestScore;
    }

    // SETTERS
    public void setName(String name) {
        this.name = name;
    }
    public void setHigestScore(int higestScore) {
        this.higestScore = higestScore;
    }
}
