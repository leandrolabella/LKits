package me.devleo.lkits.lkits.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class KitSQL {

    private final HikariDataSource dataSource;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public KitSQL(JavaPlugin plugin) {
        HikariConfig hikari = new HikariConfig();
        var type = plugin.getConfig().getString("Config.sql.type", "sqlite");
        if (type.equalsIgnoreCase("mysql")) {

            var host = plugin.getConfig().getString("Config.sql.host");
            var porta = plugin.getConfig().getString("Config.sql.porta");
            var database = plugin.getConfig().getString("Config.sql.database");
            var user = plugin.getConfig().getString("Config.sql.user");
            var pass = plugin.getConfig().getString("Config.sql.pass");


            hikari.setDriverClassName("com.mysql.cj.jdbc.Driver");
            hikari.setJdbcUrl("jdbc:mysql://" + host + ":" + porta + "/" + database);
            hikari.setUsername(user);
            hikari.setPassword(pass);
            hikari.setMaximumPoolSize(5);
        } else if (type.equalsIgnoreCase("sqlite")) {
            hikari.setDriverClassName("org.sqlite.JDBC");
            hikari.setJdbcUrl("jdbc:sqlite:" + new File(plugin.getDataFolder(), "kits.db"));
            hikari.setMaximumPoolSize(1);
        } else {
            throw new IllegalArgumentException("Tipo de banco inválido: " + type);
        }
        dataSource = new HikariDataSource(hikari);
    }

    public void loadTables() throws SQLException {
        try (Connection c = dataSource.getConnection();
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS kit_cooldowns ("
                    + "uuid VARCHAR(36) NOT NULL, "
                    + "kit VARCHAR(64) NOT NULL, "
                    + "get_date BIGINT NOT NULL, "
                    + "PRIMARY KEY(uuid, kit))");
        }
    }

    public Map<String, Long> loadCooldowns(UUID uuid) throws SQLException {
        Map<String, Long> cooldowns = new HashMap<>();
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT kit, get_date FROM kit_cooldowns WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cooldowns.put(rs.getString("kit"), rs.getLong("get_date"));
                }
            }
        }
        return cooldowns;
    }

    public void saveCooldown(UUID uuid, String kit, long date) {
        executor.execute(() -> {
            try (Connection c = dataSource.getConnection();
                 PreparedStatement ps = c.prepareStatement("REPLACE INTO kit_cooldowns (uuid, kit, get_date) VALUES (?, ?, ?)")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, kit);
                ps.setLong(3, date);
                ps.executeUpdate();
            } catch (SQLException e) {
                Bukkit.getServer().getConsoleSender().sendMessage("§c[LKits] Não foi possível salvar o kit " + kit + " de " + uuid);
                Bukkit.getServer().getConsoleSender().sendMessage("§c[LKits] " + e.getMessage());
            }
        });
    }

    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                Bukkit.getServer().getConsoleSender().sendMessage("§e[LKits] Algumas gravações não terminaram a tempo");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        dataSource.close();
    }
}
