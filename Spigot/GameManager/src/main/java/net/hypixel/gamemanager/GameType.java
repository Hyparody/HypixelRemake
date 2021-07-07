package net.hypixel.gamemanager;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GameType {
    private int id;
    private String dbName;
    private String cleanName;
}
