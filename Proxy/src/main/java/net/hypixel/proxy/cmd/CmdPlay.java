package net.hypixel.proxy.cmd;

import net.hypixel.network.base.connection.packet.balance.response.ResponseQueuePlayer;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameModes;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.provider.EZProvider;
import net.ultragrav.command.wrapper.chat.TextUtil;

public class CmdPlay extends HypixelCommand {
    public CmdPlay(HyProxy proxy) {
        super(proxy);

        addAliases("play");

        setPermissionLevel(PermissionLevel.DEFAULT);

        parameterBuilder(new EZProvider<>("game", GameModes.REGISTRY.asMap())).build();
    }

    @Override
    protected void perform() {
        GameMode mode = getArgument(0);

        getProxy().connection.controller.queuePlayer(getSender().getUniqueId(), mode).queue().thenAccept(res -> {
            String message = switch (res.result) {
                case SUCCESS -> null;
                case NOT_PARTY_LEADER -> "&cOnly the party leader can warp you into a game! Have them click an NPC or &b/party leave";
                case PARTY_TOO_LARGE -> "&cYour party is too large to play &b" + mode.cleanName + "&c!\n" +
                        "&cThe maximum party size for this mode is " + mode.maxPartySize + "&c players!";
                case INVALID_MODE -> "&cInternal queue error INVALID_MODE.";
                case INVALID_PLAYER -> "&cInternal queue error INVALID_PLAYER.";
            };

            if (message == null) return;

            getSender().sendMessage(TextUtil.comp(message));
        });
    }
}
