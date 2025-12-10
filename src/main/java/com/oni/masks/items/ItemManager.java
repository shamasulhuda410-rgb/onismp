package com.oni.masks.items;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.shards.SinShardType;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItemManager {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final NamespacedKey rerollItemKey = new NamespacedKey(this.plugin, "reroll_item");
    private final NamespacedKey sinShardKey = new NamespacedKey(this.plugin, "sin_shard");
    private final NamespacedKey hubrisSinKey = new NamespacedKey(this.plugin, "hubris_sin");

    public ItemManager() {
        this.registerRecipes();
    }

    private void registerRecipes() {
        if (this.plugin.getConfigManager().getPluginConfig().isRerollItemRecipeEnabled()) {
            this.registerRerollItemRecipe();
        }
        this.registerSinShardRecipes();
        this.registerHubrisSinRecipe();
    }

    // ============================================================
    //  REROLL ITEM 
    // ============================================================
    public ItemStack createRerollItem() {
        final ItemStack item = new ItemStack(Material.COMPASS);
        final ItemMeta meta = item.getItemMeta();

        meta.displayName(
                LegacyComponentSerializer.legacySection().deserialize("§6§l✦ Mask Reroll Compass ✦")
                        .decoration(TextDecoration.ITALIC, false)
        );

        List<Component> lore = List.of(
                LegacyComponentSerializer.legacySection().deserialize("§7A relic that twists destiny itself.")
                        .decoration(TextDecoration.ITALIC, false),
                LegacyComponentSerializer.legacySection().deserialize("§eSpin the threads of fate anew.")
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                LegacyComponentSerializer.legacySection().deserialize("§fRight-click to reroll your mask.")
                        .decoration(TextDecoration.ITALIC, false),
                LegacyComponentSerializer.legacySection().deserialize("§cConsumed on use.")
                        .decoration(TextDecoration.ITALIC, false)
        );

        meta.lore(lore);

        // Glow
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(this.rerollItemKey, PersistentDataType.BOOLEAN, true);
        meta.setCustomModelData(331);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isRerollItem(final ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(this.rerollItemKey, PersistentDataType.BOOLEAN);
    }

    // ============================================================
    //  SIN SHARDS 
    // ============================================================
    public ItemStack createSinShard(final SinShardType shardType) {
        final ItemStack item = new ItemStack(Material.ECHO_SHARD);
        final ItemMeta meta = item.getItemMeta();

        // ✦ Colored name ✦
        String cleanName = shardType.getDisplayName().replaceAll("§[a-f0-9lmnrok]", "");
        String name = "§r✦ " + shardType.getDisplayName() + " §r✦";
        meta.displayName(
                LegacyComponentSerializer.legacySection().deserialize(name)
                        .decoration(TextDecoration.ITALIC, false)
        );

        // FULL themed lore from SinShardType
        String[] loreSrc = shardType.getLore();
        List<Component> lore = new ArrayList<>();

        // Top border
        lore.add(
                LegacyComponentSerializer.legacySection()
                        .deserialize("§8§m---------------------------")
                        .decoration(TextDecoration.ITALIC, false)
        );

        // Add the 4 custom lore lines
        for (String line : loreSrc) {
            lore.add(
                    LegacyComponentSerializer.legacySection().deserialize("§7" + line)
                            .decoration(TextDecoration.ITALIC, false)
            );
        }

        lore.add(Component.empty());

        // Sin header — colored & bold
        lore.add(
                LegacyComponentSerializer.legacySection().deserialize(
                        shardType.getDisplayName() + " §7(§f" + shardType.name() + "§7)"
                ).decoration(TextDecoration.ITALIC, false)
        );

        // Instructions
        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§fRight-click a mask to bind this shard.")
                        .decoration(TextDecoration.ITALIC, false)
        );
        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§cConsumed on use.")
                        .decoration(TextDecoration.ITALIC, false)
        );

        // Bottom border
        lore.add(
                LegacyComponentSerializer.legacySection()
                        .deserialize("§8§m---------------------------")
                        .decoration(TextDecoration.ITALIC, false)
        );

        meta.lore(lore);

        // Glow
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        // Persistent tag
        meta.getPersistentDataContainer().set(this.sinShardKey, PersistentDataType.BOOLEAN, true);

        // Custom model
        meta.setCustomModelData(shardType.getModelData());

        item.setItemMeta(meta);
        return item;
    }

    public boolean isSinShard(final ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(this.sinShardKey, PersistentDataType.BOOLEAN);
    }

    public boolean isEventMask(final ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        final ItemMeta meta = item.getItemMeta();
        if (meta.displayName() == null) return false;

        final String name = LegacyComponentSerializer.legacySection().serialize(meta.displayName());
        return name.contains("Forbidden Shadows") || name.contains("Primordial Flame");
    }

    // ============================================================
    //  HUBRIS SIN (8TH SIN)
    // ============================================================
    public ItemStack createHubrisSin() {
        final ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        final ItemMeta meta = Objects.requireNonNull(item.getItemMeta());

        meta.displayName(
                LegacyComponentSerializer.legacySection().deserialize("§x§f§f§d§7§0§0§l✦ Hubris - Ascension of a False God ✦")
                        .decoration(TextDecoration.ITALIC, false)
        );

        List<Component> lore = new ArrayList<>();

        lore.add(
                LegacyComponentSerializer.legacySection()
                        .deserialize("§8§m-------------------------------------------")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§e§lThe eighth sin made manifest.")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7Crafted from the fusion of all seven sins.")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7When one becomes a god... pride consumes all.")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(Component.empty());

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§e§lPassive Effects:")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7• +5 Hearts (§6golden glow§7)")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7• Speed I")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(Component.empty());

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§c§lAbility (Right-Click with /ability 3):")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7Ascension of a False God")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7Become a gravitational anomaly.")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(
                LegacyComponentSerializer.legacySection().deserialize("§7Cooldown: §e10 minutes")
                        .decoration(TextDecoration.ITALIC, false)
        );

        lore.add(Component.empty());

        lore.add(
                LegacyComponentSerializer.legacySection()
                        .deserialize("§8§m-------------------------------------------")
                        .decoration(TextDecoration.ITALIC, false)
        );

        meta.lore(lore);

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(this.hubrisSinKey, PersistentDataType.BOOLEAN, true);
        meta.setCustomModelData(3001);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isHubrisSin(final ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(this.hubrisSinKey, PersistentDataType.BOOLEAN);
    }
