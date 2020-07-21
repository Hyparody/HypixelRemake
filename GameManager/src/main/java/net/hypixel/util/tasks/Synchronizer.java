/*
 * Copyright (c) 2020. UltraDev
 */

package net.hypixel.util.tasks;

import net.hypixel.gamemanager.GameManager;
import org.bukkit.Bukkit;

public class Synchronizer {
    public static int synchronize(Runnable run) {
        if (Bukkit.isPrimaryThread()) {
            run.run();
            return -1;
        } else {
            return Bukkit.getScheduler().runTask(GameManager.instance, run).getTaskId();
        }
    }

    public static int desynchronize(Runnable run) {
        return Bukkit.getScheduler().runTaskAsynchronously(GameManager.instance, run).getTaskId();
    }
}