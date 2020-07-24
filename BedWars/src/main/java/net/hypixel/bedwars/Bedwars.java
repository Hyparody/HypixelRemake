package net.hypixel.bedwars;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.commands.EditCommand;
import net.hypixel.bedwars.commands.ForceStartCommand;
import net.hypixel.bedwars.commands.ListTeamsCommand;
import net.hypixel.bedwars.commands.SendNBTCommand;
import net.hypixel.bedwars.events.DeathEvents;
import net.hypixel.bedwars.events.EditPlaceFeatureEvent;
import net.hypixel.bedwars.events.LeaveLobbyItemEvent;
import net.hypixel.bedwars.events.TNTEvents;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@Getter
public final class Bedwars extends TeamGame<BedwarsPlayer> {
    @Setter
    private GameState state = GameState.QUEUE;

    @Override
    public void enable() {
        System.out.println("Starting up!");
        installLobby();
        registerCommands();
        registerEvents();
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
        new TNTEvents(this);
        new EditPlaceFeatureEvent(this);
        new DeathEvents(this);
        new LeaveLobbyItemEvent(this);
    }

    private void installLobby() {
        setTeamManager(new TeamManager(4, 4));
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
