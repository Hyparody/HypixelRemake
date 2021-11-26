package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.packet.WrappedPacketEntityEquipment;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.events.EventSubscription;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEquipment;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ItemInvisPot extends DynamicItemHandler {

    public static Field EID;
    public static Field SLOT;
    public static Field STACK;

    private Set<Integer> invisibleEntities = new HashSet<>();

    static {
        try {
            EID = PacketPlayOutEntityEquipment.class.getDeclaredField("a");
            EID.setAccessible(true);

            SLOT = PacketPlayOutEntityEquipment.class.getDeclaredField("b");
            SLOT.setAccessible(true);

            STACK = PacketPlayOutEntityEquipment.class.getDeclaredField("c");
            STACK.setAccessible(true);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    public ItemInvisPot() {
        super(null);
        ItemStack stack = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) stack.getItemMeta();
        meta.setDisplayName("Invisibility Potion (30 seconds)");
        meta.setBasePotionData(new PotionData(PotionType.INVISIBILITY));
        meta.addItemFlags(ItemFlag.HIDE_POTION_EFFECTS);
        stack.setItemMeta(meta);
        this.item = stack;
    }

    @Override
    protected void onInit(Bedwars game) {
        game.addUpdateCallback(this::update);
    }

    int i = 0;

    public void update() {
        if (i++ % 5 == 0) {
            for (BedwarsPlayer player : game.getPlayerManager().getPlayers()) {
                if (!player.isOnline())
                    continue;
                Player p = player.getPlayer();
                if (!p.hasPotionEffect(PotionEffectType.INVISIBILITY) && invisibleEntities.contains(p.getEntityId()))
                    setInvisible(p, false);

                if(invisibleEntities.contains(p.getEntityId())) {
                    p.getWorld().spawnParticle(Particle.FOOTSTEP, p.getLocation().add(0, 0.05, 0), 1);
                }
            }
        }
    }

    public void setInvisible(Player player, boolean value) {
        if (value) { //Make invisible
            invisibleEntities.add(player.getEntityId());

            List<PacketPlayOutEntityEquipment> packets = new ArrayList<>();

            for (EnumItemSlot equipmentSlot : EnumItemSlot.values()) {
                if (equipmentSlot == EnumItemSlot.MAINHAND || equipmentSlot == EnumItemSlot.OFFHAND)
                    continue;

                PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(player.getEntityId(), equipmentSlot, CraftItemStack.asNMSCopy(null));

                packets.add(packet);
            }

            player.getWorld().getPlayers().forEach((p) ->
                    packets.forEach((packet) -> ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet)));
        } else { //Make visible
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
            invisibleEntities.remove(player.getEntityId());

            List<PacketPlayOutEntityEquipment> packets = new ArrayList<>();

            for (EnumItemSlot equipmentSlot : EnumItemSlot.values()) {
                if (equipmentSlot == EnumItemSlot.MAINHAND || equipmentSlot == EnumItemSlot.OFFHAND)
                    continue;

                PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(player.getEntityId(), equipmentSlot,
                        ((CraftPlayer) player).getHandle().getEquipment(equipmentSlot));

                packets.add(packet);
            }

            player.getWorld().getPlayers().forEach((p) ->
                    packets.forEach((packet) -> ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet)));
        }
    }

    @EventSubscription
    private void onDrink(PlayerItemConsumeEvent event) {
        if (matches(event.getItem()) && game.getGameState() == GameState.GAME) {
            setInvisible(event.getPlayer(), true);
            event.setCancelled(true);
            event.getPlayer().getInventory().setItemInMainHand(null);
            event.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 30 * 20, 1, false, false));
        }
    }

    @EventSubscription
    private void onDamage(EntityDamageByEntityEvent event) {
        if (invisibleEntities.contains(event.getEntity().getEntityId())) {
            setInvisible((Player) event.getEntity(), false);
        }
    }

    @EventSubscription
    private void onPacket(WrappedPacketEntityEquipment event) {
        if (game.getGameState() != GameState.GAME)
            return;
        PacketPlayOutEntityEquipment packet = event.packet;
        try {
            int entityId = EID.getInt(packet);

            if (!invisibleEntities.contains(entityId)) //Not invisible
                return;

            //Invisible
            EnumItemSlot slot = (EnumItemSlot) SLOT.get(packet);
            if (slot == EnumItemSlot.MAINHAND || slot == EnumItemSlot.OFFHAND)
                return;

            STACK.set(packet, CraftItemStack.asNMSCopy(null));

        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

}
