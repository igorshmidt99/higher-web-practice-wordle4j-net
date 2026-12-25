package ru.yandex.practicum.server;

public class PlayerStatistics {

    private String nickname;
    private int wins;

    public PlayerStatistics(String nickname) {
        this.nickname = nickname;
        this.wins = 0;
    }

    public String getNickname() {
        return nickname;
    }

    public int getWins() {
        return wins;
    }

    public void addWin() {
        wins++;
    }
}