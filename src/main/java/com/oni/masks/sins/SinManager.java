package com.oni.masks.sins;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.sins.types.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public class SinManager {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PlayerDataManager playerDataManager = this.plugin.getPlayerDataManager();

    public Sin createSin(final Player player, final SinType sinType) {
        return switch (sinType) {
            case PRIDE -> new PrideSin(player);
            case WRATH -> new WrathSin(player);
            case ENVY -> new EnvySin(player);
            case GREED -> new GreedSin(player);
            case LUST -> new LustSin(player);
            case GLUTTONY -> new GluttonySin(player);
            case SLOTH -> new SlothSin(player);
            case HUBRIS -> new HubrisSin(player);
        };
    }

    public void assignSin(final Player player, final SinType sinType) {
        final PlayerData playerData = this.playerDataManager.getPlayerData(player.getUniqueId());

        if (playerData.getCurrentMask() == null) {
            player.sendMessage(Component.text("You must have a mask equipped before wielding a Sin!", NamedTextColor.RED));
            return;
        }

        if (playerData.getCurrentSin() != null) {
            playerData.getCurrentSin().removePassiveEffects();
        }

        final Sin newSin = this.createSin(player, sinType);
        playerData.setCurrentSin(newSin);
        playerData.setSinType(sinType);
        playerData.setHasSinItem(true);

        // ============================================================
        // ⭐ ADD HEARTS — HUBRIS GETS +5, OTHERS GET +2
        // ============================================================
        var attr = player.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null) {
            double currentMax = attr.getBaseValue();
            double heartsToAdd = sinType == SinType.HUBRIS ? 10.0 : 4.0; // 10 HP = 5 hearts for HUBRIS
            double newMax = currentMax + heartsToAdd;
            attr.setBaseValue(newMax);
            player.setHealth(newMax);
        }

        newSin.applyPassiveEffects();
        newSin.onEquip();

        final Component message = sinType.getAnnouncementMessage();
        player.sendMessage(message);

        this.plugin.getSoundManager().playMaskAssignSound(player);
        this.playerDataManager.savePlayerData(player.getUniqueId());
    }

    public void removeSin(final Player player) {
        final PlayerData playerData = this.playerDataManager.getPlayerData(player.getUniqueId());

        if (playerData.getCurrentSin() != null) {
            playerData.getCurrentSin().removePassiveEffects();
            playerData.setCurrentSin(null);
            playerData.setSinType(null);
            playerData.setHasSinItem(false);

            // ============================================================
            // ⭐ REMOVE HEARTS — HUBRIS LOSES +5, OTHERS LOSE +2
            //    Never drop below default 20 HP (10 hearts)
            // ============================================================
            var attr = player.getAttribute(Attribute.MAX_HEALTH);
            if (attr != null) {
                double currentMax = attr.getBaseValue();
                double heartsToRemove = playerData.getSinType() == SinType.HUBRIS ? 10.0 : 4.0;
                double newMax = Math.max(20.0, currentMax - heartsToRemove);
                attr.setBaseValue(newMax);
                player.setHealth(Math.min(player.getHealth(), newMax));
            }

            player.sendMessage(Component.text("The sin has been lifted from your soul.", NamedTextColor.GREEN));
            this.playerDataManager.savePlayerData(player.getUniqueId());
        }
    }
}
