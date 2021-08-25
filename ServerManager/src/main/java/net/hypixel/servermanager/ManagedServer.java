package net.hypixel.servermanager;

import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.servermanager.util.AvailablePortFinder;
import net.hypixel.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

public abstract class ManagedServer {
    private Logger logger;

    protected ServerManager parent;

    private UUID id = UUID.randomUUID();

    protected File serverDirectory;

    protected ServerCreationSettings settings;
    protected int port;

    private Process runningProcess;

    public ManagedServer(ServerManager parent, ServerCreationSettings settings) {
        this.parent = parent;
        this.settings = settings;

        this.serverDirectory = new File("servers/" + id.toString());
        this.serverDirectory.mkdirs();

        this.port = parent.getAvailablePort();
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
        logger = LoggerFactory.getLogger(getName());

        logger.info("Setting up server of type: " + getType());

        File exec = new File(serverDirectory, "Server.jar");

        logger.debug("Getting executable data...");
        byte[] data = parent.jarManager.getExecutable(getType());
        logger.debug("Found executable!");
        try (OutputStream os = new FileOutputStream(exec)) {
            os.write(data);
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        logger.debug("Executable created!");

        return true;
    }

    public void start() {
        logger.info("Starting up server...");
        ProcessBuilder builder = new ProcessBuilder("java", "-jar", "-Xmx" + parent.config.serverMemory, "Server.jar")
                .directory(serverDirectory);

        try {
            this.runningProcess = builder.start();

            // TODO: Use runningProcess.getInputStream and runningProcess.getOutputStream

            this.runningProcess.onExit().thenAccept(process -> {
                logger.info("Process ended");
                parent.deleteServer(this);
                delete();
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
