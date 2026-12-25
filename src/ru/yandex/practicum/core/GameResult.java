package ru.yandex.practicum.core;

public class GameResult {

    private boolean isWon;
    private String nickName;
    private boolean isHintUsed;
    private Integer stepsToWin;

    public void setWon(boolean won) {
        isWon = won;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public void setHintUsed(boolean hintUsed) {
        isHintUsed = hintUsed;
    }

    public void setStepsToWin(Integer stepsToWin) {
        this.stepsToWin = stepsToWin;
    }

    public boolean isWon() {
        return isWon;
    }

    public String getNickName() {
        return nickName;
    }

    public boolean isHintUsed() {
        return isHintUsed;
    }

    public Integer getStepsToWin() {
        return stepsToWin;
    }
}
