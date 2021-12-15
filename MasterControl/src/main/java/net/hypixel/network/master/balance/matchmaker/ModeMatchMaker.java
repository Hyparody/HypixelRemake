package net.hypixel.network.master.balance.matchmaker;

import lombok.Getter;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.game.GameMode;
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
    private final GameMode mode;

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Set<Instance> modeInstances = new HashSet<>();

    public ModeMatchMaker(GameMode mode) {
        this.mode = mode;
    }

    public void addInstance(Instance instance) {
        modeInstances.add(instance);
    }

    public void removeInstance(Instance instance) {
        modeInstances.remove(instance);
    }

    public Instance update(QueuedGroup group) {
        Instance result = null;
        List<UUID> players = group.getPlayers();
        lock.lock();
        try {
            for (Instance modeInstance : modeInstances) {
                if (modeInstance.getServerState() != ServerState.ONLINE) //This should almost never happen
                    continue;
                if (modeInstance.getMatchHelper().reserve(players)) {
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
                        //If send fails, release the spot
                        masterPlayer.send(result, (r) -> {
                            if (!r) {
                                // Failed.
                                finalResult.getMatchHelper().release(player);
                            } else {
                                // Success.
                                masterPlayer.setLastMiniAssigned(finalResult);
                            }
                        });
                        //If the send is successful the instance should send a player count update and it will be released when that happens
                    } else {
                        //Player not online anymore, so release the spot
                        result.getMatchHelper().release(player);
                    }
                } catch (IllegalStateException e) {
                    e.printStackTrace();
                }
            }
        }

        return result;
    }
}
