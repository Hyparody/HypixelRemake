package net.hypixel.bedwars;

import com.connorlinfoot.titleapi.TitleAPI;
import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.commands.GetAllGroupArraysCommand;
import net.hypixel.bedwars.commands.ForceStartCommand;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.gamemanager.teams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class Bedwars extends JavaPlugin {
    private TeamManager teamManager;
    @Setter
    private GameState state = GameState.QUEUE;

    @Override
    public void onEnable() {
        installLobby();
        registerCommands();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private void registerCommands(){
        getCommand("getgrouparrays").setExecutor(new GetAllGroupArraysCommand());
        getCommand("forcestart").setExecutor(new ForceStartCommand(this));
    }

    private void installLobby(){
        this.teamManager = new TeamManager(4);
        ItemStack item = LeaveLobbyItem.create();
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.getInventory().clear();
            player.getInventory().setItem(8, item);
        }
    }

    public void startGame() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            TitleAPI.sendTitle(player, 0, 20 * 3, 0, "§aThe game has started!", "");
        }
        setState(GameState.GAME);
    }
}
