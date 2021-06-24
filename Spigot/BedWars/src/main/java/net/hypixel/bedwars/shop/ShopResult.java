package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShopResult {
    private boolean allowed;
    private String inventory;
    private String chat;
}
