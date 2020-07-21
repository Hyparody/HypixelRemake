package net.hypixel.bedwars;

import net.hypixel.bedwars.commands.GetAllGroupArraysCommand;
import net.hypixel.bedwars.commands.OverrideInstallGameCommand;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;

public final class Bedwars extends JavaPlugin {

    // I will create getters later
    public static ArrayList<Player> group1 = new ArrayList<Player>();
    public static ArrayList<Player> group2 = new ArrayList<Player>();
    public static ArrayList<Player> group3 = new ArrayList<Player>();
    public static ArrayList<Player> group4 = new ArrayList<Player>();
    public static String GameState = "queue";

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
        getCommand("installgame").setExecutor(new OverrideInstallGameCommand(this));
    }

    private void installLobby(){
        ItemStack item = LeaveLobbyItem.create();
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.getInventory().clear();
            player.getInventory().setItem(8, item);
        }
    }

}
