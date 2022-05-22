package net.hypixel.servermanager;

import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public abstract class ManagedServer {
    protected Logger logger;

    protected ServerManager parent;

    private UUID id = UUID.randomUUID();

    protected File serverDirectory;

    protected ServerCreationSettings settings;
    protected int port;
    protected int debugPort;

    private Process runningProcess;

    public ManagedServer(ServerManager parent, ServerCreationSettings settings) {
        this.parent = parent;
        this.settings = settings;

        this.serverDirectory = new File("servers/" + id.toString());
        this.serverDirectory.mkdirs();

        this.port = parent.getAvailablePort();

        if (parent.development) {
            this.debugPort = parent.getAvailableDebugPort();
        }
    }

    public abstract ServerType getType();

    public abstract String getName();

    public abstract String getShutdownCommand();

    public ServerInfo createInfo() {
        return new ServerInfo(getName(), parent.config.ip, port);
    }

    /**
     * Set up the server jar and config, return false if setup was unsuccessful
     */
    public void setup() {
        logger = LoggerFactory.getLogger(getName());

        logger.info("Setting up server of type: " + getType());
        if (parent.development) {
            logger.info("Development port: " + debugPort);
        }

        File exec = new File(serverDirectory, "Server.jar");

        logger.debug("Getting executable data...");
        byte[] data = parent.jarManager.getExecutable(getType());
        logger.debug("Found executable!");
        try (OutputStream os = new FileOutputStream(exec)) {
            os.write(data);
            os.flush();
        } catch (IOException e) {
            throw new SetupException(e);
        }
        logger.debug("Executable created!");
    }

    protected void handleLog(String line) {
        logger.debug("SERVER > " + line);
    }

    public void start() {
        logger.info("Starting up server...");

        String[] command;
        if (parent.development) {
            command = new String[]{"java", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:" + debugPort,
                    "-jar", "-Xmx" + parent.config.serverMemory, "Server.jar"};
        } else {
            command = new String[]{"java", "-jar", "-Xmx" + parent.config.serverMemory, "Server.jar"};
        }

        ProcessBuilder builder = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .directory(serverDirectory);

        try {
            this.runningProcess = builder.start();

            logger.info("Server started.");

            if (logger.isDebugEnabled()) {
                new Thread(() -> {
                    try {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(this.runningProcess.getInputStream()));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.isEmpty()) continue;
                            handleLog(line);
                        }
                    } catch (Exception e) {
                        logger.error("Error while logging", e);
                    }
                }).start();
            }

            this.runningProcess.onExit().thenAccept(process -> {
                logger.info("Server shutdown detected, deleting server and freeing up capacity!");
                parent.deleteServer(this);
                delete();
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        executeCommand(getShutdownCommand());
    }

    public void executeCommand(String cmd) {
        try {
            this.runningProcess.getOutputStream().write(cmd.getBytes());
            this.runningProcess.getOutputStream().write('\n');
            this.runningProcess.getOutputStream().flush();
        } catch (IOException e) {
            logger.error("Error while executing command: " + cmd, e);
        }
    }

    public void delete() {
        if (!FileUtil.recursiveDelete(serverDirectory))
            throw new IllegalStateException("Server directory could not be deleted!");
    }

    protected void extractAdditional(byte[] bytes) throws Exception {
        ZipInputStream is = new ZipInputStream(new ByteArrayInputStream(bytes));
        ZipEntry ent;
        while ((ent = is.getNextEntry()) != null) {
            String name = ent.getName();
            File file = new File(serverDirectory, name);
            if (name.endsWith("/")) {
                file.mkdirs();
                continue;
            }
            file.getParentFile().mkdirs();
            FileOutputStream os = new FileOutputStream(file);
            byte[] buf = new byte[4096];
            int i;
            while ((i = is.read(buf)) != -1) {
                os.write(buf, 0, i);
            }
            os.flush();
            os.close();
        }
    }
}
