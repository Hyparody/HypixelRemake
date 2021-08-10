package net.hypixel.network.master.balance.matchmaker;

import lombok.Getter;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.group.QueuedGroup;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class ModeMatchMaker {
    @Getter
    private GameType mode;

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Set<QueuedGroup> queue = new HashSet<>();
    private final Set<Instance> modeInstances = new HashSet<>();

    public ModeMatchMaker(GameType mode) {
        this.mode = mode;
    }

    public void queue(QueuedGroup group) {
        lock.lock();
        queue.add(group);
        lock.unlock();
    }

    public void dequeue(QueuedGroup group) {
        lock.lock();
        queue.remove(group);
        lock.unlock();
    }

    public boolean isQueued(QueuedGroup group) {
        lock.lock();
        boolean b = queue.contains(group);
        lock.unlock();
        return b;
    }

    public void addInstance(Instance instance) {
        modeInstances.add(instance);
    }

    public void removeInstance(Instance instance) {
        modeInstances.remove(instance);
    }

    public void update() {
        lock.lock();
        try {
            queue.removeIf(g -> {
                try {
                    Instance i = update(g);
                    return i != null;
                } catch (Exception e) {
                    System.out.println("COULD NOT UPDATE QUEUE!");
                    e.printStackTrace();
                    return true;
                }
            });
        } finally {
            lock.unlock();
        }
    }

    public Instance update(QueuedGroup group) {

        Instance result = null;
        List<UUID> players = group.getPlayers();
        lock.lock();
        try {
            for (Instance modeInstance : modeInstances) {
                if (modeInstance.getInstanceState() != ServerState.ONLINE) //This should almost never happen
                    continue;
                if (modeInstance.getCapacityManager().reserve(players)) {
                    result = modeInstance;
                    break;
                }
            }
        } finally {
            lock.unlock();
        }

        if (result != null) {

            //Send players to the resulting instance
            for (UUID player : players) {
                try {
                    MasterPlayer masterPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(player);
                    if (masterPlayer != null) {
                        Instance finalResult = result;
                        masterPlayer.send(result, (r) -> { if (!r) finalResult.getCapacityManager().release(player); }); //If send fails, release the spot
                        //If the send is successful the instance should send a player count update and it will be released when that happens
                    } else {
                        //Player not online anymore, so release the spot
                        result.getCapacityManager().release(player);
                    }
                } catch (IllegalStateException e) {
                    e.printStackTrace();
                }
            }
        }

        return result;
    }
}
