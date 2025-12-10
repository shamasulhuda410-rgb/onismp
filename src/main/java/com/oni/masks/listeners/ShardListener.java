package com.oni.masks.listeners;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.shards.SinShardType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public final class ShardListener implements Listener {
    
    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PlayerDataManager playerDataManager = this.plugin.getPlayerDataManager();
    
    @EventHandler
    public void onPlayerInteract(final PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        final Action action = event.getAction();
        final ItemStack item = event.getItem();
        
        // Check if right-clicking with a shard item
        if (item != null && this.plugin.getItemManager().isSinShard(item)) {
            if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
                this.handleShardApplication(player, item);
                event.setCancelled(true);
            }
        }
    }
    
    private void handleShardApplication(final Player player, final ItemStack shardItem) {
        // Get shard type from custom model data
        final int modelData = shardItem.getItemMeta().getCustomModelData();
        final SinShardType shardType = this.getSinShardTypeByModelData(modelData);
        
        if (shardType == null) {
            player.sendMessage(Component.text("Unknown shard type!", NamedTextColor.RED));
            return;
        }
        
        final PlayerData playerData = this.playerDataManager.getPlayerData(player.getUniqueId());
        
        // Check if player has a mask equipped
        if (playerData.getCurrentMask() == null) {
            player.sendMessage(Component.text("You must have a mask equipped to use a Sin Shard!", NamedTextColor.RED));
            return;
        }
        
        if (playerData.getCurrentShard() != null) {
            player.sendMessage(Component.text("You already have a Sin Shard applied!", NamedTextColor.RED));
            return;
        }
        
        this.plugin.getShardManager().applyShard(player, shardType);
        
        if (shardItem.getAmount() > 1) {
            shardItem.setAmount(shardItem.getAmount() - 1);
        } else {
            // Remove the shard item completely
            if (player.getInventory().getItemInMainHand().equals(shardItem)) {
                player.getInventory().setItemInMainHand(null);
            } else if (player.getInventory().getItemInOffHand().equals(shardItem)) {
                player.getInventory().setItemInOffHand(null);
            } else {
                player.getInventory().remove(shardItem);
            }
        }
        
        // Save data
        this.playerDataManager.savePlayerData(player.getUniqueId());
    }
    
    private SinShardType getSinShardTypeByModelData(final int modelData) {
        return switch (modelData) {
            case 2001 -> SinShardType.Lust;
            case 2002 -> SinShardType.Wrath;
            case 2003 -> SinShardType.Pride;
            case 2004 -> SinShardType.Envy;
            case 2005 -> SinShardType.Gluttony;
            case 2006 -> SinShardType.Sloth;
            case 2007 -> SinShardType.Greed;
            default -> null;
        };
    }
}
