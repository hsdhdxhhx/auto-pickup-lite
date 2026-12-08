package io.github.hsdhdxhhx.autopickup;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class AutoPickupCommand implements CommandExecutor, TabCompleter {

    private final AutoPickupLite plugin;

    public AutoPickupCommand(AutoPickupLite plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /" + label + " <toggle|reload>", NamedTextColor.YELLOW));
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "toggle" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("Only players can toggle auto-pickup.", NamedTextColor.RED));
                    return true;
                }
                if (!player.hasPermission("autopickup.use")) {
                    player.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
                    return true;
                }
                boolean enabled = plugin.toggle(player);
                if (enabled) {
                    player.sendMessage(Component.text("Auto-pickup enabled.", NamedTextColor.GREEN));
                } else {
                    player.sendMessage(Component.text("Auto-pickup disabled.", NamedTextColor.YELLOW));
                }
                return true;
            }
            case "reload" -> {
                if (!sender.hasPermission("autopickup.admin")) {
                    sender.sendMessage(Component.text("You do not have permission to reload AutoPickupLite.", NamedTextColor.RED));
                    return true;
                }
                plugin.reloadPluginConfig();
                sender.sendMessage(Component.text("AutoPickupLite configuration reloaded.", NamedTextColor.GREEN));
                return true;
            }
            default -> {
                sender.sendMessage(Component.text("Usage: /" + label + " <toggle|reload>", NamedTextColor.YELLOW));
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> completions = new ArrayList<>();
        if (sender instanceof Player && sender.hasPermission("autopickup.use") && "toggle".startsWith(prefix)) {
            completions.add("toggle");
        }
        if (sender.hasPermission("autopickup.admin") && "reload".startsWith(prefix)) {
            completions.add("reload");
        }
        return completions;
    }
}
