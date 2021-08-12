package net.hypixel.servermanager;

import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerType;
import net.hypixel.servermanager.util.AvailablePortFinder;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

public abstract class ManagedServer {
    protected ServerManager parent;

    private UUID id = UUID.randomUUID();

    protected File serverDirectory;

    protected int port;

    private Process runningProcess;

    public ManagedServer(ServerManager parent) {
        this.parent = parent;

        this.serverDirectory = new File("servers/" + id.toString());
        this.serverDirectory.mkdirs();

        this.port = AvailablePortFinder.getNextAvailable(30000);
    }

    public abstract ServerType getType();
    public abstract String getName();

    public ServerInfo createInfo() {
        return new ServerInfo(getName(), parent.config.ip, port);
    }

    /**
     * Set up the server jar and config, return false if setup was unsuccessful
     */
    public boolean setup() {
        File exec = new File(serverDirectory, "Server.jar");

        byte[] data = parent.jarManager.getExecutable(getType());
        try (OutputStream os = new FileOutputStream(exec)) {
            os.write(data);
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }

    public void start() {
        ProcessBuilder builder = new ProcessBuilder("java", "-jar", "Server.jar")
                .directory(serverDirectory);

        try {
            this.runningProcess = builder.start();
            this.runningProcess.onExit().thenAccept(process -> {

            });
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public void stop() {

    }

    public void delete() {
        if (!FileUtil.recursiveDelete(serverDirectory))
            throw new IllegalStateException("Server directory could not be deleted!");
    }
}
