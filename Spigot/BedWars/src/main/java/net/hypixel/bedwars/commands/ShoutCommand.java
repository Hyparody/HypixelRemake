package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.commands.InstanceCommand;

public class ShoutCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public ShoutCommand(Bedwars bedwars) {
        super(bedwars);

        addAlias("shout");

        setAllowConsole(false);
        setCheckParams(false);
    }

    @Override
    protected void perform() {
        String msg = String.join(" ", getArgs());

        BedwarsPlayer pl = getGamePlayer();
        long diff = System.currentTimeMillis() - pl.lastShout;
        if (diff < 60000) {
            int secs = (int) ((60000 - diff) / 1000);
            tell("&cYou must wait &e" + secs + "&c seconds until you can use /shout again!");
            return;
        }

        TeamColor tc = pl.getTeam().getTeamColor();
        getGame().broadcast("&6[SHOUT] " + tc.getChatColor() + "[" + tc.name() + "] " + pl.getPrefix() + pl.getName() + "&f: " + msg);
    }
}
