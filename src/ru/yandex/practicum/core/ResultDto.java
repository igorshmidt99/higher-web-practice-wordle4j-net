package ru.yandex.practicum.core;

public class ResultDto {

    private String nickName;
    private Integer stepsToWin;
    private boolean hintUsed;

    public ResultDto(String nickName, Integer stepsToWin, boolean hintUsed) {
        this.nickName = nickName;
        this.stepsToWin = stepsToWin;
        this.hintUsed = hintUsed;
    }
}
