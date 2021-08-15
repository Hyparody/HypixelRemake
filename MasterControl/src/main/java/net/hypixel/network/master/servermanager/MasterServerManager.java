package net.hypixel.network.master.servermanager;

import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.base.connection.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestCreateServer;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestGetJar;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestVerifyJar;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseCreateServer;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseGetJar;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseVerifyJar;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.util.lists.NonCollapsingList;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class MasterServerManager {
    private final Map<String, byte[]> loadedJars = new ConcurrentHashMap<>();

    private final NonCollapsingList<ServerManager> serverManagers = new NonCollapsingList<>();

    private WatchService watcher;

    public MasterServerManager() {
        RequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterServerManager.class);

        try {
            this.watcher = FileSystems.getDefault().newWatchService();

            File dir = new File("servermanager");
            if (!dir.exists()) dir.mkdirs();

            Path dirPath = dir.toPath();

            dirPath.register(watcher,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_MODIFY
            );

            new Thread(() -> {
                while (true) {
                    WatchKey key;
                    try {
                        key = watcher.take();
                    } catch (InterruptedException ex) {
                        return;
                    }

                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();

                        if (kind == StandardWatchEventKinds.OVERFLOW) {
                            continue;
                        }

                        @SuppressWarnings("unchecked")
                        WatchEvent<Path> ev = (WatchEvent<Path>) event;

                        Path fileName = ev.context();
                        System.out.println(fileName.toString());

                        Path child = dirPath.resolve(fileName);

                        File file = child.toFile();
                        if (file.isDirectory()) continue; // I think watcher is deep already

                        if (file.getName().endsWith(".jar")) {
                            // TODO: get path and then update jar
                        }
                    }
                }
            }).start();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Could not create WatchService, file changes will not be pushed out.");
        }
    }

    private ServerManager findFirstAvailable(ServerType type) {
        for (ServerManager serverManager : serverManagers) {
            if (serverManager.type != type) continue;
            if (serverManager.capacity > serverManager.servers) {
                return serverManager;
            }
        }
        return null;
    }

    /**
     * Create a proxy
     * May complete with null if no ServerManager can be found
     *
     * @return CompletableFuture that gives the ServerInfo of the proxy when it is created
     */
    public CompletableFuture<ServerInfo> createProxy() {
        CompletableFuture<ServerInfo> future = new CompletableFuture<>();

        ServerManager manager = findFirstAvailable(ServerType.PROXY);
        if (manager == null) {
            future.complete(null);
            return future;
        }
        manager.connection.request(
                new RequestCreateServer(
                        ServerCreationSettings.builder(MasterControl.getInstance()
                                .keyManager
                                .generate(UUID.randomUUID().toString(), 1).key).build()), res -> {
                    ResponseCreateServer response = (ResponseCreateServer) res;
                    manager.servers = response.serverCount;
                    if (!response.success) {
                        createProxy().thenAccept(future::complete);
                        return;
                    }
                    future.complete(response.info);
                });
        return future;
    }

    private int addServerManager(ServerManager serverManager) {
        return serverManagers.addElement(serverManager);
    }

    private void removeServerManager(ServerManager serverManager) {
        serverManagers.remove(serverManager);
    }

    @RequestSubscription
    public void onIdentifyServerManager(ServerConnection connection, RequestIdentifyServerManager request) {
        String ip = request.ip == null ?
                ((InetSocketAddress) connection.connection.getSocket().getRemoteSocketAddress()).getAddress().getHostAddress() :
                request.ip;

        // TODO: Should I assume that a ServerManager has 0 servers after identifying? Grav: Yes. Or add numServers to above request
        ServerManager serverManager = new ServerManager(connection, request.type, request.capacity, request.serverState, ip, 0);
        int id = addServerManager(serverManager);
        connection.parent = serverManager;
        connection.respond(request.reqId, new ResponseIdentifyServerManager(id, ip));
    }

    @RequestSubscription
    public void onVerifyExecutable(ServerManager server, RequestVerifyJar request) {
        new Thread(() -> {
            byte[] bytes = getJar(request.path);
            if (bytes == null) {
                server.connection.respond(request.reqId, new ResponseVerifyJar(false)); // A non-existant jar is never valid
                return;
            }
            int hashCode = Arrays.hashCode(bytes);
            server.connection.respond(request.reqId, new ResponseVerifyJar(hashCode == request.hashCode));
        }).start();
    }

    @RequestSubscription
    public void onGetExecutable(ServerManager server, RequestGetJar request) {
        new Thread(() -> {
            byte[] bytes = getJar(request.path);
            server.connection.respond(request.reqId, new ResponseGetJar(bytes));
        }).start();
    }

    private byte[] getJar(String path) {
        if (loadedJars.containsKey(path)) return loadedJars.get(path);

        File file = new File("servermanager/" + path + ".jar");
        if (!file.exists())
            throw new IllegalStateException("Could not find jar at: " + path);

        reloadJar(path);
        return loadedJars.get(path);
    }

    private void reloadJar(String path) {
        File file = new File("servermanager/" + path + ".jar");
        if (!file.exists())
            throw new IllegalStateException("Could not find jar at: " + path);

        try (FileInputStream is = new FileInputStream(file)) {
            byte[] bytes = is.readAllBytes();
            loadedJars.put(path, bytes);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
