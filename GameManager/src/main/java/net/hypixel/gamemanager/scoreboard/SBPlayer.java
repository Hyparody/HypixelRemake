package net.hypixel.gamemanager.scoreboard;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class SBPlayer {
    private List<SBoard> boards = new ArrayList<>();
    private UUID id;
    @Setter
    private Scoreboard currentScoreboardObject;
    private String name;

    public SBPlayer(Player player) {
        this.id = player.getUniqueId();
        this.name = player.getName();
    }

    public SBoard getCurrentBoard() {
        if(boards.isEmpty())
            return null;
        return boards.get(boards.size()-1);
    }

    public void addBoard(SBoard board) {
        if (!containsBoard(board))
            boards.add(board);
    }

    public void removeBoard(SBoard board) {
        boards.remove(board);
    }

    public boolean containsBoard(SBoard board) {
        return boards.contains(board);
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == this)
            return true;
        if(obj instanceof SBPlayer)
            return ((SBPlayer) obj).id.equals(this.id);
        return false;
    }
}
