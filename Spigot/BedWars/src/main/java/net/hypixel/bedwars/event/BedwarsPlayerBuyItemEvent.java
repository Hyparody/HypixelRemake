package net.hypixel.bedwars.event;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.shop.ShopElement;

@AllArgsConstructor
public class BedwarsPlayerBuyItemEvent {
    public final ShopElement item;
}
