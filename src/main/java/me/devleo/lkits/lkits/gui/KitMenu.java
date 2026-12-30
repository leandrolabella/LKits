package me.devleo.lkits.lkits.gui;

import me.devleo.lkits.lkits.KitManager;
import me.devleo.lkits.lkits.item.Kit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class KitMenu implements InventoryHolder {

    private static final int[] SMALL_SLOTS = {10, 11, 12, 13, 14, 15, 16};

    private static final int[] LARGE_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };
    public static final int PREVIOUS_SLOT = 45;
    public static final int NEXT_SLOT = 53;

    private final KitManager kitManager;
    private final Player player;
    private final List<Kit> kits;
    private final Inventory inventory;
    private int page;
    private final int[] slots;

    public KitMenu(KitManager kitManager, Player player, int page) {
        this.kitManager = kitManager;
        this.player = player;
        this.kits = kitManager.getKits();

        boolean small = kits.size() <= SMALL_SLOTS.length;
        this.slots = small ? SMALL_SLOTS : LARGE_SLOTS;
        this.inventory = Bukkit.createInventory(this, small ? 45 : 54, "Kits");

        this.page = Math.clamp(page, 0, getPages() - 1);
        render();
    }

    public void open() {
        player.openInventory(inventory);
    }

    public void render() {
        inventory.clear();
        updateIcons();

        if (page > 0) inventory.setItem(PREVIOUS_SLOT, button(Material.ARROW, "§ePágina anterior"));
        if (page < getPages() - 1) inventory.setItem(NEXT_SLOT, button(Material.ARROW, "§ePróxima página"));
        int pageSlot = inventory.getSize() - 5;
        inventory.setItem(pageSlot, button(Material.PAPER, "§7Página " + (page + 1) + "/" + getPages()));
    }

    public void updateIcons() {
        int start = page * slots.length;
        for (int i = 0; i < slots.length && start + i < kits.size(); i++) {
            inventory.setItem(slots[i], createIcon(kits.get(start + i)));
        }
    }

    public void previousPage() {
        if (page == 0) return;
        page--;
        render();
    }

    public void nextPage() {
        if (page >= getPages() - 1) return;
        page++;
        render();
    }

    public Kit getKit(int slot) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != slot) continue;
            int index = page * slots.length + i;
            return index < kits.size() ? kits.get(index) : null;
        }
        return null;
    }

    public int getPage() {
        return page;
    }

    private int getPages() {
        return Math.max(1, (kits.size() + slots.length - 1) / slots.length);
    }

    private ItemStack createIcon(Kit kit) {
        ItemStack icon = kit.getDisplayItem().clone();
        ItemMeta meta = icon.getItemMeta();
        if (meta == null) return icon;

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("§7Cooldown: §a" + KitManager.formatMinutes(kit.getMinutesDelay()));
        int required = kit.getRequiredSlots();
        lore.add("§7Espaço necessário: §a" + required + (required == 1 ? " slot" : " slots"));
        lore.add("");
        lore.add(getStatus(kit));
        lore.add("");
        lore.add("§eClique direito para ver os itens");

        meta.setDisplayName(kit.getCustomName());
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ARMOR_TRIM);
        icon.setItemMeta(meta);
        return icon;
    }

    private String getStatus(Kit kit) {
        if (!kit.canUse(player)) return "§cVocê não tem acesso a este kit.";

        long cooldown = kitManager.getCooldown(player.getUniqueId(), kit);
        if (cooldown < 0) return "§7Carregando seus dados...";
        if (cooldown > 0) return "§7Você pode pegar novamente em §a" + KitManager.formatTime(cooldown);
        return "§aDisponível agora!";
    }

    static ItemStack button(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}