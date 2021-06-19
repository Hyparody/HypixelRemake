package net.hypixel.bedwars;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.commands.EditCommand;
import net.hypixel.bedwars.commands.ForceStartCommand;
import net.hypixel.bedwars.commands.ListTeamsCommand;
import net.hypixel.bedwars.commands.SendNBTCommand;
import net.hypixel.bedwars.events.*;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.gamemanager.teams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public final class Bedwars extends TeamGame<BedwarsPlayer, BedwarsMapData> {
    @Setter
    private GameState state = GameState.QUEUE;

    @Override
    public void enable() {
        System.out.println("Starting up!");

        registerCommands();
        registerEvents();

        getMapManager().createWorld();
        installLobby();
    }

    @Override
    public int getMaxPlayers() {
        return 16;
    }

    @Override
    public void onDisable() {

    }

    @Override
    public BedwarsPlayer createPlayer(Player player) {
        return new BedwarsPlayer(player);
    }

    @Override
    public Result canLogin(UUID id) {
        if (state != GameState.QUEUE) {
            return new Result(false, "gameInProgress");
        }
        return new Result(true, null);
    }

    @Override
    public Result canJoin(Player player) {
        return new Result(true, null);
    }

    private void registerCommands() {
        getCommand("listteams").setExecutor(new ListTeamsCommand(this));
        getCommand("forcestart").setExecutor(new ForceStartCommand(this));
        getCommand("edit").setExecutor(new EditCommand(this));
        getCommand("geteditnbt").setExecutor(new SendNBTCommand());
    }

    private void registerEvents() {
        new BlockEvents(this);
        new EditPlaceFeatureEvent(this);
        new DeathEvents(this);
        new LeaveLobbyItemEvent(this);
        new NoHungerEvent(this);
        new InteractEvents(this);
    }

    private void installLobby() {
        setTeamManager(new TeamManager<>(BedwarsTeam::new, 4, 4));
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.getInventory().clear();
            player.getInventory().setItem(8, LeaveLobbyItem.create());
        }
    }

    public void startGame() {
        for (BedwarsPlayer player : getPlayerManager().getPlayers()) {
            player.getPlayer().sendTitle("§aThe game has started!", "", 0, 20 * 3, 0);
            player.respawn();
        }
        setState(GameState.GAME);
    }

    public void broadcast(String message) {
        Bukkit.broadcastMessage(message);
    }
}
