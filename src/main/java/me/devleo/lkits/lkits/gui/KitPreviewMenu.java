package me.devleo.lkits.lkits.gui;

import me.devleo.lkits.lkits.item.Kit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class KitPreviewMenu implements InventoryHolder {

    public static final int BACK_SLOT = 49;

    private final int previousPage;
    private final Inventory inventory;

    public KitPreviewMenu(Kit kit, int previousPage) {
        this.previousPage = previousPage;
        this.inventory = Bukkit.createInventory(this, 54, "Itens: " + kit.getCustomName());

        List<ItemStack> items = kit.getItems();
        for (int i = 0; i < items.size() && i < 45; i++) {
            ItemStack item = items.get(i).clone();
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                item.setItemMeta(meta);
            }
            inventory.setItem(i, item);
        }
        inventory.setItem(BACK_SLOT, KitMenu.button(Material.ARROW, "§aVoltar"));
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    public int getPreviousPage() {
        return previousPage;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}