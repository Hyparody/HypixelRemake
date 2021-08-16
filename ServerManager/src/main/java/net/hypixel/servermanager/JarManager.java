package net.hypixel.servermanager;

import lombok.RequiredArgsConstructor;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.game.GameType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class JarManager {
    private final ServerManager parent;

    private final Map<String, byte[]> jars = new HashMap<>();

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

    /**
     * Get a jar from MasterControl, or use the cached version if still valid
     *
     * @param path Path to jar
     * @return bytes of jar, or null if no such jar exists
     */
    private byte[] getJar(String path) {
        if (jars.containsKey(path)) {
            int hashCode = Arrays.hashCode(jars.get(path));
            boolean valid = parent.connection.controller.verifyExecutable(path, hashCode).queue().join().valid;
            if (valid) {
                return jars.get(path);
            }
        }
        byte[] newData = parent.connection.controller.getExecutable(path).queue().join().data;
        jars.put(path, newData);
        return newData;
    }
}
