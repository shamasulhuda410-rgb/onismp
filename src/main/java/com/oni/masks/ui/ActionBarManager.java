package com.oni.masks.ui;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.masks.Mask;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.masks.MaskType;
import com.oni.masks.sins.Sin;
import com.oni.masks.sins.SinType;
import com.oni.masks.shards.SinShardType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ActionBarManager {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PlayerDataManager playerDataManager = this.plugin.getPlayerDataManager();
    private BukkitRunnable actionBarTask;

    public ActionBarManager() {
        this.startActionBarUpdates();
    }

    private void startActionBarUpdates() {
        this.actionBarTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    updatePlayerActionBar(player);
                }
            }
        };
        this.actionBarTask.runTaskTimer(this.plugin, 0L, 1L);
    }

    private void updatePlayerActionBar(Player player) {
        PlayerData data = this.playerDataManager.getPlayerData(player.getUniqueId());
        Mask mask = data.getCurrentMask();
        Sin sin = data.getCurrentSin();
        SinShardType shard = data.getShardType();

        if (mask == null) return;

        // EVENT MASKS — DO NOT TOUCH
        if (data.getMaskType().isEventMask()) {
            player.sendActionBar(buildEventActionBarMessage(player, data));
            return;
        }

        // NORMAL + SIN (no bars)
        if (data.isHasSinItem() && sin != null) {
            player.sendActionBar(buildMaskWithSinActionBarMessage(mask, sin, data, shard));
            return;
        }

        // NORMAL only (no bars)
        player.sendActionBar(buildActionBarMessage(mask, data, shard));
    }

    // =====================================================================
    // MASK + SIN (NORMAL) — NUMERIC COOLDOWNS ONLY
    // =====================================================================
    private Component buildMaskWithSinActionBarMessage(Mask mask, Sin sin, PlayerData data, SinShardType shard) {
        Component msg = Component.empty();

        // TIER
        int tier = data.getTierLevel();
        for (int i = 0; i < 2; i++) {
            msg = msg.append(Component.text(i < tier ? "★" : "☆",
                    i < tier ? NamedTextColor.GOLD : NamedTextColor.GRAY));
        }
        msg = msg.append(Component.text(" │ ", NamedTextColor.DARK_GRAY));

        // SHARD
        if (shard != null) {
            msg = msg.append(Component.text("Shattered ", shard.getColor()))
                     .append(Component.text(shard.name(), shard.getColor()))
                     .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));
        }

        // MASK ICON ONLY
        MaskType type = mask.getMaskType();
        msg = msg.append(Component.text(type.getActionBarIcon(), type.getColor()))
                 .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));

        // ABILITIES A1 + A2 (NUMERIC)
        var abilities = mask.getAbilities();
        for (int i = 0; i < Math.min(2, abilities.size()); i++) {

            long cd = data.getRemainingCooldown(abilities.get(i).getName());
            boolean cooling = cd > 0;
            long sec = cooling ? Math.max(1L, (cd + 999) / 1000) : 0;

            msg = msg.append(Component.text("A" + (i + 1) + ": ", NamedTextColor.GRAY))
                     .append(Component.text(
                             cooling ? sec + "s" : "READY",
                             cooling ? NamedTextColor.YELLOW : NamedTextColor.GREEN))
                     .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));
        }

        // SIN ICON + A3
        SinType sinType = sin.getSinType();
        msg = msg.append(Component.text(sinType.getActionBarIcon(), sinType.getColor()))
                 .append(Component.text(" ", NamedTextColor.GRAY));

        long scd = sin.getAbilities().isEmpty()
                ? 0
                : data.getRemainingCooldown(sin.getAbilities().get(0).getName());

        if (scd > 0) {
            long s = Math.max(1L, (scd + 999) / 1000);
            msg = msg.append(Component.text("A3: ", NamedTextColor.GRAY))
                     .append(Component.text(s + "s", NamedTextColor.YELLOW));
        } else {
            msg = msg.append(Component.text("A3: READY", NamedTextColor.GREEN));
        }

        return msg;
    }

    // =====================================================================
    // MASK ONLY (NO SIN) — NUMERIC COOLDOWNS ONLY
    // =====================================================================
    private Component buildActionBarMessage(Mask mask, PlayerData data, SinShardType shard) {
        Component msg = Component.empty();

        // TIER
        int tier = data.getTierLevel();
        for (int i = 0; i < 2; i++) {
            msg = msg.append(Component.text(i < tier ? "★" : "☆",
                    i < tier ? NamedTextColor.GOLD : NamedTextColor.GRAY));
        }
        msg = msg.append(Component.text(" │ ", NamedTextColor.DARK_GRAY));

        // SHARD
        if (shard != null) {
            msg = msg.append(Component.text("Shattered ", shard.getColor()))
                     .append(Component.text(shard.name(), shard.getColor()))
                     .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));
        }

        // MASK ICON
        MaskType type = mask.getMaskType();
        msg = msg.append(Component.text(type.getActionBarIcon(), type.getColor()))
                 .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));

        // A1 + A2 NUMERIC
        var abilities = mask.getAbilities();
        for (int i = 0; i < Math.min(2, abilities.size()); i++) {
            long cd = data.getRemainingCooldown(abilities.get(i).getName());
            boolean cooling = cd > 0;
            long sec = cooling ? Math.max(1L, (cd + 999) / 1000) : 0;

            msg = msg.append(Component.text("A" + (i + 1) + ": ", NamedTextColor.GRAY))
                     .append(Component.text(
                             cooling ? sec + "s" : "READY",
                             cooling ? NamedTextColor.YELLOW : NamedTextColor.GREEN));

            if (i < abilities.size() - 1)
                msg = msg.append(Component.text(" │ ", NamedTextColor.DARK_GRAY));
        }

        return msg;
    }

    // =====================================================================
    // EVENT MASKS — DO NOT TOUCH (BARS STAY)
    // =====================================================================
    private Component buildEventActionBarMessage(Player player, PlayerData data) {
        Component message = Component.empty();

        MaskType maskType = data.getMaskType();
        SinShardType shardType = data.getShardType();
        var abilities = data.getCurrentMask().getAbilities();

        if (shardType != null) {
            message = message.append(Component.text("🔱 Shattered ", shardType.getColor()))
                    .append(Component.text(shardType.name(), shardType.getColor()))
                    .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));
        }

        message = message.append(Component.text(maskType.getActionBarIcon() + " ", maskType.getColor()))
                .append(Component.text(maskType.getDisplayName(), maskType.getColor()))
                .append(Component.text(" │ ", NamedTextColor.DARK_GRAY));

        // ROOTED SOUL — untouched
        if (maskType == MaskType.ROOTED_SOUL) {
            for (int i = 0; i < abilities.size(); i++) {
                var ability = abilities.get(i);
                long cd = data.getRemainingCooldown(ability.getName());

                if (cd > 0) {
                    double sec = cd / 1000.0;
                    String bar = createCooldownBar(sec, ability.getDefaultCooldownSeconds());
                    message = message.append(Component.text("A" + (i + 1) + " ", NamedTextColor.GRAY))
                            .append(Component.text(bar + " ", NamedTextColor.YELLOW))
                            .append(Component.text(String.format("%.1fs", sec), NamedTextColor.YELLOW));
                } else {
                    message = message.append(Component.text("A" + (i + 1) + " ", NamedTextColor.GRAY))
                            .append(Component.text("● ", NamedTextColor.GREEN))
                            .append(Component.text("READY", NamedTextColor.GREEN));
                }

                if (i < abilities.size() - 1)
                    message = message.append(Component.text(" || ", NamedTextColor.DARK_GRAY));
            }

            return message;
        }

        // OTHER event masks — untouched
        for (int i = 0; i < abilities.size(); i++) {
            if (i > 0)
                message = message.append(Component.text(" || ", NamedTextColor.DARK_GRAY));

            var ability = abilities.get(i);
            long cd = data.getRemainingCooldown(ability.getName());

            if (cd > 0) {
                double sec = cd / 1000.0;
                String bar = createCooldownBar(sec, ability.getDefaultCooldownSeconds());
                message = message.append(Component.text("A" + (i + 1) + " ", NamedTextColor.GRAY))
                        .append(Component.text(bar + " ", NamedTextColor.YELLOW))
                        .append(Component.text(String.format("%.1fs", sec), NamedTextColor.YELLOW));
            } else {
                message = message.append(Component.text("A" + (i + 1) + " ", NamedTextColor.GRAY))
                        .append(Component.text("● ", NamedTextColor.GREEN))
                        .append(Component.text("READY", NamedTextColor.GREEN));
            }
        }

        return message;
    }

    private String createCooldownBar(double remainingSeconds, int maxSeconds) {
        final double progress = 1.0 - (remainingSeconds / maxSeconds);
        final int segments = 8;
        final int filled = (int) (progress * segments);

        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < segments; i++)
            bar.append(i < filled ? "█" : "░");
        return bar.toString();
    }

    public void shutdown() {
        if (this.actionBarTask != null) this.actionBarTask.cancel();
    }

    public void refresh(Player player) {
        updatePlayerActionBar(player);
    }
}
