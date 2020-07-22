package net.hypixel.bedwars;

import net.hypixel.bedwars.items.PlayerArmor;
import net.hypixel.gamemanager.teams.TeamPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BedwarsPlayer extends TeamPlayer {
    public BedwarsPlayer(Player player) {
        super(player);
    }

    public void respawn() {
        // TODO: Get team spawn location
        getPlayer().getInventory().setItem(0, new ItemStack(Material.WOOD_SWORD));
        getPlayer().getInventory().setArmorContents(PlayerArmor.createArmor(getTeam().getTeamColor()));
    }

    public void enableEditMode() {
        getPlayer().getInventory().clear();
        getPlayer().getInventory().setItem(0, null); // TODO: make edit items
    }
}
