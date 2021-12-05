package net.hypixel.bedwars;

import lombok.Getter;
import net.hypixel.bedwars.event.BedwarsPlayerDeathEvent;
import net.hypixel.bedwars.event.BedwarsPlayerRespawnEvent;
import net.hypixel.bedwars.items.*;
import net.hypixel.bedwars.message.KillMessages;
import net.hypixel.bedwars.shop.ShopElement;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.bedwars.teams.TeamUpgradeType;
import net.hypixel.bedwars.teams.trap.TeamTrap;
import net.hypixel.gamemanager.teams.TeamPlayer;
import net.hypixel.network.base.game.GameState;
import net.hypixel.player.levelling.BedwarsLevel;
import net.hypixel.player.levelling.HypixelLevel;
import net.hypixel.util.collections.pairs.Pair;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.items.ItemUtils;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

@Getter
public class BedwarsPlayer extends TeamPlayer<Bedwars> {
    private Bedwars game;

    //Upgradable items
    public BedwarsPickaxe pickaxe;
    public BedwarsAxe axe;
    public BedwarsArmor armor = BedwarsArmor.LEATHER;
    public boolean boughtShears = false;
    private int pickaxeSlot = -1, axeSlot = -1, shearsSlot = -1;

    private List<ItemStack> respawn = new ArrayList<>();

    private PlayerState state;
    private int respawnTimer = -1;
    private int respawnTask = -1;
    public long lastTrapped = -1;

    public BedwarsStats stats = new BedwarsStats();

    public BedwarsPlayer(Player player, Bedwars game) {
        super(player);
        this.game = game;
        player.getEnderChest().clear();
        this.state = PlayerState.WAITING;
    }

    /**
     * Respawns the player.
     *
     * @see BedwarsPlayerRespawnEvent
     */
    public void respawn() {
        if (respawnTask != -1) {
            Bukkit.getScheduler().cancelTask(respawnTask);
            respawnTask = -1;
        }

        BedwarsPlayerRespawnEvent event = new BedwarsPlayerRespawnEvent(this);
        EventSubscriptions.instance.publish(event);

        Location spawnLocation = getTeam().getSpawnLocation();

        setState(PlayerState.PLAYING);
        getPlayer().setGameMode(GameMode.SURVIVAL);
        getPlayer().setHealth(20);
        getPlayer().getInventory().clear();
        getPlayer().getInventory().setItem(0, BedwarsSword.WOOD.getItem());
        getPlayer().getInventory().setArmorContents(PlayerArmor.createArmor(this));

        if (pickaxe != null)
            InvUtils.replaceItem(getPlayer(), pickaxeSlot, pickaxe.getItem());
        if (axe != null)
            InvUtils.replaceItem(getPlayer(), axeSlot, axe.getItem());
        if (boughtShears)
            InvUtils.replaceItem(getPlayer(), shearsSlot, ShopElement.SHEARS.getData(this).getItem());

        respawn.removeIf((i) -> {
            getPlayer().getInventory().addItem(i);
            return true;
        });

        getPlayer().teleport(spawnLocation);
    }

    private int invTicker = 0;

    public void update() {
        super.update();
        if (state == PlayerState.PLAYING) {
            if (++invTicker > 4) {
                invTicker = 0;
                updateInventory();
            }

            if (System.currentTimeMillis() - lastTrapped > 30000) {
                for (BedwarsTeam team : game.getTeamManager().getTeams()) {
                    if (team == this.getTeam()) continue;
                    if (team.getTraps().isEmpty()) continue;
                    if (getPlayer().getLocation().distanceSquared(team.getBed().getLocation()) >= 144) continue;

                    Pair<TeamTrap, BedwarsPlayer> trap = team.getTraps().remove(0);
                    trap.getLeft().getHandler().handle(this, team);
                    trap.getLeft().getHandler().sendAlert(team);

                    lastTrapped = System.currentTimeMillis();
                }
            }

            // Die at the end so other codes doesn't run before state change
            if (getPlayer().getLocation().getY() < Bedwars.VOID_HEIGHT) {
                game.broadcast("&" + getTeam().getTeamColor().getColorChar() + getPlayer().getName() + "&7 fell into the void." +
                        (getTeam().getBed().isBroken() ? " &b&lFINAL KILL" : ""));
                die();
            }
        }
    }

