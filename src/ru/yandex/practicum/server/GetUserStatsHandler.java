package ru.yandex.practicum.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class GetUserStatsHandler implements HttpHandler {

    private final PlayerStorage playerStorage;
    private final PrintWriter log;

    public GetUserStatsHandler(PlayerStorage playerStorage, PrintWriter log) {
        this.playerStorage = playerStorage;
        this.log = log;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Map<String, PlayerStatistics> players = playerStorage.getPlayers();

        if (!"GET".equals(exchange.getRequestMethod())) {
            HttpUtil.sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            String nickname = getNickname(exchange);
            List<PlayerStatistics> sortedPlayers =
                    new ArrayList<>(players.values());
            sortedPlayers.sort(Comparator
                            .comparingInt(PlayerStatistics::getWins)
                            .reversed()
                            .thenComparing(PlayerStatistics::getNickname, String.CASE_INSENSITIVE_ORDER)
            );
            List<PlayerStatistics> top10 = sortedPlayers
                    .subList(0, Math.min(10, sortedPlayers.size()));
            Map<String, Object> response = new LinkedHashMap<>();

            response.put("topPlayers", top10);
//            if (nickname != null && !nickname.isEmpty()) {
//                PlayerStatistics currentPlayer = players.get(nickname);
//                if (currentPlayer != null) {
//                    int position = sortedPlayers.indexOf(currentPlayer) + 1;
//                    Map<String, Object> personalStats =
//                            new LinkedHashMap<>();
//                    personalStats.put("nickname", currentPlayer.getNickname());
//                    personalStats.put("wins", currentPlayer.getWins());
//                    personalStats.put("position", position);
//                    response.put("currentPlayer", personalStats);
//                } else {
//                    response.put("currentPlayer", null);
//                }
//            }

            HttpUtil.sendJson(exchange, 200, response);
        } catch (Exception e) {
            log.println("Ошибка обработки статистики.");
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private String getNickname(HttpExchange exchange) {
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null) {
            return null;
        }
        for (String parameter : query.split("&")) {
            String[] parts = parameter.split("=", 2);
            if (parts.length == 2 && "nickname".equals(parts[0])) {
                return URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            }
        }

        return null;
    }
}
