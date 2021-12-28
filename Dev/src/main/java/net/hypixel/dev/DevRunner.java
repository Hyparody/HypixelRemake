package net.hypixel.dev;

import net.hypixel.dev.runner.RunnerConfigPanel;
import net.hypixel.dev.runner.RunnerPanel;

import java.io.File;

public class DevRunner {
    public static void main(String[] args) {
        File dir = new File("hyparody-dev");
        if (dir.exists()) {
            new RunnerPanel(dir);
        } else {
            dir.mkdirs();
            new RunnerConfigPanel(dir);
        }
    }
}
