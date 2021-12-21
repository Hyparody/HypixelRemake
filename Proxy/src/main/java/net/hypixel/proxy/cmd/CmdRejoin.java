package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.chat.components.TextComponent;
import net.ultragrav.chat.formatting.TextColor;
import net.ultragrav.command.wrapper.chat.TextUtil;

public class CmdRejoin extends HypixelCommand {
    public CmdRejoin(HyProxy proxy) {
        super(proxy);

        addAliases("rejoin");

        setAllowConsole(false);

        setPermissionLevel(PermissionLevel.DEFAULT);
    }

    @Override
    protected void perform() {
        getProxy().connection.controller.sendLastMini(getSender().getUniqueId()).queue().thenAccept(res -> {
            if (res.getResult()) return;

            tell(TextComponent.builder("No game to rejoin. This usually happens when the last game you played has already ended and is nothing to worry about.")
                    .color(TextColor.RED).build());
        });
    }
}
