package net.hypixel.servermanager;

import lombok.RequiredArgsConstructor;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.game.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class JarManager {
    private Logger logger = LoggerFactory.getLogger("JarManager");

    private final ServerManager parent;

    private final Map<String, byte[]> jars = new HashMap<>();

    private final Map<String, CompletableFuture<byte[]>> awaitingJars = new ConcurrentHashMap<>();

    /**
     * Get the executable jar for a specific ServerType
     *
     * @param type Server type
     * @return bytes of jar, or null if no such jar exists
     */
    public byte[] getExecutable(ServerType type) {
        return getJar("executables/" + type.name().toLowerCase());
    }

    /**
     * Get the proxy plugin
     *
     * @return bytes of jar, or null if no such jar exists
     */
    public byte[] getProxyPlugin() {
        return getJar("core/proxy");
    }

    /**
     * Get the GameManager
     *
     * @return bytes of jar, or null if no such jar exists
     */
    public byte[] getGameManager() {
        return getJar("core/gamemanager");
    }

    /**
     * Get the plugin corresponding to a specific GameType
     *
     * @param gameType Game type
     * @return bytes of jar, or null if no such jar exists
     */
    public byte[] getGamePlugin(GameType gameType) {
        return getJar("games/" + gameType.dbName);
    }

    public byte[] getAdditional(ServerType type) {
        return getJar("additional/" + type.name().toLowerCase());
    }
    public byte[] getAdditional(String str) {
        return getJar("additional/" + str);
    }

    /**
     * Get a jar from MasterControl, or use the cached version if still valid
     *
     * @param path Path to jar
     * @return bytes of jar, or null if no such jar exists
     */
    private byte[] getJar(String path) {
        logger.debug("Looking for jar: " + path);
        if (awaitingJars.containsKey(path)) {
            return awaitingJars.get(path).join();
        }

        CompletableFuture<byte[]> future = new CompletableFuture<>();
        CompletableFuture<byte[]> prevFuture = awaitingJars.putIfAbsent(path, future);
        if (prevFuture != null) {
            return prevFuture.join();
        }

        if (jars.containsKey(path)) {
            int hashCode = Arrays.hashCode(jars.get(path));
            logger.debug("Found cached version, verifying hashcode " + hashCode);
            boolean valid = parent.connection.controller.verifyExecutable(path, hashCode).queue().join().valid;
            if (valid) {
                logger.debug("Valid.");
                future.complete(jars.get(path));
                jars.remove(path);
                return jars.get(path);
            }
        }
        logger.debug("Downloading jar...");
        byte[] newData = parent.connection.controller.getExecutable(path).queue().join().data;
        logger.debug("Download complete");
        jars.put(path, newData);
        future.complete(newData);
        jars.remove(path);
        return newData;
    }
}
