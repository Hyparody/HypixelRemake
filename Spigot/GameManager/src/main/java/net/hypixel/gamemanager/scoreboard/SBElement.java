package net.hypixel.gamemanager.scoreboard;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SBElement {
    private SBTextGetter textProvider;
    protected Map<UUID, String> names = new HashMap<>();
    public SBElement(@NotNull String text){
        textProvider = (p) -> text;
    }

    /**
     * Set the text getter
     * @param getter The text getter
     */
    public SBElement setTextProvider(@NotNull SBTextGetter getter){
        this.textProvider = getter;
        return this;
    }

    /**
     * Set the text getter
     * @param getter The text getter
     */
    public SBElement setTextGetter(@NotNull AltSBTextGetter getter){
        this.textProvider = (p) -> getter.getText();
        return this;
    }

    /**
     * Get the text
     * @return The text returned by the text getter
     */
    public String getText(Player player){
        return this.textProvider.getText(player);
    }
}
