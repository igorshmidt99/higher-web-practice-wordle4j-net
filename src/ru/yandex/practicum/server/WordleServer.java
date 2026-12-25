package ru.yandex.practicum.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpServer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;

/**
 * этот класс должен запускаться отдельно и внутри себя запускать веб-сервер для получения и обработки статистики от игровых клиентов
 */
public class WordleServer {

    private static final int PORT = 8080;
    private static final String LOG_FILE = "server.log";

    static void main() {
        PlayerStorage playerStorage = new PlayerStorage(new LinkedHashMap<>());
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (PrintWriter log = createLog()) {
            WordleServerStatisticLoader statisticLoader = new WordleServerStatisticLoader(gson, playerStorage, log);
            HttpServer httpServer = HttpServer.create(new InetSocketAddress(PORT), 0);
            httpServer.createContext("/postUserStats", new PostResultStatsHandler(gson, playerStorage, statisticLoader, log));
            httpServer.createContext("/getResult", new GetUserStatsHandler(playerStorage, log));
            httpServer.setExecutor(null);
            httpServer.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static PrintWriter createLog() {
        try {
            return new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            System.out.println("Не удалось создать лог-файл сервера.");
            return new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        }
    }
}
