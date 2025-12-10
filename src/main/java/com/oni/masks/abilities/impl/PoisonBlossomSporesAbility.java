package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class PoisonBlossomSporesAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    public PoisonBlossomSporesAbility(final Player player) {
        super("Poison Blossom Spores", player, 60);
    }

    @Override
    public void execute() {
        final Location center = this.player.getLocation();
        final List<Block> flowerBlocks = new ArrayList<>();

        this.player.getWorld().playSound(center, Sound.BLOCK_SPORE_BLOSSOM_PLACE, 3.0f, 0.8f);
        this.player.getWorld().playSound(center, Sound.BLOCK_GRASS_PLACE, 2.0f, 1.2f);

        // Spawn corrupted flowers in 10-block radius
        for (int i = 0; i < 15; i++) {
            final double angle = Math.random() * Math.PI * 2;
            final double radius = 3 + Math.random() * 7;
            final double x = center.getX() + Math.cos(angle) * radius;
            final double z = center.getZ() + Math.sin(angle) * radius;

            final Location flowerLoc = new Location(center.getWorld(), x, center.getY(), z);
            while (flowerLoc.getY() > 0 && flowerLoc.getBlock().getType() == Material.AIR) {
                flowerLoc.add(0, -1, 0);
            }

            final Block flowerBlock = flowerLoc.clone().add(0, 1, 0).getBlock();
            if (flowerBlock.getType() == Material.AIR) {
                flowerBlock.setType(Material.SPORE_BLOSSOM);
                flowerBlock.setMetadata("poisonBlossom", new FixedMetadataValue(this.plugin, true));
                flowerBlocks.add(flowerBlock);

                // Placement effect
                flowerBlock.getWorld().spawnParticle(Particle.SPORE_BLOSSOM_AIR, flowerBlock.getLocation().add(0.5, 0.5, 0.5), 5, 0.3, 0.3, 0.3, 0);
            }
        }

        // Apply poison AOE for 15 seconds
        new BukkitRunnable() {
            private int ticks = 0;

            @Override
            public void run() {
                if (this.ticks >= 300) { // 15 seconds
                    // Remove flowers
                    for (final Block block : flowerBlocks) {
                        if (block.hasMetadata("poisonBlossom")) {
                            block.setType(Material.AIR);
                        }
                    }
                    this.cancel();
                    return;
                }

                // Poison mist particles
                for (final Block block : flowerBlocks) {
                    if (block.hasMetadata("poisonBlossom")) {
                        block.getWorld().spawnParticle(Particle.FALLING_SPORE_BLOSSOM, block.getLocation().add(0.5, 1, 0.5), 3, 0.5, 0.5, 0.5, 0);
                    }
                }

                // Apply poison to untrusted targets every 2 seconds
                if (this.ticks % 40 == 0) {
                    for (final Entity entity : center.getWorld().getNearbyEntities(center, 10, 10, 10)) {
                        if (entity instanceof LivingEntity && !entity.equals(player)) {
                            final LivingEntity livingEntity = (LivingEntity) entity;

                            if (livingEntity instanceof Player) {
                                final Player target = (Player) entity;
                                if (!plugin.getTrustManager().canHarm(player, target)) {
                                    continue;
                                }
                            }

                            livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 1, false, false, true));

                            // Visual feedback
                            livingEntity.getWorld().spawnParticle(Particle.SPORE_BLOSSOM_AIR, livingEntity.getLocation().add(0, 1, 0), 10, 0.3, 0.5, 0.3, 0.05);
                        }
                    }
                }

                this.ticks++;
            }
        }.runTaskTimer(this.plugin, 0L, 1L);

        this.sendAbilityMessage("§2§l[Rooted Soul] §7Poisonous blossoms bloom, corrupting all who breathe!");
    }
}
