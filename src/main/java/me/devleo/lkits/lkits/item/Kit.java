package me.devleo.lkits.lkits.item;

import me.devleo.lkits.lkits.KitManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class Kit {

    private final String name;
    private final String customName;
    private final ItemStack displayItem;
    private final int minutesDelay;
    private final List<ItemStack> items;
    private final int requiredSlots;

    public Kit(String name, String customName, ItemStack displayItem, int minutesDelay, List<ItemStack> items) {
        this.name = name;
        this.customName = customName;
        this.displayItem = displayItem;
        this.minutesDelay = minutesDelay;
        this.items = items;
        this.requiredSlots = KitManager.getRequiredSlots(this);
    }

    public String getName() {
        return name;
    }

    public String getCustomName() {
        return customName;
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    public int getMinutesDelay() {
        return minutesDelay;
    }

    public long getMillisDelay() {
        return TimeUnit.MINUTES.toMillis(minutesDelay);
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public boolean canUse(Player player) {
        return player.hasPermission("lkits.kit." + name);
    }

    public int getRequiredSlots() {
        return requiredSlots;
    }
}
