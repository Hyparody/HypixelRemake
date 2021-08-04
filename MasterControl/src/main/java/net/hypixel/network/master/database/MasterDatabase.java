package net.hypixel.network.master.database;

import net.hypixel.network.base.connection.packet.database.request.RequestPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnectionHolder;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MasterDatabase {
    public HypixelDatabase database;
    public ExecutorService service = Executors.newCachedThreadPool();

    public MasterDatabase() {
        RequestSubscriptions.getInstance().subscribe(this);
        database = new HypMongo(); //TODO credentials/remote
    }

    public CompletableFuture<JsonMeta> loadPlayerData(UUID player) {
        CompletableFuture<JsonMeta> future = new CompletableFuture<>();
        service.submit(() -> {
            future.complete(loadPlayerDataSync(player));
        });
        return future;
    }

    public JsonMeta loadPlayerDataSync(UUID player) {
        JsonMeta meta = database.getPlayerData(player);
        if(meta == null) { //TODO create new one then upsert
            meta = new JsonMeta();
            database.upsertPlayerData(player, meta);
        }
        return meta;
    }

    @RequestSubscription
    private void onRequestPlayerData(Instance instance, RequestPlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if(player != null) {
            ResponsePlayerData response = new ResponsePlayerData(player.data);
            instance.getConnection().respond(request.reqId, response);
        } else {
            loadPlayerData(request.player).thenAccept((data) -> {
                ResponsePlayerData response = new ResponsePlayerData(data);
                instance.getConnection().respond(request.reqId, response);
            });
        }
    }

    @RequestSubscription
    private void onRequestUpdatePlayerData(ServerConnectionHolder sender, RequestUpdatePlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if(player != null) {
            player.data.putAll(request.reduced, false);
            player.getServer().thenAccept((i) -> {
                if(i != sender) {
                    i.getConnection().request(new RequestUpdatePlayerData(player.id, request.reduced));
                }
            });
        } else {
            CompletableFuture<MasterPlayer> future = MasterControl.getInstance().proxyManager.playerManager.getLoadedOrLoadingPlayer(request.player);
            if(future != null) {
                future.thenAccept(masterPlayer -> {
                    masterPlayer.data.putAll(request.reduced, false);
                    masterPlayer.getServer().thenAccept((i) -> {
                        if(i != sender) {
                            i.getConnection().request(new RequestUpdatePlayerData(masterPlayer.id, request.reduced));
                        }
                    });
                });
            }
        }
        service.submit(() -> database.upsertPlayerData(request.player, request.reduced)); //Possibly change to setting data when player logs off (if they're online)
    }
}
