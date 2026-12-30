package me.devleo.lkits.lkits;

import me.devleo.lkits.lkits.cmd.Kits;
import me.devleo.lkits.lkits.gui.KitMenu;
import me.devleo.lkits.lkits.listeners.MenuListener;
import me.devleo.lkits.lkits.listeners.PlayerListener;
import me.devleo.lkits.lkits.sql.KitSQL;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class LKits extends JavaPlugin {

    private Set<UUID> suspects = new HashSet<>();
    private KitSQL kitSQL;
    private KitManager kitManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            kitSQL = new KitSQL(this);
            kitSQL.loadTables();
        } catch (Exception e) {
            getServer().getConsoleSender().sendMessage("§c[LKits] Não foi possível conectar ao banco de dados");
            getServer().getConsoleSender().sendMessage("§c[LKits] " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        kitManager = new KitManager(kitSQL);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(kitManager, kitSQL), this);
        Bukkit.getPluginManager().registerEvents(new MenuListener(this, kitManager), this);
        getCommand("kits").setExecutor(new Kits(this, kitManager));
        kitManager.loadKits(getConfig());
        getServer().getConsoleSender().sendMessage("§a[LKits] Plugin ativado!");

        Bukkit.getScheduler().runTaskTimer(this, this::clearCache, 600 * 20L, 600 * 20L);
        Bukkit.getScheduler().runTaskTimer(this, this::updateMenus, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (kitSQL != null) kitSQL.close();
        getServer().getConsoleSender().sendMessage("§c[LKits] Plugin desativado!");
    }

    private void clearCache() {
        Set<UUID> offlines = new HashSet<>();
        for (UUID uuid : kitManager.delays.keySet()) {
            if (Bukkit.getPlayer(uuid) != null) continue;

            if (suspects.contains(uuid))
                kitManager.delays.remove(uuid);
            else
                offlines.add(uuid);
        }
        suspects = offlines;
    }

    private void updateMenus() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getOpenInventory().getTopInventory().getHolder() instanceof KitMenu menu) {
                menu.updateIcons();
            }
        }
    }
}
