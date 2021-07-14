package net.hypixel.network.master.balance.matchmaker;

import lombok.Getter;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.group.QueuedGroup;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class ModeMatchMaker {
    @Getter
    private String mode;

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Set<QueuedGroup> queue = new HashSet<>();
    private final Set<Instance> modeInstances = new HashSet<>();

    public ModeMatchMaker(String mode) {
        this.mode = mode;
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
        lock.lock();
        try {
            int groupSize = group.getSize();
            for (Instance modeInstance : modeInstances) {
                if (modeInstance.getInstanceState() != ServerState.ONLINE) //This should almost never happen
                    continue;
                if (modeInstance.getCapacityManager().reserve(groupSize)) {
                    result = modeInstance;
                    break;
                }
            }
        } finally {
            lock.unlock();
        }

        if (result != null) {

            //Send players to the resulting instance
            for (UUID player : group.getPlayers()) {
                try {
                    MasterPlayer masterPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(player);
                    if (masterPlayer != null) masterPlayer.send(result);
                } catch (IllegalStateException e) {
                    e.printStackTrace();
                }
            }
        }

        return result;
    }
}
