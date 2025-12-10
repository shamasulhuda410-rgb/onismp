package com.oni.masks.commands;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.items.ItemManager;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.shards.SinShardType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class ShardCommand implements CommandExecutor, TabCompleter {
    
    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final ItemManager itemManager = this.plugin.getItemManager();
    private final PlayerDataManager playerDataManager = this.plugin.getPlayerDataManager();
    
    @Override
    public boolean onCommand(@NotNull final CommandSender sender, @NotNull final Command command,
                            @NotNull final String label, @NotNull final String[] args) {
        
        if (args.length < 1) {
            this.sendUsage(sender);
            return true;
        }
        
        final String subCommand = args[0].toLowerCase();
        
        return switch (subCommand) {
            case "give" -> this.handleGive(sender, args);
            case "remove" -> this.handleRemove(sender, args);
            case "withdraw" -> this.handleWithdraw(sender);
            default -> {
                this.sendUsage(sender);
                yield true;
            }
        };
    }
    
    private boolean handleGive(final CommandSender sender, final String[] args) {
        if (!sender.hasPermission("oni.admin")) {
            sender.sendMessage(Component.text("You don't have permission!", NamedTextColor.RED));
            return true;
        }
        
        if (args.length < 3) {
            sender.sendMessage(Component.text("Usage: /shard give <player> <shard>", NamedTextColor.RED));
            sender.sendMessage(Component.text("Available shards: lust, wrath, pride, envy, gluttony, sloth, greed", NamedTextColor.GRAY));
            return true;
        }
        
        final Player targetPlayer = this.plugin.getServer().getPlayer(args[1]);
        if (targetPlayer == null) {
            sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED));
            return true;
        }
        
        final String shardName = args[2].toLowerCase();
        final SinShardType shardType = this.parseShardType(shardName);
        
        if (shardType == null) {
            sender.sendMessage(Component.text("Invalid shard type! Available: lust, wrath, pride, envy, gluttony, sloth, greed", NamedTextColor.RED));
            return true;
        }
        
        // Give shard item to player
        final var shardItem = this.itemManager.createSinShard(shardType);
        targetPlayer.getInventory().addItem(shardItem);
        
        sender.sendMessage(Component.text("Given ").append(Component.text(shardType.getDisplayName()))
                .append(Component.text(" shard to " + targetPlayer.getName(), NamedTextColor.GREEN)));
        targetPlayer.sendMessage(Component.text("You received a ").append(Component.text(shardType.getDisplayName()))
                .append(Component.text("!", NamedTextColor.GREEN)));
        
        return true;
    }
    
    private boolean handleRemove(final CommandSender sender, final String[] args) {
        if (!sender.hasPermission("oni.admin")) {
            sender.sendMessage(Component.text("You don't have permission!", NamedTextColor.RED));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /shard remove <player>", NamedTextColor.RED));
            return true;
        }
        
        final Player targetPlayer = this.plugin.getServer().getPlayer(args[1]);
        if (targetPlayer == null) {
            sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED));
            return true;
        }
        
        final PlayerData playerData = this.playerDataManager.getPlayerData(targetPlayer.getUniqueId());
        
        if (playerData.getCurrentShard() == null) {
            sender.sendMessage(Component.text(targetPlayer.getName() + " has no shard applied!", NamedTextColor.YELLOW));
            return true;
        }
        
        // Remove shard from player
        this.plugin.getShardManager().removeShard(targetPlayer);
        
        sender.sendMessage(Component.text("Removed shard from " + targetPlayer.getName(), NamedTextColor.GREEN));
        
        return true;
    }
    
    private boolean handleWithdraw(final CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can use /shard withdraw!", NamedTextColor.RED));
            return true;
        }
        
        final Player player = (Player) sender;
        final PlayerData playerData = this.playerDataManager.getPlayerData(player.getUniqueId());
        
        if (playerData.getCurrentShard() == null) {
            player.sendMessage(Component.text("u have no shards lmao", NamedTextColor.RED));
            return true;
        }
        
        final SinShardType shardType = playerData.getShardType();
        
        // Remove shard from mask
        this.plugin.getShardManager().removeShard(player);
        
        // Return shard item to player
        final var shardItem = this.itemManager.createSinShard(shardType);
        player.getInventory().addItem(shardItem);
        
        player.sendMessage(Component.text("Shard withdrawn! Item returned to inventory.", NamedTextColor.GREEN));
        
        return true;
    }
    
    private SinShardType parseShardType(final String shardName) {
        return switch (shardName) {
            case "lust" -> SinShardType.Lust;
            case "wrath" -> SinShardType.Wrath;
            case "pride" -> SinShardType.Pride;
            case "envy" -> SinShardType.Envy;
            case "gluttony" -> SinShardType.Gluttony;
            case "sloth" -> SinShardType.Sloth;
            case "greed" -> SinShardType.Greed;
            default -> null;
        };
    }
    
    private void sendUsage(final CommandSender sender) {
        sender.sendMessage(Component.text("Sin Shard Commands:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/shard give <player> <shard> - Give a shard to a player (Admin)", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/shard remove <player> - Remove a shard from a player (Admin)", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/shard withdraw - Remove your shard and get item back", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("Shards: lust, wrath, pride, envy, gluttony, sloth, greed", NamedTextColor.GRAY));
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull final CommandSender sender, @NotNull final Command command,
                                               @NotNull final String alias, @NotNull final String[] args) {
        
        final List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            completions.add("give");
            completions.add("remove");
            completions.add("withdraw");
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove")) {
                return this.plugin.getServer().getOnlinePlayers().stream()
                        .map(Player::getName)
                        .toList();
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            completions.add("lust");
            completions.add("wrath");
            completions.add("pride");
            completions.add("envy");
            completions.add("gluttony");
            completions.add("sloth");
            completions.add("greed");
        }
        
        return completions;
    }
}
