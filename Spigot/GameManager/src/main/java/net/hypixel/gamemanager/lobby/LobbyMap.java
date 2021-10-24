package net.hypixel.gamemanager.lobby;

import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.lobby.objects.MysteryBox;
import net.hypixel.gamemanager.lobby.objects.deliveryman.DeliveryMan;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public class LobbyMap<L extends Lobby<?, ?>, M extends LobbyMapData> {
    private L lobby;
    private M mapData;

    private List<MysteryBox> mysteryBoxes;
    private DeliveryMan deliveryMan;

    public LobbyMap(L lobby, M mapData) {
        this.lobby = lobby;
        this.mapData = mapData;
    }

    public void create() {
        this.mysteryBoxes = new ArrayList<>();
        for (Location loc : mapData.mysteryBoxes) {
            MysteryBox box = new MysteryBox(loc);
            mysteryBoxes.add(box);
            box.spawn();
        }

        this.deliveryMan = new DeliveryMan(mapData.getDeliveryMan());
    }
}
