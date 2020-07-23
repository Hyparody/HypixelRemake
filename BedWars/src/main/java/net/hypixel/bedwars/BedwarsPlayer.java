package net.hypixel.bedwars;

import net.hypixel.bedwars.edit.EditItems;
import net.hypixel.bedwars.items.PlayerArmor;
import net.hypixel.gamemanager.teams.TeamPlayer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BedwarsPlayer extends TeamPlayer {
    public enum PlayerState {
        WAITING, PLAYING, RESPAWNING, DEAD, EDIT
    }

    private PlayerState state;

    public BedwarsPlayer(Player player) {
        super(player);
        this.state = PlayerState.WAITING;
    }

    public void respawn() {
        // TODO: Get team spawn location
        getPlayer().getInventory().setItem(0, new ItemStack(Material.WOOD_SWORD));
        getPlayer().getInventory().setArmorContents(PlayerArmor.createArmor(getTeam().getTeamColor()));
    }

    public void update() {
        super.update();
        if (getPlayer().getLocation().getY() < 10) {
            die();
        }
    }

    public void die() {
        // TODO: Start respawn timer
    }

    public void setState(PlayerState state) {
        this.state = state;
        // Any code that needs to be executed during a state change goes here
    }

    public void enableEditMode() {

        getPlayer().getInventory().clear();
        getPlayer().setGameMode(GameMode.CREATIVE);
        getPlayer().getInventory().setItem(4, EditItems.createPlaceFeatures());
    }
}
