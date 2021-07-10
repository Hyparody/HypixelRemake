package net.hypixel.bedwars.event;

import lombok.RequiredArgsConstructor;
import net.hypixel.bedwars.generator.AbstractGenerator;

/**
 * Event called when a generator spawns an item
 */
@RequiredArgsConstructor
public class BedwarsGeneratorSpawnItemEvent {
    public final AbstractGenerator<?> generator;
    public boolean cancelled = false;
}
