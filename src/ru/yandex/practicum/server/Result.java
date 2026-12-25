package ru.yandex.practicum.server;

public class Result {

    private String nickName;
    private int stepsToWin;
    private boolean hintUsed;

    public Result(String nickname, int attempts, boolean usedHints) {
        this.nickName = nickname;
        this.stepsToWin = attempts;
        this.hintUsed = usedHints;
    }

    public String getNickname() {
        return nickName;
    }

    public int getAttempts() {
        return stepsToWin;
    }

    public boolean isUsedHints() {
        return hintUsed;
    }
}