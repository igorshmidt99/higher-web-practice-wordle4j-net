package ru.yandex.practicum.server;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * этот класс должен выполнять рутинные процедуры по хранению результатов игроков
 */
public class WordleServerStatisticLoader {

    private final Path file;
    private final Gson gson;
    private final PlayerStorage playerStorage;
    private final PrintWriter log;

    public WordleServerStatisticLoader(Gson gson, PlayerStorage playerStorage, PrintWriter log) throws IOException {
        this.playerStorage = playerStorage;
        this.log = log;
        this.file = Paths.get("statistics.json");
        this.gson = gson;
        loadStatistics();
    }

    public void saveStatistics() {
        Map<String, PlayerStatistics> players = playerStorage.getPlayers();
        List<PlayerStatistics> list = new ArrayList<>(players.values());
        String json = gson.toJson(list);
        Path tempFile = file.resolveSibling("statistics.tmp");
        try {
            Files.writeString(tempFile, json, StandardCharsets.UTF_8);
            try {
                Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            log.println("Не удалось сохранить статистику " + e.getMessage());
        }
    }

    public void loadStatistics() throws IOException {
        Map<String, PlayerStatistics> players = playerStorage.getPlayers();

        if (!Files.exists(file)) {
            saveStatistics();
            return;
        }

        String json = Files.readString(file, StandardCharsets.UTF_8);
        Type type = new TypeToken<List<PlayerStatistics>>() {
        }.getType();
        List<PlayerStatistics> loadedPlayers = gson.fromJson(json, type);

        if (loadedPlayers == null) {
            return;
        }

//        loadedPlayers.stream()
//                .filter(Objects::nonNull)
//                .filter(player -> player.getNickname() != null)
//                .forEach(player -> players.put(player.getNickname(), player));
//
        for (PlayerStatistics player : loadedPlayers) {
            if (player != null && player.getNickname() != null) {
                players.put(player.getNickname(), player);
            }
        }

        log.println("Статистика загружена: " + players.size());
    }

}
