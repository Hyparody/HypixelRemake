package net.hypixel.bedwars;

import net.hypixel.bedwars.edit.EditItems;
import net.hypixel.bedwars.items.PlayerArmor;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.game.GameState;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamPlayer;
import net.hypixel.util.items.NBTUtils;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BedwarsPlayer extends TeamPlayer {
    private PlayerState state;
    private int respawnTimer = -1;
    private int respawnTask = -1;
    private Bedwars game;

    public BedwarsPlayer(Player player, Bedwars game) {
        super(player);
        this.game = game;
        this.state = PlayerState.WAITING;
    }

    public void respawn() {
        if (respawnTask != -1) {
            Bukkit.getScheduler().cancelTask(respawnTask);
            respawnTask = -1;
        }

        Location spawnLocation = getTeam().getSpawnLocation();

        setState(PlayerState.PLAYING);
        getPlayer().setGameMode(GameMode.SURVIVAL);
        getPlayer().setHealth(20);
        getPlayer().getInventory().clear();
        getPlayer().getInventory().setItem(0, new ItemStack(Material.WOOD_SWORD));
        getPlayer().getInventory().setArmorContents(PlayerArmor.createArmor(getTeam().getTeamColor()));
        getPlayer().teleport(spawnLocation);
    }

    public void update() {
        super.update();
        if (getPlayer() == null) {
            Bukkit.broadcastMessage("How did this happen?");
        }
        if (state == PlayerState.PLAYING && getPlayer().getLocation().getY() < 50) {
            game.broadcast("&" + getTeam().getTeamColor().getColorChar() + getPlayer().getName() + "&7 fell into the void.");
            die();
        }
    }

    private void respawnTimer() {
        if (state == PlayerState.RESPAWNING) {
            if (respawnTimer <= 0) {
                respawn();
                getPlayer().sendTitle("§aRESPAWNED!", "", 0, 25, 5);
                getPlayer().sendMessage("§eYou have respawned!");
            } else {
                getPlayer().sendTitle("§cYOU DIED!", "§eYou will respawn in §c" + respawnTimer + "§e seconds!", 0, 25, 0);
                getPlayer().sendMessage("§eYou will respawn in §c" + respawnTimer + "§e seconds!");
            }
            respawnTimer--;
        }
    }

    public void setRespawnTimer(int respawnTimer) {
        this.respawnTimer = respawnTimer;
        if (respawnTask == -1) {
            respawnTask = Scheduler.scheduleSyncRepeatingTask(this::respawnTimer, 0, 1);
        }
    }

    public void die() {
        if (game.getGameState() != GameState.GAME) {
            getPlayer().teleport(game.getMapManager().getLobbySpawnLocation());
            return;
        }
        if (getTeam().getBed().isBroken()) {
            setState(PlayerState.DEAD);
            setLastDamager(null);
            getPlayer().setGameMode(GameMode.SPECTATOR);
            getPlayer().teleport(new Location(getPlayer().getWorld(), 0, 100, 0));
            return;
        }
        if (isOnline()) {
            setState(PlayerState.RESPAWNING);
            setRespawnTimer(5);
            setLastDamager(null);
            getPlayer().setGameMode(GameMode.SPECTATOR);
            getPlayer().teleport(new Location(getPlayer().getWorld(), 0, 100, 0));
        } else {
            setState(PlayerState.DISCONNECTED);
        }
    }

    public void rejoin() {
        if (getTeam().getBed().isBroken()) {
            setState(PlayerState.DEAD);
            // TODO: You are dead message, etc.
        } else {
            setState(PlayerState.RESPAWNING); // TODO: If has bed, respawning, else dead
            setRespawnTimer(5);
            setLastDamager(null);
            getPlayer().setGameMode(GameMode.SPECTATOR);
            getPlayer().teleport(new Location(getPlayer().getWorld(), 0, 100, 0));
        }
    }

    public void setState(PlayerState state) {
        this.state = state;
        // Any code that needs to be executed during a state change goes here
    }

    @Override
    public BedwarsTeam getTeam() {
        return (BedwarsTeam) super.getTeam();
    }

    public enum PlayerState {
        WAITING, PLAYING, RESPAWNING, DISCONNECTED, DEAD
    }
}
