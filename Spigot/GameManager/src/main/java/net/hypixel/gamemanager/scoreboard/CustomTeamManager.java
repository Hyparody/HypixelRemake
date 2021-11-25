package net.hypixel.gamemanager.scoreboard;

import net.hypixel.util.collections.pairs.Pair;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * This class manages the prefixes and suffixes of players using cached teams.
 */
public class CustomTeamManager {
    private static final Map<Pair<String, String>, CustomScoreboardTeam> byPrefix = new HashMap<>();
    private static final Map<String, CustomScoreboardTeam> byPlayer = new HashMap<>();

    private static final CustomTeamManager instance = new CustomTeamManager();

    private CustomTeamManager() {
        EventSubscriptions.instance.subscribe(this, getClass());
    }

    /**
     * Sets the prefix and suffix for a player.
     *
     * @param player The player to set the prefix and suffix for.
     * @param prefix The prefix to set.
     * @param suffix The suffix to set.
     */
    public static void set(String player, String prefix, String suffix) {

        /* Remove from old team */
        CustomScoreboardTeam old = byPlayer.remove(player);
        if (old != null) {
            old.removePlayer(player);
            if (old.getPlayers().isEmpty()) {
                for (Player bukkitPlayer : Bukkit.getOnlinePlayers()) {
                    /* Un-inject */
                    old.uninject(bukkitPlayer.getScoreboard());
                }
                /* Remove from cache */
                Pair<String, String> prefixSuffix = new Pair<>(old.getPrefix(), old.getSuffix());
                byPrefix.remove(prefixSuffix);
            }
        }

        if (prefix == null || suffix == null) {
            return;
        }

        /* Colour translate the prefix and suffix */
        prefix = ChatColor.translateAlternateColorCodes('&', prefix);
        suffix = ChatColor.translateAlternateColorCodes('&', suffix);

        /* Team name can only be 16 characters long */
        String teamName = Long.toHexString(ThreadLocalRandom.current().nextLong());

        prefix = removeDuplicateColourCodes(prefix);
        suffix = removeDuplicateColourCodes(suffix);

        /* Put as much of the prefix as we can into the beginning of the team name, but keep any remaining characters. */
        if (prefix.length() > 16) {
            teamName = prefix.substring(0, 16);
            prefix = prefix.substring(16);
        } else {
            teamName = prefix + teamName.substring(prefix.length());
        }

        /* Put team if not exists */
        Pair<String, String> pair = new Pair<>(prefix, suffix);
        CustomScoreboardTeam team = byPrefix.get(pair);
        if (team == null) {

            team = CustomScoreboardTeam.get(teamName);

            team.setPrefix(prefix);
            team.setSuffix(suffix);

            byPrefix.put(pair, team);

            /* Inject into all the players */
            for (Player bukkitPlayer : Bukkit.getOnlinePlayers()) {
                team.inject(bukkitPlayer.getScoreboard());
            }
        }

        /* Add */
        team.addPlayer(player);
        byPlayer.put(player, team);
    }

    /**
     * Injects the prefix and suffix for all players.
     */
    public static void injectAll() {
        for (Player bukkitPlayer : Bukkit.getOnlinePlayers()) {
            for (CustomScoreboardTeam team : byPrefix.values()) {
                team.inject(bukkitPlayer.getScoreboard());
            }
        }
    }

    /**
     * Un-injects all CustomScoreboardTeams from all online players.
     */
    public static void uninjectAll() {
        for (Player bukkitPlayer : Bukkit.getOnlinePlayers()) {
            for (CustomScoreboardTeam team : byPrefix.values()) {
                team.uninject(bukkitPlayer.getScoreboard());
            }
        }
    }

    @EventSubscription(priority = EventPriority.HIGH)
    private void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        SBPlayer<?> sbPlayer = BoardManager.instance.getPlayer(event.getPlayer().getUniqueId());
        SBoard.validateScoreboard(sbPlayer);

        /* Inject all teams */
        for (CustomScoreboardTeam team : byPrefix.values()) {
            team.inject(player.getScoreboard());
        }
    }

    @EventSubscription
    private void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        /* Remove from cache */
        set(player.getName(), null, null);

        /* Un-inject all teams */
        for (CustomScoreboardTeam team : byPrefix.values()) {
            team.uninject(player.getScoreboard());
        }
    }

    /**
     * Removes colour codes that come right after each other and therefore make no difference.
     * Ex. "&4&5Hello". The &4 is redundant.
     */
    private static String removeDuplicateColourCodes(String str) {
        return str.replaceAll("§[0-9a-fA-F](§[0-9a-fA-F])", "$1");
    }
}
