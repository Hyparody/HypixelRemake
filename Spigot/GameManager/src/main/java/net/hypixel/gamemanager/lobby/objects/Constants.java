package net.hypixel.gamemanager.lobby.objects;

import net.hypixel.util.bookmenu.BookMenu;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.command.wrapper.chat.ClickUtil;
import net.ultragrav.command.wrapper.chat.HoverUtil;

public class Constants {
    public static final BookMenu HYTALE_TRAILER_BOOK = new BookMenu().addPage(
            new ChatBuilder()
                    .addText("  &3&lHYTALE TRAILER\n\n")
                    .addText("&rHypixel has been working on its own Standalone game for the past few years.\n\n")
                    .addText("Watch the trailer on the Hytale website!\n\n")
                    .addText("  &5&l&nWATCH TRAILER",
                            HoverUtil.text("&eClick to visit the website!\n&7(brace yourself)"),
                            ClickUtil.url("https://youtu.be/o77MzDQT1cg")
                    )
                    .build()
    );
}
