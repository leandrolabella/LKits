package me.devleo.lkits.lkits.listeners;

import me.devleo.lkits.lkits.KitManager;
import me.devleo.lkits.lkits.sql.KitSQL;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent;

import java.sql.SQLException;

public class PlayerListener implements Listener {

    private final KitManager kitManager;
    private final KitSQL kitSQL;

    public PlayerListener(KitManager kitManager, KitSQL kitSQL) {
        this.kitManager = kitManager;
        this.kitSQL = kitSQL;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void loadKitsLogin(AsyncPlayerPreLoginEvent e) {
        if (e.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;

        try {
            kitManager.delays.put(e.getUniqueId(), kitSQL.loadCooldowns(e.getUniqueId()));
        } catch (SQLException ex) {
            Bukkit.getServer().getConsoleSender().sendMessage("§c[LKits] Não foi possível carregar os cooldowns de " + e.getName());
            Bukkit.getServer().getConsoleSender().sendMessage("§c[LKits] " + ex.getMessage());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void checkLogin(PlayerLoginEvent e) {
        if (e.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            kitManager.delays.remove(e.getPlayer().getUniqueId());
        }
    }
}
