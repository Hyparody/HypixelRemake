package net.hypixel.goliath.socket;

import io.socket.socketio.server.SocketIoSocket;

import java.util.*;

public class PlayerDataTracking {
    public static final PlayerDataTracking instance = new PlayerDataTracking();

    private class TrackedPlayerData {
        private UUID id;
        private Set<SocketIoSocket> tracking;

        public TrackedPlayerData(UUID id) {
            this.id = id;
            this.tracking = new HashSet<>();
        }
    }

    private Map<UUID, TrackedPlayerData> tracked = new HashMap<>();

    private PlayerDataTracking() {}

    public void disconnect(SocketIoSocket socket) {

    }
    public void track(SocketIoSocket socket, UUID id) {
        TrackedPlayerData dat = tracked.computeIfAbsent(id, TrackedPlayerData::new);
    }
}
