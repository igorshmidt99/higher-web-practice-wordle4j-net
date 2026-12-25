package ru.yandex.practicum.server;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class PostResultStatsHandler implements HttpHandler {

    private final Gson gson;
    private final PlayerStorage playerStorage;
    private final WordleServerStatisticLoader serverStatisticLoader;
    private final PrintWriter log;

    public PostResultStatsHandler(Gson gson, PlayerStorage playerStorage,
                                  WordleServerStatisticLoader serverStatisticLoader, PrintWriter log) {
        this.gson = gson;
        this.playerStorage = playerStorage;
        this.serverStatisticLoader = serverStatisticLoader;
        this.log = log;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Map<String, PlayerStatistics> players = playerStorage.getPlayers();

        if (!"POST".equals(exchange.getRequestMethod())) {
            HttpUtil.sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Result result = gson.fromJson(body, Result.class);
            if (!isValid(result)) {
                log.println("Неверный формат тела запроса.");
                HttpUtil.sendError(exchange, 400, "Invalid game result");
                return;
            }
            String nickname = result.getNickname().trim();
            PlayerStatistics player = players.computeIfAbsent(nickname, PlayerStatistics::new);
            player.addWin();
            serverStatisticLoader.saveStatistics();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("message", "Result saved");
            HttpUtil.sendJson(exchange, 200, response);
        } catch (Exception e) {
            log.println("Не удалось обработать запрос. " + e.getMessage());
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private boolean isValid(Result result) {
        return result != null
                && result.getNickname() != null
                && !result.getNickname().trim().isEmpty()
                && result.getNickname().trim().length() <= 30
                && result.getAttempts() > 0;
    }

}
