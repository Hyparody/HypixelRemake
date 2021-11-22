package net.hypixel.network.base.server;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

@Getter
@Setter
@AllArgsConstructor
public class ServerCreationSettings implements JsonMetaSerializable {
    private ServerType serverType;
    private GameType gameType;
    private GameMode gameMode;
    private String map;
    private String apiKey;

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("serverType", serverType);
        meta.set("apiKey", apiKey);
        if (gameType != null) meta.set("gameType", gameType);
        if (gameMode != null) meta.set("gameMode", gameMode);
        if (map != null) meta.set("map", map);
        return meta;
    }

    public static ServerCreationSettings deserialize(JsonMeta meta) {
        return new ServerCreationSettings(
                meta.get("serverType"),
                meta.get("gameType"),
                meta.get("gameMode"),
                meta.get("map"),
                meta.get("apiKey"));
    }

    public String toString() {
        return serialize().toString();
    }

    public static Builder builder(String apiKey) {
        return new Builder(apiKey);
    }

    public static class Builder {

        ServerCreationSettings settings;

        public Builder(String apiKey) {
            settings = new ServerCreationSettings(ServerType.PROXY, null, null, null, apiKey);
        }

        public Builder map(String map) {
            settings.setMap(map);
            return this;
        }

        public Builder serverType(ServerType type) {
            settings.setServerType(type);
            return this;
        }

        public Builder gameType(GameType type) {
            settings.setGameType(type);
            if (settings.getServerType() == ServerType.PROXY) {
                settings.setServerType(ServerType.LOBBY);
            }
            return this;
        }

        public Builder gameMode(GameMode mode) {
            if (mode != null) {
                settings.setGameType(mode.parent);
            }
            settings.setGameMode(mode);
            if (settings.getServerType() != ServerType.MINI) {
                settings.setServerType(ServerType.MINI);
            }
            return this;
        }

        public ServerCreationSettings build() {
            return settings;
        }
    }
}
