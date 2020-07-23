package net.hypixel.bedwars;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.commands.EditCommand;
import net.hypixel.bedwars.commands.ForceStartCommand;
import net.hypixel.bedwars.commands.ListTeamsCommand;
import net.hypixel.bedwars.commands.SendNBTCommand;
import net.hypixel.bedwars.events.JoinEvents;
import net.hypixel.bedwars.events.TNTEvents;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.gamemanager.PlayerManager;
import net.hypixel.gamemanager.teams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;

@Getter
public final class Bedwars extends JavaPlugin {
    private PlayerManager<BedwarsPlayer> playerManager;
    private TeamManager teamManager;
    @Setter
    private GameState state = GameState.QUEUE;

    private HashMap<Player, String> playerState = new HashMap<Player, String>();

    @Override
    public void onEnable() {
        playerManager = new PlayerManager<>();
        installLobby();
        registerCommands();
        registerEvents();
    }

    @Override
    public void onDisable() {

    }

    private void registerCommands() {
        getCommand("listteams").setExecutor(new ListTeamsCommand(this));
        getCommand("forcestart").setExecutor(new ForceStartCommand(this));
        getCommand("edit").setExecutor(new EditCommand(this));
        getCommand("geteditnbt").setExecutor(new SendNBTCommand());
    }

    private void registerEvents() {
        new JoinEvents(this);
        new TNTEvents(this);
    }

    private void installLobby() {
        this.teamManager = new TeamManager(4);
        ItemStack item = LeaveLobbyItem.create();
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.getInventory().clear();
            player.getInventory().setItem(8, item);
        }
    }

    public void startGame() {
        for (BedwarsPlayer player : playerManager.getPlayers()) {
            player.getPlayer().sendTitle("§aThe game has started!", "", 0, 20 * 3, 0);
            player.respawn();
        }
        setState(GameState.GAME);
    }

    public void joinPlayer(Player player) {
        playerManager.addPlayer(new BedwarsPlayer(player));
    }
}
