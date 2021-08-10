package net.hypixel.servermanager;

import java.io.File;
import java.util.List;
import java.util.UUID;

public abstract class ManagedServer {
    private ServerManager parent;

    private UUID id = UUID.randomUUID();

    private File serverDirectory;

    public ManagedServer(ServerManager parent) {
        this.parent = parent;

        this.serverDirectory = new File("servers/" + id.toString());
        this.serverDirectory.mkdirs();
    }

    public void start() {

        // TODO:

        ProcessBuilder builder = new ProcessBuilder("java");
    }

    public void stop() {

    }

    public void delete() {
        if (!this.serverDirectory.delete()) throw new IllegalStateException("Server directory could not be deleted!");
    }
}
