package net.hypixel.util.menus;

import net.hypixel.gamemanager.GameManager;
import net.hypixel.util.tasks.Synchronizer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MenuManager implements Listener {
    public static MenuManager instance;
    private WeakListMenu<Menu> menus = new WeakListMenu<>();
    private Map<UUID, InvInfo> infos = new HashMap<>();
    private BukkitRunnable updateTask;

    static {
        new MenuManager();
    }

    public MenuManager() {
        instance = this;

        this.updateTask = new BukkitRunnable() {
            long counter = 0;

            @Override
            public void run() {
                for (Menu m : menus) {
                    if (m == null)
                        continue;
                    Map<Integer, MenuElement> elements = m.getElements();
                    for (int i = 0; i < elements.size(); i++) {
                        MenuElement e = elements.get(i);
                        if (e == null) {
                            continue;
                        }
                        if (!e.isDoingUpdates() || e.getUpdateHandler() == null) {
                            continue;
                        }
                        if (counter % (e.getUpdateEvery() != 0 ? Math.max(e.getUpdateEvery() / 2, 1) : 0) == 0) {
                            e.getUpdateHandler().handleUpdate(e);
                            MenuManager.instance.invalidateElementsInInvForMenu(m, i);
                        }
                    }
                }
                counter++;
                if (counter < 0) {
                    counter = 0;
                }
            }
        };
        this.updateTask.runTaskTimer(GameManager.instance, 0, 2);

        Bukkit.getPluginManager().registerEvents(this, GameManager.instance);
    }

    public void disable() {
        this.updateTask.cancel();
    }

    public synchronized void addMenu(Menu menu) {
        if (this.menus.contains(menu)) {
            return;
        }
        this.menus.add(menu);
    }

    public InvInfo getInfo(UUID player) {
        if (this.infos.containsKey(player)) {
            return this.infos.get(player);
        }
        return new InvInfo(null, null);
    }

    public void setInfo(UUID player, InvInfo info) {
        this.infos.put(player, info);
    }

    public void invalidateInvsForMenu(Menu m) {
        Synchronizer.synchronize(() -> {
            if (m == null) {
                return;
            }
            for (Player p : Bukkit.getOnlinePlayers()) {
                InvInfo info = this.getInfo(p.getUniqueId());
                if (info != null) {
                    if (info.getCurrentMenu() == m) {
                        m.open(p, info.getData());
                    }
                }
            }
        });
    }


    public void closeInvs(Menu m) {
        if (m == null) {
            return;
        }
        Synchronizer.synchronize(() -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                InvInfo info = this.getInfo(p.getUniqueId());
                if (info != null) {
                    if (info.getCurrentMenu() == m) {
                        p.closeInventory();
                    }
                }
            }
        });
    }

    public void closeInvs(Class<? extends Menu> clazz) {
        if (clazz == null) {
            return;
        }
        Synchronizer.synchronize(() -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                InvInfo info = this.getInfo(p.getUniqueId());
                if (info != null) {
                    if (clazz.isInstance(info.getCurrentMenu())) {
                        p.closeInventory();
                    }
                }
            }
        });
    }

    public void invalidateElementsInInvForMenu(Menu m, int slot) {
        Synchronizer.synchronize(() -> {
            if (m == null) {
                return;
            }
            for (Player p : Bukkit.getOnlinePlayers()) {
                InvInfo info = this.getInfo(p.getUniqueId());
                if (info != null) {
                    if (info.getCurrentMenu() != null && info.getCurrentMenu().equals(m)) {
                        Inventory inv = info.getCurrentInv();
                        if (slot > -1 && slot < inv.getSize()) { //If the slot is a valid slot in the inventory
                            inv.setItem(slot, m.getElement(slot) != null ? m.getElement(slot).getItem() : null);
                        }
                    }
                }
            }
        });
    }

    private void handleClose(UUID player, Inventory inv) {
    }

    //private Map<UUID, Long> lastClosed = new HashMap<>();

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (infos.containsKey(e.getPlayer().getUniqueId())) {
//            if(infos.get(e.getPlayer().getUniqueId()).getCurrentMenu() == e.getInventory()) {
//
//            }
            UUID player = e.getPlayer().getUniqueId();
            if (infos.containsKey(player)) {
                if (infos.get(player).getCurrentMenu() == null) {
                    return;
                }
                if (infos.get(player).getCurrentInv() != null && !infos.get(player).getCurrentInv().equals(e.getInventory())) {
                    return;
                }
                infos.get(player).getCurrentMenu().onClose(e);
                infos.put(player, new InvInfo(null, null));
            }
        }
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        if (event.getPlugin().equals(GameManager.instance)) {
            for (UUID id : infos.keySet()) {
                if (Bukkit.getPlayer(id) != null) {
                    Bukkit.getPlayer(id).closeInventory();
                }
            }
        }
    }

    @EventHandler
    public void onClick(InventoryDragEvent e) {
        if (this.infos.containsKey(e.getWhoClicked().getUniqueId())) {
            InvInfo info = this.getInfo(e.getWhoClicked().getUniqueId());
            if (info.getCurrentInv() != null && info.getCurrentInv().equals(e.getView().getTopInventory()) && info.getCurrentMenu() != null) {
                for (int rawSlot : e.getRawSlots()) {
                    if (rawSlot < e.getView().getTopInventory().getSize()) {
                        e.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent e) {
//        Inventory clicked = e.getClickedInventory();
//        if (clicked.getHolder() == null)
//            return;
//        if (clicked.getHolder() instanceof MenuHolder) {
//            MenuHolder holder = (MenuHolder) clicked.getHolder();
//            Menu menu = holder.getMenu();
//            if (menu.getElement(e.getSlot()) == null)
//                return;
//            if (menu.getElement(e.getSlot()).isStaticItem())
//                e.setCancelled(true);
//            MenuElement.ClickHandler handler = menu.getElement(e.getSlot()).getClickHandler();
//            if (handler != null) {
//                handler.handleClick(e, info);
//            } else {
//                MenuElement.ClickHandler clickHandler = info.getCurrentMenu().getDefaultClickHandler();
//                if (clickHandler != null) {
//                    clickHandler.handleClick(e, info);
//                }
//            }
//        })
        if (!this.infos.containsKey(e.getWhoClicked().getUniqueId())) {
            return;
        }
        InvInfo info = this.getInfo(e.getWhoClicked().getUniqueId());
        if (info.getCurrentInv() == null || info.getCurrentMenu() == null)
            return;

        if (info.getCurrentInv().equals(e.getClickedInventory())) {
            if (info.getCurrentMenu().getElement(e.getSlot()) != null) {
                if (info.getCurrentMenu().getElement(e.getSlot()).isStaticItem()) {
                    e.setCancelled(true);
                }
                MenuElement.ClickHandler handler = info.getCurrentMenu().getElement(e.getSlot()).getClickHandler();
                if (handler != null) {
                    handler.handleClick(e, info);
                } else {
                    MenuElement.ClickHandler clickHandler = info.getCurrentMenu().getDefaultClickHandler();
                    if (clickHandler != null) {
                        clickHandler.handleClick(e, info);
                    }
                }
            } else {
                MenuElement.ClickHandler clickHandler = info.getCurrentMenu().getDefaultClickHandler();
                if (clickHandler != null) {
                    clickHandler.handleClick(e, info);
                }
            }
        } else if (info.getCurrentInv().equals(e.getWhoClicked().getOpenInventory().getTopInventory())) {
            MenuElement.ClickHandler handler = info.getCurrentMenu().getOwnInventoryClickHandler();
            if (handler != null)
                handler.handleClick(e, info);
        }
    }

    public void enable() {
        // Does nothing, serves as a method call to force enable the menu manager
    }
}
