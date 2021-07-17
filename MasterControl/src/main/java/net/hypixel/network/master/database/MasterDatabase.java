package net.hypixel.network.master.database;

import net.hypixel.network.base.connection.packet.database.request.RequestPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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
            JsonMeta meta = database.getPlayerData(player);
            if(meta == null) { //TODO create new one then upsert
                meta = new JsonMeta();
                database.upsertPlayerData(player, meta);
            }
            future.complete(meta);
        });
        return future;
    }

    @RequestSubscription
    private void onRequestPlayerData(Instance instance, RequestPlayerData request) {
        loadPlayerData(request.player).thenAccept((data) -> {
            ResponsePlayerData response = new ResponsePlayerData(data);
            instance.getConnection().respond(request.reqId, response);
        });
    }

    @RequestSubscription
    private void onRequestUpdatePlayerData(Instance instance, RequestUpdatePlayerData request) {
        submit(() -> database.upsertPlayerData(request.player, request.reduced));
    }


    private Future<?> submit(Runnable runnable) {
        return service.submit(() -> {
            try {
                runnable.run();
            } catch (Throwable e) {
                e.printStackTrace();
            }
        });
    }
}
