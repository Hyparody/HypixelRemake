package net.hypixel.gamemanager.game;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Result {
    private boolean allowed;
    private String message;
}
