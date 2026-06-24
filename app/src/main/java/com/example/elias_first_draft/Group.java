package com.example.elias_first_draft;

import java.util.ArrayList;

public class Group {

    private ArrayList<String> players;
    private ArrayList<String> playersId;
    private int index ;
    private int color;
    private int curPlayer;
    private String id;

    public Group() {
        playersId = new ArrayList<>();
        players = new ArrayList<>();
    }

    public ArrayList<String> getPlayersId() {
        return playersId;
    }

    public ArrayList<String> getPlayers() {
        return players;
    }

    public String getId() {
        return id;
    }

    public int getIndex() {
        return index;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getCurPlayer() {
        return curPlayer;
    }

    public void setCurPlayer(int curPlayer) {
        this.curPlayer = curPlayer;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
