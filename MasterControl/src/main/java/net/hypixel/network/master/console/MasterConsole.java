package net.hypixel.network.master.console;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.command.MasterCommandManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MasterConsole extends Thread {

    private static MasterConsole instance;

    public static MasterConsole getInstance() {
        return instance;
    }

    private Scanner scanner = new Scanner(System.in);

    public MasterConsole() {
        super("MasterConsole");
        instance = this;
        start();
    }

    public void run() {
        while (true) {
            List<String> lines = new ArrayList<>();
            //Check if there's new lines.
            while (scanner.hasNextLine()) {
                lines.add(scanner.nextLine());
            }
            //Process the lines.
            for (String line : lines) {
                MasterCommandManager.getInstance().processCommand(MasterControl.getInstance().consoleSender, line);
            }
        }
    }
}
