package net.hypixel.bedwars.teams.trap;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.atomic.AtomicInteger;

public class TrapHandlerAlarm extends TrapHandler {
    public TrapHandlerAlarm() {
        super("Alarm Trap");
    }

    @Override
    public void handle(BedwarsPlayer trapped, BedwarsTeam trapper) {
        // TODO: Show invis players

        AtomicInteger counter = new AtomicInteger();
        AtomicInteger id = new AtomicInteger();
        id.set(Scheduler.scheduleSyncRepeatingTaskT(() -> {
            if (trapped.getGame().getGameState() != GameState.GAME || counter.get() > 20) {
                Bukkit.getScheduler().cancelTask(id.get());
                return;
            }
            float pitch;
            if (counter.incrementAndGet() % 2 == 0) {
                pitch = 1f;
            } else {
                pitch = 0.8f;
            }
            trapped.getPlayer().playSound(trapped.getPlayer().getLocation(), Sound.BLOCK_NOTE_HARP, 0.5f, pitch);
            trapper.getPlayers().forEach(player -> {
                if (player.isOnline()) {
                    player.getPlayer().playSound(player.getPlayer().getLocation(), Sound.BLOCK_NOTE_HARP, 0.5f, pitch);
                }
            });
        }, 0, 4));
    }
}
