package net.hypixel.bedwars.teams.trap;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@AllArgsConstructor
public enum TeamTrap {
    BLIND_SLOW(
            new TrapHandlerBlindSlow(),
            new ItemBuilder(Material.TRIPWIRE_HOOK).build(),
            "Inflicts Blindness and Slowness\nfor 8 seconds!"),
    COUNTER(
            new TrapHandlerCounter(),
            new ItemBuilder(Material.FEATHER).build(),
            "Grants Speed II and Jump Boost\nII for 15 seconds to allied\nplayers near your base."),
    ALARM(
            new TrapHandlerAlarm(),
            new ItemBuilder(Material.REDSTONE_TORCH_ON).build(),
            "Reveals invisible players as\nwell as their name and team."),
    MINING_FAT(
            new TrapHandlerMiningFat(),
            new ItemBuilder(Material.IRON_PICKAXE).build(),
            "Inflict Mining Fatigue for 10\nseconds.");

    TrapHandler handler;
    ItemStack icon;
    String description;
}