// ============================================================
//  RECIPES
// ============================================================
private void registerSinShardRecipes() {
    this.registerLustShardRecipe();
    this.registerWrathShardRecipe();
    this.registerPrideShardRecipe();
    this.registerEnvyShardRecipe();
    this.registerGluttonyShardRecipe();
    this.registerSlothShardRecipe();
    this.registerGreedShardRecipe();
}

private void registerLustShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "lust_shard_recipe"),
            this.createSinShard(SinShardType.Lust)
    );
    recipe.shape("PDH", "DSD", "HDP");

    recipe.setIngredient('P', Material.PINK_PETALS);
    recipe.setIngredient('D', Material.DIAMOND_BLOCK);
    recipe.setIngredient('H', Material.HEART_OF_THE_SEA);
    recipe.setIngredient('S', Material.NETHERITE_SCRAP);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerWrathShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "wrath_shard_recipe"),
            this.createSinShard(SinShardType.Wrath)
    );
    recipe.shape("BMB", "MNM", "BMB");

    recipe.setIngredient('B', Material.BLAZE_ROD);
    recipe.setIngredient('M', Material.MAGMA_BLOCK);
    recipe.setIngredient('N', Material.NETHERITE_INGOT);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerPrideShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "pride_shard_recipe"),
            this.createSinShard(SinShardType.Pride)
    );
    recipe.shape("AGA", "GDG", "AGA");

    recipe.setIngredient('A', Material.AMETHYST_SHARD);
    recipe.setIngredient('G', Material.GOLD_BLOCK);
    recipe.setIngredient('D', Material.DIAMOND_BLOCK);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerEnvyShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "envy_shard_recipe"),
            this.createSinShard(SinShardType.Envy)
    );
    recipe.shape("EDE", "DLG", "EDE");

    recipe.setIngredient('E', Material.EMERALD_BLOCK);
    recipe.setIngredient('D', Material.DIAMOND_BLOCK);
    recipe.setIngredient('L', Material.LIME_DYE);
    recipe.setIngredient('G', Material.POISONOUS_POTATO);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerGluttonyShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "gluttony_shard_recipe"),
            this.createSinShard(SinShardType.Gluttony)
    );
    recipe.shape("RSR", "SFS", "RSR");

    recipe.setIngredient('R', Material.ROTTEN_FLESH);
    recipe.setIngredient('S', Material.SLIME_BLOCK);
    recipe.setIngredient('F', Material.MUSHROOM_STEW);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerSlothShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "sloth_shard_recipe"),
            this.createSinShard(SinShardType.Sloth)
    );
    recipe.shape("SNS", "NGN", "SNS");

    recipe.setIngredient('S', Material.SOUL_SAND);
    recipe.setIngredient('N', Material.NETHERITE_INGOT);
    recipe.setIngredient('G', Material.GRAY_DYE);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerGreedShardRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "greed_shard_recipe"),
            this.createSinShard(SinShardType.Greed)
    );
    recipe.shape("GEG", "EDG", "GEG");

    recipe.setIngredient('G', Material.GOLD_BLOCK);
    recipe.setIngredient('E', Material.EMERALD_BLOCK);
    recipe.setIngredient('D', Material.DIAMOND_BLOCK);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerRerollItemRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "reroll_item_recipe"),
            this.createRerollItem()
    );
    recipe.shape("GEG", "EDE", "GEG");

    recipe.setIngredient('G', Material.GOLD_BLOCK);
    recipe.setIngredient('E', Material.ENDER_EYE);
    recipe.setIngredient('D', Material.DIAMOND_BLOCK);

    this.plugin.getServer().addRecipe(recipe);
}

private void registerHubrisSinRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(
            new NamespacedKey(this.plugin, "hubris_sin_recipe"),
            this.createHubrisSin()
    );
    recipe.shape("SNS", "NSN", "SNS");

    recipe.setIngredient('S', Material.ECHO_SHARD);
    recipe.setIngredient('N', Material.NETHERITE_INGOT);

    this.plugin.getServer().addRecipe(recipe);
}
}
