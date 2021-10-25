package net.hypixel.gamemanager.permission;

import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.Server;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissibleBase;

import java.lang.reflect.Field;
import java.util.List;

public class PermOverride {
    private static PermOverride instance;

    public static PermOverride getInstance() {
        return instance;
    }

    private final BaseServer<?> server;

    public PermOverride(BaseServer<?> server) {
        instance = this;

        this.server = server;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription(priority = EventPriority.LOWEST)
    private void onJoin(PlayerJoinEvent event) {
        HyPermissible permissible = new HyPermissible(server, event.getPlayer());
        //Inject permissible.
        try {
            inject(event.getPlayer(), permissible);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

//    @EventSubscription(priority = EventPriority.MONITOR)
//    private void onQuit(PlayerQuitEvent event) {
//        //Remove permissible.
//        try {
//            unInject(event.getPlayer());
//        } catch (NoSuchFieldException | IllegalAccessException e) {
//            e.printStackTrace();
//        }
//    }

    public void inject(Player player, Permissible permissible) throws NoSuchFieldException, IllegalAccessException {
        CraftPlayer craftPlayer = ((CraftPlayer) player);
        Field permField = CraftHumanEntity.class.getDeclaredField("perm");
        permField.setAccessible(true);

        Permissible current = (Permissible) permField.get(craftPlayer);

        permField.set(craftPlayer, permissible);

        if (permissible instanceof PermissibleBase) {
            //copy attachments
            Field attachments = PermissibleBase.class.getDeclaredField("attachments");
            attachments.setAccessible(true);
            ((List) attachments.get(permissible)).addAll((List)attachments.get(current));
        }
    }

//    public void unInject(Player player) throws NoSuchFieldException, IllegalAccessException {
//        CraftPlayer craftPlayer = ((CraftPlayer) player);
//        Field permField = CraftHumanEntity.class.getDeclaredField("perm");
//        permField.setAccessible(true);
//        permField.set(craftPlayer, null);
//    }
}
