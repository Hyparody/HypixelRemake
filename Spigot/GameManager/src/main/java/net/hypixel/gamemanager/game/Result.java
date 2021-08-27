package net.hypixel.gamemanager.game;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Result {
    public static final Result ALLOW = new Result(true, null);

    private boolean allowed;
    private String message;
}
