package me.devleo.lkits.lkits;

import me.devleo.lkits.lkits.item.Kit;
import me.devleo.lkits.lkits.sql.KitSQL;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class KitManager {

    public final Map<UUID, Map<String, Long>> delays = new ConcurrentHashMap<>();
    private Map<String, Kit> kits = new LinkedHashMap<>();
    private final KitSQL kitSQL;

    public KitManager(KitSQL kitSQL) {
        this.kitSQL = kitSQL;
    }

    public void loadKits(FileConfiguration config) {
        Map<String, Kit> loaded = new LinkedHashMap<>();

        ConfigurationSection kitsSection = config.getConfigurationSection("Kits");
        if (kitsSection == null) {
            warn("Seção 'Kits' não encontrada na config.yml");
            kits = loaded;
            return;
        }

        for (String key : kitsSection.getKeys(false)) {
            ConfigurationSection section = kitsSection.getConfigurationSection(key);
            if (section == null) {
                warn("Kit '" + key + "' ignorado: precisa ser uma seção com delay e items");
                continue;
            }

            List<ItemStack> items = new ArrayList<>();
            for (Map<?, ?> data : section.getMapList("items")) {
                ItemStack item = loadItem(key, data);
                if (item != null) items.add(item);
            }
            if (items.isEmpty()) {
                warn("Kit '" + key + "' ignorado: nenhum item válido");
                continue;
            }

            String materialName = String.valueOf(section.getString("display_item", key));
            Material material = Material.matchMaterial(materialName);
            if (material == null || material.isAir() || !material.isItem()) {
                material = Material.STONE;
                warn("Kit '" + key + "' está com display_item inválido");
            }
            ItemStack displayItem = new ItemStack(material);

            String name = key.toLowerCase(Locale.ROOT);

            Kit kit = new Kit(
                    name,
                    color(section.getString("custom_name", key)),
                    displayItem,
                    Math.max(0, section.getInt("delay")),
                    items
            );
            loaded.put(name, kit);
        }

        kits = loaded;
    }

    private ItemStack loadItem(String kitName, Map<?, ?> data) {
        String materialName = String.valueOf(data.get("material"));
        Material material = Material.matchMaterial(materialName);
        if (material == null || material.isAir() || !material.isItem()) {
            warn("Kit '" + kitName + "': material inválido '" + materialName + "'");
            return null;
        }

        int quantity = data.get("quantity") instanceof Number n ? Math.max(1, n.intValue()) : 1;
        ItemStack item = new ItemStack(material, quantity);

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        if (data.get("name") != null) {
            meta.setDisplayName(color(data.get("name")));
        }

        if (data.get("lore") instanceof List<?> lines) {
            List<String> lore = new ArrayList<>();
            for (Object line : lines) lore.add(line == null ? "" : color(line));
            meta.setLore(lore);
        }

        // Formato: enchantments: { sharpness: 1, unbreaking: 3 }
        if (data.get("enchantments") instanceof Map<?, ?> enchantments) {
            for (Map.Entry<?, ?> entry : enchantments.entrySet()) {
                NamespacedKey id = NamespacedKey.fromString(String.valueOf(entry.getKey()).toLowerCase(Locale.ROOT));
                Enchantment enchantment = id == null ? null : Registry.ENCHANTMENT.get(id);
                if (enchantment == null || !(entry.getValue() instanceof Number level)) {
                    warn("Kit '" + kitName + "': encantamento inválido '" + entry.getKey() + "'");
                    continue;
                }
                meta.addEnchant(enchantment, level.intValue(), true);
            }
        }

        item.setItemMeta(meta);
        return item;
    }

    private static String color(Object text) {
        return ChatColor.translateAlternateColorCodes('&', String.valueOf(text));
    }

    private static void warn(String message) {
        Bukkit.getConsoleSender().sendMessage("§c[LKits] " + message);
    }

    public List<Kit> getKits() {
        return List.copyOf(kits.values());
    }

    public long getCooldown(UUID user, Kit kit) {
        Map<String, Long> userDelays = delays.get(user);
        if (userDelays == null) return -1;

        Long lastUse = userDelays.get(kit.getName());
        if (lastUse == null) return 0;
        return Math.max(0, lastUse + kit.getMillisDelay() - System.currentTimeMillis());
    }

    public static int getRequiredSlots(Kit kit) {
        Map<ItemStack, Integer> totals = new LinkedHashMap<>();
        for (ItemStack item : kit.getItems()) {
            ItemStack key = item.clone();
            key.setAmount(1);
            totals.merge(key, item.getAmount(), Integer::sum);
        }

        int required = 0;
        for (Map.Entry<ItemStack, Integer> entry : totals.entrySet()) {
            ItemStack item = entry.getKey();
            int max = item.getMaxStackSize();
            int remaining = entry.getValue();

            if (remaining > 0) required += (remaining + max - 1) / max;
        }
        return required;
    }

    private boolean hasSpace(Player p, Kit kit) {
        Inventory copy = Bukkit.createInventory(null, 36);
        ItemStack[] contents = p.getInventory().getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] != null) copy.setItem(i, contents[i].clone());
        }
        for (ItemStack item : kit.getItems()) {
            if (!copy.addItem(item.clone()).isEmpty()) return false;
        }
        return true;
    }

    public static String formatTime(long millis) {
        long seconds = (millis + 999) / 1000; // arredonda para cima
        long days = seconds / 86400;
        long hours = seconds % 86400 / 3600;
        long minutes = seconds % 3600 / 60;
        seconds %= 60;

        StringBuilder text = new StringBuilder();
        if (days > 0) text.append(days).append("d ");
        if (hours > 0) text.append(hours).append("h ");
        if (minutes > 0) text.append(minutes).append("m ");
        if (seconds > 0) text.append(seconds).append("s");
        return text.toString().trim();
    }

    public static String formatMinutes(long totalMinutes) {
        if (totalMinutes <= 0) return "sem espera";

        long days = totalMinutes / 1440;
        long hours = totalMinutes % 1440 / 60;
        long minutes = totalMinutes % 60;

        List<String> parts = new ArrayList<>();
        if (days > 0) parts.add(days + (days == 1 ? " dia" : " dias"));
        if (hours > 0) parts.add(hours + (hours == 1 ? " hora" : " horas"));
        if (minutes > 0) parts.add(minutes + (minutes == 1 ? " minuto" : " minutos"));

        if (parts.size() == 1) return parts.getFirst();
        String last = parts.removeLast();
        return String.join(", ", parts) + " e " + last;
    }

    public void giveKit(Player p, Kit kit) {
        long cooldown = getCooldown(p.getUniqueId(), kit);
        if (cooldown < 0) {
            p.sendMessage("§cSeus dados ainda não carregaram. Tente novamente.");
            return;
        }
        if (cooldown > 0) {
            p.sendMessage("§cVocê pode pegar novamente em " + formatTime(cooldown) + ".");
            return;
        }

        if (!hasSpace(p, kit)) {
            p.sendMessage("§cVocê não tem espaço suficiente no inventário para receber o kit");
            return;
        }
        long now = System.currentTimeMillis();
        delays.get(p.getUniqueId()).put(kit.getName(), now);
        kitSQL.saveCooldown(p.getUniqueId(), kit.getName(), now);

        for (ItemStack item : kit.getItems()) {
            p.getInventory().addItem(item.clone());
        }
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.0F);
        p.sendMessage("§aKit " + kit.getCustomName() + " §aentregue com sucesso!");
    }
}
