package com.example.elias_first_draft;

public class Card {
    private String[] words = new String[8];
    private int id;

    public Card() {
    }

    public Card(int id, String[] words) {
        this.id = id;
        this.words = words;
    }
}
