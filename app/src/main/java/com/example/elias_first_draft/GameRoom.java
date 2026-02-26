package com.example.elias_first_draft;

import java.util.ArrayList;

public class GameRoom {
  //  private ArrayList<Group> groups;
    private ArrayList<String> playersNames;
    private ArrayList<String> playersUids;


    private int gameStatus;

    private String  hostUid;
    private String  hostName;


    private int playerCounter;

    private int boardLength;
    private int curGroup;

    public GameRoom() {
    }

    public GameRoom(String hostUid, String hostName) {
        this.hostUid = hostUid;
        this.hostName = hostName;
        this.playersNames = new ArrayList<>();
        this.playersUids = new ArrayList<>();
        this.playersNames.add(hostName);
        this.playersUids.add(hostUid);
        this.curGroup = 0;
        this.gameStatus = AppConsts.GAME_ROOM_OPEN;
    }

    public void addName(String newName){
        playersNames.add(newName);
    }

    public void addPlayer(String newUid){
        playersUids.add (newUid);
    }

    public void setPlayersNames(ArrayList<String> playersNames) {
        this.playersNames = playersNames;
    }

    public void setCurGroup(int curGroup) {
        this.curGroup = curGroup;
    }

    public void setBoardLength(int boardLength) {
        this.boardLength = boardLength;
    }

    public void setPlayerCounter(int playerCounter) {
        this.playerCounter = playerCounter;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
    }

    public void setHostUid(String hostUid) {
        this.hostUid = hostUid;
    }

    public void setGameStatus(int gameStatus) {
        this.gameStatus = gameStatus;
    }

    public void setPlayersUids(ArrayList<String> playersUids) {
        this.playersUids = playersUids;
    }

    public ArrayList<String> getPlayersNames() {
        return playersNames;
    }

    public int getCurGroup() {
        return curGroup;
    }

    public int getPlayerCounter() {
        return playerCounter;
    }

    public int getBoardLength() {
        return boardLength;
    }

    public String getHostUid() {
        return hostUid;
    }

    public int getGameStatus() {
        return gameStatus;
    }

    public ArrayList<String> getPlayersUids() {
        return playersUids;
    }

    public String getHostName() {
        return hostName;
    }
}
