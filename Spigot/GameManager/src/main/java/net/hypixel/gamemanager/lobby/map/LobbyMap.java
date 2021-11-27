package net.hypixel.gamemanager.lobby.map;

import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.lobby.objects.MysteryBox;
import net.hypixel.gamemanager.lobby.objects.deliveryman.DeliveryMan;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import net.hypixel.util.collections.pairs.Pair;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.List;

public class LobbyMap<L extends Lobby<?, ?>, M extends LobbyMapData> {
    protected L lobby;
    protected M mapData;

    private List<MysteryBox> mysteryBoxes;
    public DeliveryMan deliveryMan;

    public LobbyMap(L lobby, M mapData) {
        this.lobby = lobby;
        this.mapData = mapData;
    }

    public void create() {
        this.mysteryBoxes = new ArrayList<>();
        for (Pair<Location, BlockFace> pair : mapData.mysteryBoxes) {
            MysteryBox box = new MysteryBox(pair.getLeft(), pair.getRight());
            mysteryBoxes.add(box);
            box.spawn();
        }

        this.deliveryMan = new DeliveryMan(mapData.getDeliveryMan());
    }
}