    public void updateInventory() {
        ItemStack[] contents = getPlayer().getInventory().getStorageContents();

        int sharp = getTeam().getTeamUpgrades().getOrDefault(TeamUpgradeType.SHARPNESS, 0);

        boolean found = false;
        int wsword = -1;
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] == null) continue;
            if (ItemUtils.isSword(contents[i].getType())) {
                boolean changed = false;
                if (contents[i].getType() == Material.WOOD_SWORD) {
                    if (found) {
                        changed = true;
                        contents[i] = null;
                    } else {
                        wsword = i;
                    }
                } else {
                    if (wsword != -1)
                        getPlayer().getInventory().setItem(wsword, null);
                }
                found = true;
                if (contents[i] != null && contents[i].getEnchantmentLevel(Enchantment.DAMAGE_ALL) != sharp) {
                    contents[i] = new ItemBuilder(contents[i]).addEnchantment(Enchantment.DAMAGE_ALL, sharp).build();
                    changed = true;
                }
                if (changed)
                    getPlayer().getInventory().setItem(i, contents[i]);
            }
        }
        if (getPlayer().getItemOnCursor() != null && ItemUtils.isSword(getPlayer().getItemOnCursor().getType()))
            found = true;
        if (!found)
            getPlayer().getInventory().addItem(BedwarsSword.WOOD.getItem());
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

    /**
     * Kill the player
     */
    public void die() {
        if (game.getGameState() != GameState.GAME) {
            getPlayer().teleport(game.getMapManager().getLobbySpawnLocation());
            return;
        }

        BedwarsPlayerDeathEvent event = new BedwarsPlayerDeathEvent(this);
        EventSubscriptions.instance.publish(event);


        if (pickaxe != null) {
            this.pickaxeSlot = getPlayer().getInventory().first(pickaxe.getItem().getType());
            pickaxe = BedwarsPickaxe.values()[Math.max(0, pickaxe.ordinal() - 1)];
        }
        if (axe != null) {
            this.axeSlot = getPlayer().getInventory().first(axe.getItem().getType());
            axe = BedwarsAxe.values()[Math.max(0, axe.ordinal() - 1)];
        }
        if (boughtShears) {
            this.shearsSlot = getPlayer().getInventory().first(Material.SHEARS);
        }

        getPlayer().getInventory().clear();

        if (getTeam().getBed().isBroken()) {
            setState(PlayerState.DEAD);
            setLastDamager(null);
            getPlayer().setGameMode(GameMode.SPECTATOR);
            getPlayer().teleport(new Location(getPlayer().getWorld(), 0, 100, 0));
            if (getTeam().getPlayers().stream().allMatch(bpl -> bpl.getState() == PlayerState.DEAD)) {
                getTeam().eliminate();
            }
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

    /**
     * Rejoin the game
     */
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

    /**
     * Set the player state
     */
    public void setState(PlayerState state) {
        this.state = state;
        // Any code that needs to be executed during a state change goes here
    }

    public void setArmor(BedwarsArmor armor) {
        this.armor = armor;
        if (state == PlayerState.PLAYING) {
            getPlayer().getInventory().setArmorContents(PlayerArmor.createArmor(this));
        }
    }

    public String[] getFavorites() {
        return getStats("Bedwars").getOrSet("favourites_2", "wool,stone_sword,null,wooden_pickaxe,null,speed_ii_potion_(45_seconds),tnt,null,oak_wood_planks,iron_boots,wooden_axe,null,invisibility_potion_(30_seconds),water_bucket,null,shears,null,null,dream_defender,fireball,golden_apple").split(",");
    }

    public void setFavorites(String[] favs) {
        getStats("Bedwars").set("favourites_2", String.join(",", favs));
    }

    public String[] getHotbarFavorites() {
        return getStats("Bedwars").getOrSet("favorite_slots", "MELEE,null,null,null,null,null,null,null,COMPASS").split(",");
    }

    public void setHotbarFavorites(String[] favs) {
        getStats("Bedwars").set("favorite_slots", String.join(",", favs));
    }

    public KillMessages.MessageSet getMessages() {
        return KillMessages.defaultMessage; // TODO: Get player's selected messages
    }

    @Override
    public BedwarsTeam getTeam() {
        return (BedwarsTeam) super.getTeam();
    }

    public long getBedwarsExp() {
        return getStats("Bedwars").getOrSet("Experience", 500L); // TODO: Check if this is true
    }
    public int getBedwarsLevel() {
        return BedwarsLevel.getLevelForExp(getBedwarsExp());
    }
    public BedwarsLevel.BedwarsPrestige getBedwarsPrestige() {
        return BedwarsLevel.getPrestigeForExp(getBedwarsExp());
    }

    public enum PlayerState {
        WAITING, PLAYING, RESPAWNING, DISCONNECTED, DEAD
    }
}
