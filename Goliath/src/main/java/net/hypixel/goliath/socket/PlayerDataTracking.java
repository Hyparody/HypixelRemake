package net.hypixel.goliath.socket;

import io.socket.socketio.server.SocketIoSocket;
import net.hypixel.goliath.GoliathMain;
import net.hypixel.network.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.ultragrav.serializer.JsonMeta;
import org.json.JSONObject;

import java.util.*;

public class PlayerDataTracking {
    public static final PlayerDataTracking instance = new PlayerDataTracking();
    private Map<UUID, TrackedPlayerData> tracked = new HashMap<>();

    private PlayerDataTracking() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    public void disconnect(SocketIoSocket socket) {
        Iterator<TrackedPlayerData> it = tracked.values().iterator();
        while (it.hasNext()) {
            TrackedPlayerData dat = it.next();
            if (dat.remove(socket)) { // Untrack any redundant player data.
                dat.untrack();
                it.remove();
            }
        }
    }

    public void track(SocketIoSocket socket, UUID id) {
        TrackedPlayerData dat = tracked.computeIfAbsent(id, TrackedPlayerData::new);
        dat.add(socket);
    }
    public void untrack(SocketIoSocket socket, UUID id) {
        TrackedPlayerData dat = tracked.get(id);
        if (dat == null) return; // Not tracked.
        if (dat.remove(socket)) {
            dat.untrack();
            tracked.remove(id);
        }
    }

    private static class TrackedPlayerData {
        private UUID id;
        private JsonMeta data;
        private Set<SocketIoSocket> tracking;

        public TrackedPlayerData(UUID id) {
            this.id = id;
            this.tracking = new HashSet<>();

            track();
        }

        public void add(SocketIoSocket socket) {
            tracking.add(socket);

            if (this.data != null) send(socket);
        }

        public boolean remove(SocketIoSocket socket) {
            this.tracking.remove(socket);
            return this.tracking.isEmpty();
        }

        public void track() {
            GoliathMain.instance.connection.controller.playerData(id, true)
                    .queue().thenAccept(res -> update(res.data));
        }
        public void untrack() {
            GoliathMain.instance.connection.controller.untrackPlayerData(id).queue();
        }

        public void update(JsonMeta dat) {
            if (this.data == null) {
                this.data = dat;
            } else {
                this.data.putAll(dat);
            }

            JSONObject obj = new JSONObject(this.data.asMap());
            tracking.forEach(sock -> sock.send("playerdata-" + this.id.toString(), obj));
        }
        private void send(SocketIoSocket sock) {
            System.out.println("Sending playerdata for " + id.toString() + " to: " + sock.getId());
            sock.send("playerdata-" + this.id.toString(), new JSONObject(this.data.asMap()));
        }
    }

    @RequestSubscription
    public void onPlayerDataUpdate(RequestUpdatePlayerData req) {
        UUID pl = req.player;
        TrackedPlayerData dat = tracked.get(pl);
        if (dat == null) return; // PlayerData no longer relevant TODO: send untrack request just in case?

        dat.update(req.reduced);
    }
}
