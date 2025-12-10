package com.oni.masks.shards;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

@Getter
@RequiredArgsConstructor
public enum SinShardType {

    Lust(
        "§x§f§f§1§4§9§3§l✦ Lust Shard ✦",
        "§d§lLust Void Mask",
        TextColor.fromHexString("#FF1493"),
        2001,

        "§x§f§9§2§0§b§bA shard humming with forbidden warmth.",
        "§x§f§5§1§1§9§9Whispers coil around it like silk.",
        "§x§f§0§0§7§7§eIts glow bends the will of those who gaze.",
        "§7Right-click a mask to bind this relic."
    ),

    Wrath(
        "§x§f§f§4§5§0§0§l✦ Wrath Shard ✦",
        "§c§lWrath Flame Mask",
        TextColor.fromHexString("#FF4500"),
        2002,

        "§x§f§a§3§0§0§0An ember from a forgotten inferno.",
        "§x§f§6§2§0§0§0Its heat murmurs ancient fury.",
        "§x§f§3§1§0§0§0Cracks glow like a beating molten heart.",
        "§7Right-click a mask to bind this relic."
    ),

    Pride(
        "§x§8§0§0§0§8§0§l✦ Pride Shard ✦",
        "§5§lPride Flame Mask",
        TextColor.fromHexString("#800080"),
        2003,

        "§x§c§d§6§0§f§fA royal fragment lost to time.",
        "§x§b§a§3§0§e§eIt radiates a quiet, unshakable presence.",
        "§x§9§7§0§0§d§dJewels within refract a thousand crowns.",
        "§7Right-click a mask to bind this relic."
    ),

    Envy(
        "§x§0§0§f§f§0§0§l✦ Envy Shard ✦",
        "§a§lEnvy Corruption Mask",
        TextColor.fromHexString("#00FF00"),
        2004,

        "§x§5§f§f§f§0§0A gem pulsing with hungry stillness.",
        "§x§2§f§d§f§0§0Its core shifts like venom in glass.",
        "§x§0§f§b§f§0§0Shadows curl around it possessively.",
        "§7Right-click a mask to bind this relic."
    ),

    Gluttony(
        "§x§6§4§3§2§0§0§l✦ Gluttony Shard ✦",
        "§2§lGluttony Decay Mask",
        TextColor.fromHexString("#8B4513"),
        2005,

        "§x§3§0§2§0§0§0A decaying fragment, warm to the touch.",
        "§x§4§1§2§1§0§0It throbs faintly… as if breathing.",
        "§x§5§3§3§0§0§0Dark tendrils cling like roots in soil.",
        "§7Right-click a mask to bind this relic."
    ),

    Sloth(
        "§x§7§0§8§0§9§0§l✦ Sloth Shard ✦",
        "§7§lSloth Burden Mask",
        TextColor.fromHexString("#708090"),
        2006,

        "§x§b§b§c§c§c§cA fragment heavy with timeless stillness.",
        "§x§9§9§a§a§a§aIts aura drags the air around it down.",
        "§x§7§7§8§8§8§8As if reality itself slows to watch it.",
        "§7Right-click a mask to bind this relic."
    ),

    Greed(
        "§x§f§f§d§7§0§0§l✦ Greed Shard ✦",
        "§e§lGreed Fortune Mask",
        TextColor.fromHexString("#FFD700"),
        2007,

        "§x§f§f§e§4§0§0A gilded shard whispering silent promises.",
        "§x§f§f§c§0§0§0Its gleam tempts even the darkest hearts.",
        "§x§f§f§a§0§0§0Echoes of hoarded riches swirl within.",
        "§7Right-click a mask to bind this relic."
    );

    private final String displayName;
    private final String maskNameSuffix;
    private final TextColor color;
    private final int modelData;

    private final String line1;
    private final String line2;
    private final String line3;
    private final String line4;

    public Component getFormattedName() {
        return Component.text(this.displayName).color(this.color);
    }

    public String[] getLore() {
        return new String[]{ this.line1, this.line2, this.line3, this.line4 };
    }

    public String getDescription() {
        return this.line1;
    }
}
