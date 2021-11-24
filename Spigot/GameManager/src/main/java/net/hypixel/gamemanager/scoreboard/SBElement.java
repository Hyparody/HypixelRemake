package net.hypixel.gamemanager.scoreboard;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.player.HypixelPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SBElement<T extends GamePlayer> {
    private SBTextGetter<T> textProvider;
    protected Map<UUID, String> names = new HashMap<>();
    public SBElement(@NotNull String text){
        textProvider = (p) -> text;
    }

    /**
     * Set the text getter
     * @param getter The text getter
     */
    public SBElement<T> setTextProvider(@NotNull SBTextGetter<T> getter){
        this.textProvider = getter;
        return this;
    }

    /**
     * Set the text getter
     * @param getter The text getter
     */
    public SBElement<T> setTextGetter(@NotNull AltSBTextGetter getter){
        this.textProvider = (p) -> getter.getText();
        return this;
    }

    /**
     * Get the text
     * @return The text returned by the text getter
     */
    public String getText(T player){
        return this.textProvider.getText(player);
    }
}
