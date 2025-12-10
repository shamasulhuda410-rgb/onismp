package com.oni.masks.commands;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.masks.MaskType;
import com.oni.masks.player.PlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * /kamo - Summons Kamo (sixth Forbidden Shadow)
 * Only players with Forbidden Shadows mask can use this
 */
public final class KamoCommand implements CommandExecutor {
    
    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    
    @Override
    public boolean onCommand(@NotNull final CommandSender sender, @NotNull final Command command,
                            @NotNull final String label, @NotNull final String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can summon Kamo!", NamedTextColor.RED));
            return true;
        }
        
        final PlayerData playerData = this.plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());
        
        // Check if player has Forbidden Shadows mask
        if (playerData.getMaskType() != MaskType.FORBIDDEN_SHADOWS) {
            player.sendMessage(Component.text("You must be wearing the Forbidden Shadows mask to call Kamo.", NamedTextColor.RED));
            return true;
        }
        
        // Summon Kamo
        this.plugin.getEventManager().getMobProgressionManager().summonKamo(player);
        
        return true;
    }
}
