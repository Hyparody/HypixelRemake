package net.hypixel.bedwars.event;

import lombok.RequiredArgsConstructor;
import net.hypixel.bedwars.generator.AbstractGenerator;

@RequiredArgsConstructor
public class BedwarsGeneratorSpawnItemEvent {
    public final AbstractGenerator<?> generator;
    public boolean cancelled = false;
}
