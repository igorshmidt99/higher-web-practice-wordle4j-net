package ru.yandex.practicum.server;

import java.util.Map;

public class PlayerStorage {

    private final Map<String, PlayerStatistics> players;

    public PlayerStorage(Map<String, PlayerStatistics> players) {
        this.players = players;
    }

    public Map<String, PlayerStatistics> getPlayers() {
        return players;
    }
}
