package net.hypixel.network.master.console;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.command.MasterCommandManager;

import java.util.Scanner;

public class MasterConsole extends Thread {

    private static MasterConsole instance;

    public static MasterConsole getInstance() {
        return instance;
    }

    private final Scanner scanner = new Scanner(System.in);

    public MasterConsole() {
        super("MasterConsole");
        instance = this;
        start();
    }

    public void run() {
        MasterControl.getInstance().logger.debug("Console Listening...");
        try {
            while (scanner.hasNextLine() && !isInterrupted()) {
                String line = scanner.nextLine();
                //Process the lines.
                System.out.println("Getting line");
                MasterCommandManager.getInstance().processCommand(MasterControl.getInstance().consoleSender, line);
            }
        } catch(IllegalStateException ignored) {}
    }

    public void end() {
        scanner.close();
        interrupt();
    }
}
