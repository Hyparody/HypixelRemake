package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.gamemanager.lobby.items.profile.MenuProfile;
import net.hypixel.gamemanager.lobby.objects.deliveryman.DeliveryMan;
import net.hypixel.npc.entity.impl.NPCHuman;
import net.hypixel.player.PermissionLevel;
import net.hypixel.util.commands.LobbyCommand;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.Player;

public class CmdTest extends LobbyCommand<LobbyPlayer<? extends Lobby<?, ?>>, Lobby<? extends GamePlayer, ?>> {
    public CmdTest(Lobby<? extends GamePlayer, ?> lobby) {
        super(lobby);

        addAlias("test");

        setPermissionLevel(PermissionLevel.ADMIN);

        setAllowConsole(false);
    }

    @Override
    protected void perform() {
        Player player = getSpigotPlayer();

        DeliveryMan dm = getLobby().getMap().deliveryMan;

        NPCHuman human = (NPCHuman) dm.npc.getEntity();
        human.getSkinTracker().updateViewer(player);
    }
}
