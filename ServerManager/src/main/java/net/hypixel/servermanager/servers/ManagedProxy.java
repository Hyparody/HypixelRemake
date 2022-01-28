package net.hypixel.servermanager.servers;

import net.hypixel.config.server.ProxyConfig;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.hypixel.servermanager.ManagedServer;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.servermanager.SetupException;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ManagedProxy extends ManagedServer {
    public ManagedProxy(ServerManager parent, ServerCreationSettings settings) {
        super(parent, settings);
    }

    @Override
    public ServerType getType() {
        return ServerType.PROXY;
    }

    @Override
    public String getName() {
        return "proxy-" + parent.getNiceName(this);
    }

    @Override
    public String getShutdownCommand() {
        return "end";
    }

    @Override
    public void setup() {
        // Make sure jar was downloaded successfully
        super.setup();

        // Download proxy plugin
        byte[] proxyPlugin = parent.jarManager.getProxyPlugin();

        new File(serverDirectory, "plugins").mkdirs();
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/Proxy.jar"))) {
            os.write(proxyPlugin);
            os.flush();
        } catch (IOException e) {
            throw new SetupException(e);
        }

        // Create proxy plugin config
        ProxyConfig config = new ProxyConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, settings.getApiKey(),
                getName(), parent.config.ip, port
        );
        try {
            FileUtil.saveObjectJson(new File(serverDirectory, "proxy.json"), config);
        } catch (Exception e) {
            throw new SetupException(e);
        }

        // Create proxy config
        try {
            FileUtil.writeString(new File(serverDirectory, "config.yml"), createBungeeConfig());
        } catch (Exception e) {
            throw new SetupException(e);
        }

        // Download additional files
        try {
            extractAdditional(parent.jarManager.getAdditional(getType()));
        } catch(Exception e) {
            throw new SetupException(e);
        }
    }

    private String createBungeeConfig() {
        return "log_commands: false\n" +
                "online_mode: true\n" +
                "servers:\n" +
                "listeners:\n" +
                "- query_port: 25577\n" +
                "  query_enabled: false\n" +
                "  proxy_protocol: false\n" +
                "  bind_local_address: true\n" +
                "  host: " + parent.config.ip + ":" + port + "\n" +
                "  max_players: 1\n" +
                "prevent_proxy_connections: true\n" +
                "log_pings: false\n" +
                "ip_forward: true\n";
    }

    @Override
    protected void handleLog(String line) {
        super.handleLog(line);
        if (line.contains("Listening on /") && line.endsWith("" + port)) {
            logger.info("Server startup complete!");
        }
    }

    @Override
    public void stop() {
        // TODO: Figure out why sending commands to proxy isn't working, this is a temporary solution
        parent.connection.controller
                .redirect(getName(), new RequestServerShutdown(true, "ServerManager requested shutdown"));
    }
}
