package io.github.hsdhdxhhx.autopickup;

import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;
import java.util.Map;

public final class AutoPickupListener implements Listener {

    private final AutoPickupLite plugin;

    public AutoPickupListener(AutoPickupLite plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockDropItem(BlockDropItemEvent event) {
        if (!plugin.isBlockDropsEnabled()) {
            return;
        }

        Player player = event.getPlayer();
        if (!plugin.isEnabledFor(player)) {
            return;
        }

        boolean hadLeftover = false;
        Iterator<Item> iterator = event.getItems().iterator();
        while (iterator.hasNext()) {
            Item itemEntity = iterator.next();
            ItemStack stack = itemEntity.getItemStack();
            if (stack.getType().isAir() || stack.getAmount() <= 0) {
                continue;
            }

            Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
            if (leftover.isEmpty()) {
                iterator.remove();
            } else {
                ItemStack remaining = leftover.values().iterator().next();
                itemEntity.setItemStack(remaining);
                hadLeftover = true;
            }
        }

        if (hadLeftover && plugin.isFullInventoryWarningEnabled()) {
            plugin.warnFullInventory(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.isAutoXpEnabled()) {
            return;
        }

        int exp = event.getExpToDrop();
        if (exp <= 0) {
            return;
        }

        Player player = event.getPlayer();
        if (!plugin.isEnabledFor(player)) {
            return;
        }

        event.setExpToDrop(0);
        player.giveExp(exp, true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player) {
            return;
        }

        Player killer = entity.getKiller();
        if (killer == null || !plugin.isEnabledFor(killer)) {
            return;
        }

        if (plugin.isMobDropsEnabled()) {
            boolean hadLeftover = false;
            Iterator<ItemStack> iterator = event.getDrops().iterator();
            while (iterator.hasNext()) {
                ItemStack stack = iterator.next();
                if (stack == null || stack.getType().isAir() || stack.getAmount() <= 0) {
                    continue;
                }

                Map<Integer, ItemStack> leftover = killer.getInventory().addItem(stack);
                if (leftover.isEmpty()) {
                    iterator.remove();
                } else {
                    ItemStack remaining = leftover.values().iterator().next();
                    stack.setAmount(remaining.getAmount());
                    hadLeftover = true;
                }
            }

            if (hadLeftover && plugin.isFullInventoryWarningEnabled()) {
                plugin.warnFullInventory(killer);
            }
        }

        if (plugin.isAutoXpEnabled()) {
            int exp = event.getDroppedExp();
            if (exp > 0) {
                event.setDroppedExp(0);
                killer.giveExp(exp, true);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.clearWarningCooldown(event.getPlayer().getUniqueId());
    }
}
