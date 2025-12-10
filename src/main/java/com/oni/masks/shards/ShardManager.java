package com.oni.masks.shards;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.shards.types.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public final class ShardManager {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PlayerDataManager playerDataManager = this.plugin.getPlayerDataManager();

    // ---------------------------
    // Create shard instance
    // ---------------------------
    public SinShard createShard(final Player player, final SinShardType type) {
        return switch (type) {
            case Lust -> new LustShard(player);
            case Wrath -> new WrathShard(player);
            case Pride -> new PrideShard(player);
            case Envy -> new EnvyShard(player);
            case Gluttony -> new GluttonyShard(player);
            case Sloth -> new SlothShard(player);
            case Greed -> new GreedShard(player);
        };
    }

    // ---------------------------
    // APPLY SHARD
    // ---------------------------
    public void applyShard(final Player player, final SinShardType shardType) {
        final PlayerData playerData = this.playerDataManager.getPlayerData(player.getUniqueId());

        // Check if player already has a shard applied
        if (playerData.getCurrentShard() != null) {
            player.sendMessage(Component.text("You already have a Sin Shard applied!", NamedTextColor.RED));
            return;
        }

        // Check if player has a mask equipped
        if (playerData.getCurrentMask() == null) {
            player.sendMessage(Component.text("You don't have a mask equipped!", NamedTextColor.RED));
            return;
        }

        // Create shard instance
        final SinShard shard = this.createShard(player, shardType);

        // Store shard in PlayerData
        playerData.setCurrentShard(shard);
        playerData.setShardType(shardType);

        // Apply shard effects (passives, particles)
        shard.onEquip();
        shard.playParticles();

        // Play sound
        this.plugin.getSoundManager().playMaskAssignSound(player);

        // Update action bar
        this.plugin.getActionBarManager().refresh(player);

        // Save player data
        this.playerDataManager.savePlayerData(player.getUniqueId());
    }

    // ---------------------------
    // REMOVE SHARD
    // ---------------------------
    public void removeShard(final Player player) {
        final PlayerData playerData = this.playerDataManager.getPlayerData(player.getUniqueId());

        if (playerData.getCurrentShard() == null) {
            player.sendMessage(Component.text("No Sin Shard is currently applied.", NamedTextColor.RED));
            return;
        }

        // Remove shard effects
        playerData.getCurrentShard().onUnequip();

        // Clear shard from PlayerData
        playerData.setCurrentShard(null);
        playerData.setShardType(null);

        player.sendMessage(Component.text("Your mask has been purified. Sin Shard removed.", NamedTextColor.GREEN));

        // Update action bar
        this.plugin.getActionBarManager().refresh(player);

        // Save player data
        this.playerDataManager.savePlayerData(player.getUniqueId());
    }
}
