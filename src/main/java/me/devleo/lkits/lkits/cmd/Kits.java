package me.devleo.lkits.lkits.cmd;

import me.devleo.lkits.lkits.KitManager;
import me.devleo.lkits.lkits.gui.KitMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class Kits implements CommandExecutor {

    private final JavaPlugin plugin;
    private final KitManager kitManager;

    public Kits(JavaPlugin plugin, KitManager kitManager) {
        this.plugin = plugin;
        this.kitManager = kitManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("kits")) {
            if (args.length == 0) {
                if (!(sender instanceof Player p)) {
                    return false;
                }
                new KitMenu(kitManager, p, 0).open();
                return true;
            }
            if (args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("lkits.reload")) {
                    sender.sendMessage("§cVocê não tem permissão.");
                    return true;
                }
                plugin.reloadConfig();
                kitManager.loadKits(plugin.getConfig());
                sender.sendMessage("§a[LKits] Config recarregada com sucesso.");
                return true;
            }
        }
        return false;
    }
}
