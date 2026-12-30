package me.devleo.lkits.lkits.listeners;

import me.devleo.lkits.lkits.KitManager;
import me.devleo.lkits.lkits.gui.KitMenu;
import me.devleo.lkits.lkits.gui.KitPreviewMenu;
import me.devleo.lkits.lkits.item.Kit;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.java.JavaPlugin;

public class MenuListener implements Listener {

    private final JavaPlugin plugin;
    private final KitManager kitManager;

    public MenuListener(JavaPlugin plugin, KitManager kitManager) {
        this.plugin = plugin;
        this.kitManager = kitManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryHolder holder = top.getHolder();
        if (!isMenu(holder)) return;

        e.setCancelled(true);

        int slot = e.getRawSlot();
        if (slot < 0 || slot >= top.getSize()) return;
        if (!(e.getWhoClicked() instanceof Player p)) return;

        if (holder instanceof KitMenu menu) {
            clickKitMenu(p, menu, slot, e.getClick());
        } else if (holder instanceof KitPreviewMenu preview && slot == KitPreviewMenu.BACK_SLOT) {
            nextTick(() -> new KitMenu(kitManager, p, preview.getPreviousPage()).open());
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (isMenu(e.getView().getTopInventory().getHolder())) e.setCancelled(true);
    }

    private void clickKitMenu(Player p, KitMenu menu, int slot, ClickType click) {
        if (slot == KitMenu.PREVIOUS_SLOT) {
            menu.previousPage();
            return;
        }
        if (slot == KitMenu.NEXT_SLOT) {
            menu.nextPage();
            return;
        }

        Kit kit = menu.getKit(slot);
        if (kit == null) return;

        if (click == ClickType.LEFT) {
            if (!kit.canUse(p)) return;
            kitManager.giveKit(p, kit);
            nextTick(p::closeInventory);
        } else if (click == ClickType.RIGHT) {
            nextTick(() -> new KitPreviewMenu(kit, menu.getPage()).open(p));
        }
    }

    private boolean isMenu(InventoryHolder holder) {
        return holder instanceof KitMenu || holder instanceof KitPreviewMenu;
    }

    private void nextTick(Runnable action) {
        Bukkit.getScheduler().runTask(plugin, action);
    }
}