package net.hypixel.bedwars;

import lombok.Getter;
import net.hypixel.bedwars.commands.*;
import net.hypixel.bedwars.commands.mapdata.MapdataCommand;
import net.hypixel.bedwars.events.*;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.game.GameState;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.gamemanager.queue.QueueState;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.util.TextUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public final class Bedwars extends TeamGame<BedwarsPlayer, BedwarsTeam, BedwarsMapData> {

    private QueueState queueState = new QueueState(20 * 20, this::startGame);
    private List<Object> keepReferencesToThese = new ArrayList<>();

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
        return new BedwarsPlayer(player, this);
    }

    @Override
    public Result canLogin(UUID id) {
        if (getGameState() != GameState.QUEUE) {
            if (getPlayerManager().getPlayer(id) == null)
                return new Result(false, "gameInProgress");
        }
        return new Result(true, null); // TODO: Check player count
    }

    @Override
    public Result canJoin(Player player) {
        return new Result(true, null);
    }

    public void joinGame(BedwarsPlayer player) {
        player.respawn();
    }

    @Override
    public void leaveGame(BedwarsPlayer player) {
        player.die(); // Don't respawn
        if (getGameState() == GameState.QUEUE) {
            getPlayerManager().removePlayer(player); // During queueing, people who leave can't rejoin
        }
    }

    private void registerCommands() {
        new ListTeamsCommand(this).register();
        new ListPlayersCommand(this).register();
        new ForceStartCommand(this).register();
        new MapdataCommand(this).register();
        new SendNBTCommand(this).register();
        new DebugCommand(this).register();
    }

    private void registerEvents() {
        keepReferencesToThese.clear();
        keepReferencesToThese.add(new BlockEvents(this));
        keepReferencesToThese.add(new DeathEvents(this));
        keepReferencesToThese.add(new LeaveLobbyItemEvent(this));
        keepReferencesToThese.add(new NoHungerEvent(this));
        keepReferencesToThese.add(new InteractEvents(this));
    }

    private void installLobby() {
        setTeamManager(new TeamManager<>(this, BedwarsTeam::new, 4, 4));

        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.getInventory().clear();
            player.getInventory().setItem(8, LeaveLobbyItem.create());
        }

        System.out.println("Pasting lobby!");
        getMapManager().placeLobby(true);

        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.teleport(getMapManager().getLobbySpawnLocation());
        }
    }

    public void startGame() {

        //TODO divide into teams in here instead of in force start?

        for (BedwarsTeam team : getTeamManager().getTeams()) {
            team.getBed().place();
            if (team.isEmpty()) {
                team.getBed().forceBreak();
            }
        }

        for (BedwarsPlayer player : getPlayerManager().getPlayers()) {
            player.getPlayer().sendTitle("§aThe game has started!", "", 0, 20 * 3, 0);
            joinGame(player);
        }
        this.setGameState(GameState.GAME);
    }

    public void broadcast(String message) {
        Bukkit.broadcastMessage(TextUtils.color(message));
    }
}
