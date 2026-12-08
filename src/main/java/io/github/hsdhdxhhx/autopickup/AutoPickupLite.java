package io.github.hsdhdxhhx.autopickup;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AutoPickupLite extends JavaPlugin {

    private static final long WARNING_COOLDOWN_MS = 3000L;

    private final Map<UUID, Boolean> playerStates = new HashMap<>();
    private final Map<UUID, Long> warningCooldowns = new HashMap<>();
    private final Set<String> disabledWorlds = new HashSet<>();

    private boolean enabledByDefault;
    private boolean blockDrops;
    private boolean mobDrops;
    private boolean autoXp;
    private boolean fullInventoryWarning;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadPluginConfig();

        getServer().getPluginManager().registerEvents(new AutoPickupListener(this), this);

        PluginCommand command = getCommand("autopickup");
        if (command != null) {
            AutoPickupCommand executor = new AutoPickupCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    @Override
    public void onDisable() {
        playerStates.clear();
        warningCooldowns.clear();
    }

    public void reloadPluginConfig() {
        reloadConfig();
        FileConfiguration config = getConfig();
        enabledByDefault = config.getBoolean("enabled-by-default", true);
        blockDrops = config.getBoolean("block-drops", true);
        mobDrops = config.getBoolean("mob-drops", true);
        autoXp = config.getBoolean("auto-xp", true);
        fullInventoryWarning = config.getBoolean("full-inventory-warning", true);

        disabledWorlds.clear();
        for (String world : config.getStringList("disabled-worlds")) {
            if (world != null && !world.isBlank()) {
                disabledWorlds.add(world.toLowerCase(Locale.ROOT));
            }
        }
    }

    public boolean isEnabledFor(Player player) {
        if (!player.hasPermission("autopickup.use")) {
            return false;
        }
        if (isWorldDisabled(player.getWorld().getName())) {
            return false;
        }
        return isToggledOn(player);
    }

    public boolean isToggledOn(Player player) {
        return playerStates.getOrDefault(player.getUniqueId(), enabledByDefault);
    }

    public boolean toggle(Player player) {
        boolean nextState = !isToggledOn(player);
        playerStates.put(player.getUniqueId(), nextState);
        return nextState;
    }

    public boolean isBlockDropsEnabled() {
        return blockDrops;
    }

    public boolean isMobDropsEnabled() {
        return mobDrops;
    }

    public boolean isAutoXpEnabled() {
        return autoXp;
    }

    public boolean isFullInventoryWarningEnabled() {
        return fullInventoryWarning;
    }

    public boolean isWorldDisabled(String worldName) {
        return disabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    public void warnFullInventory(Player player) {
        long now = System.currentTimeMillis();
        UUID id = player.getUniqueId();
        Long last = warningCooldowns.get(id);
        if (last != null && (now - last) < WARNING_COOLDOWN_MS) {
            return;
        }
        warningCooldowns.put(id, now);
        player.sendActionBar(Component.text("Inventory full: remaining items dropped on the ground.", NamedTextColor.RED));
    }

    public void clearWarningCooldown(UUID playerId) {
        warningCooldowns.remove(playerId);
    }
}
