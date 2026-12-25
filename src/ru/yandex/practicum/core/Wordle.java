package ru.yandex.practicum.core;

import com.google.gson.Gson;
import ru.yandex.practicum.server.PlayerStatistics;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {

    private static final String SERVER_URL = "http://localhost:8080";

    static void main() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("wordle.log"))) {
            Set<String> alreadySuggested = new HashSet<>();
            WordleGame wordleGame = getWordleGame(writer, alreadySuggested);
            GameResult result = wordleGame.processGame();
            if (result.isWon()) {
                sendRequest(result);
            }
        } catch (IOException e) {
            System.out.println("Ошибка при создании компонента записи в лог");
        }

    }

    private static WordleGame getWordleGame(PrintWriter writer, Set<String> alreadySuggested) {
        Set<String> userInput = new HashSet<>();
        WordleDictionaryLoader wordleDictionaryLoader = new WordleDictionaryLoader(writer);
        WordleDictionary dictionary = wordleDictionaryLoader.loadDictionary("words_ru.txt");
        WordleHinter hinter = new WordleHinter(dictionary, alreadySuggested, userInput, writer);
        WordleValidator wordleValidator = new WordleValidator(dictionary, writer);
        return new WordleGame(dictionary, userInput, alreadySuggested, hinter, wordleValidator, writer);
    }

    private static void sendRequest(GameResult result) {
        Gson gson = new Gson();
        ResultDto resultDto = new ResultDto(result.getNickName(), result.getStepsToWin(), result.isHintUsed());
        try (HttpClient client = HttpClient.newHttpClient()) {
            String postPath = "/postUserStats";
            HttpRequest postRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL + postPath))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(resultDto), StandardCharsets.UTF_8))
                    .build();

            HttpRequest getRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL + "/getResult?nickname="
                            + URLEncoder.encode(result.getNickName(), StandardCharsets.UTF_8)))
                    .GET()
                    .build();

            try {
                client.send(postRequest, HttpResponse.BodyHandlers.ofString());
                HttpResponse<String> topResponse = client.send(getRequest, HttpResponse.BodyHandlers.ofString());
                TopPlayers top = gson.fromJson(topResponse.body(), TopPlayers.class);

                System.out.println("Топ-10 игроков: ");
                for (PlayerStatistics stat : top.getTopPlayers()) {
                    System.out.println(stat.getNickname() + ", побед: " + stat.getWins());
                }
            } catch (IOException | InterruptedException e) {
                System.out.println("Не удалось отправить запрос в сервис статистики.");
            }
        }
    }

}
