package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import com.oni.masks.config.PluginConfig;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class PrimordialFlameAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PluginConfig config = this.plugin.getConfigManager().getPluginConfig();

    // track which entities were already hit this cast
    private final Map<UUID, Boolean> damagedEntities = new HashMap<>();

    // Primordial flame dust colors
    private final Particle.DustOptions ORANGE =
            new Particle.DustOptions(Color.fromRGB(255, 140, 40), 1.7f);
    private final Particle.DustOptions CRIMSON =
            new Particle.DustOptions(Color.fromRGB(180, 25, 25), 1.5f);
    private final Particle.DustOptions GOLD =
            new Particle.DustOptions(Color.fromRGB(255, 200, 60), 1.8f);

    public PrimordialFlameAbility(Player player) {
        super("Primordial Flame", player, 65);
    }

    @Override
    public void execute() {

        Location base = player.getLocation();

        // Original orb VFX + SFX
        plugin.getParticleManager().playPrimordialFlameOrb(player);
        plugin.getSoundManager().playPrimordialFlameOrb(player);

        // Primordial halo crown
        spawnPrimordialHalo(base.clone().add(0, 1.9, 0));

        // === This part is from your original code (mechanics unchanged) ===
        List<LivingEntity> targets = findTargetsInCircle(base, 15.0); // 15-block radius
        int maxTargets = Math.min(targets.size(), config.getMaxTargetsPerAbility());
        // (You weren’t using maxTargets before either, so I’m leaving behavior identical)

        // Expanding fire ring
        new BukkitRunnable() {
            int ticks = 0;
            final double maxRadius = 15.0; // 15-block radius

            @Override
            public void run() {

                if (ticks >= 30) { // 1.5s
                    damagedEntities.clear();
                    cancel();
                    return;
                }

                double radius = (ticks / 30.0) * maxRadius;

                for (double angle = 0; angle < Math.PI * 2; angle += 0.22) {
                    double x = Math.cos(angle) * radius;
                    double z = Math.sin(angle) * radius;

                    Location loc = base.clone().add(x, 0.5, z);

                    spawnPrimordialFX(loc);
                    damageEntitiesInFlame(loc);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);

        Component message = Component.text()
                .append(Component.text("🔥 ", NamedTextColor.GOLD))
                .append(Component.text("[Primordial Flame] ", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text("The flames of creation consume all!", NamedTextColor.YELLOW))
                .build();

        player.sendMessage(message);
    }

    // ============================================================
    // EXACT SAME TARGET FINDER AS YOUR ORIGINAL
    // ============================================================
    private List<LivingEntity> findTargetsInCircle(final Location center, final double radius) {
        List<LivingEntity> targets = new ArrayList<>();

        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (entity instanceof LivingEntity le && !le.equals(player)) {

                // trust system
                if (le instanceof Player p &&
                        !plugin.getTrustManager().canHarm(player, p)) {
                    continue;
                }

                if (center.distance(entity.getLocation()) <= radius) {
                    targets.add(le);
                }
            }
        }

        return targets;
    }

    // ============================================================
    // PARTICLE BODY (dust + real fire + smoke + ash)
    // ============================================================
    private void spawnPrimordialFX(Location loc) {
        World w = loc.getWorld();

        // Dust fire core
        w.spawnParticle(Particle.DUST, loc, 1, 0.18, 0.18, 0.18, 0, ORANGE);
        w.spawnParticle(Particle.DUST, loc, 1, 0.14, 0.14, 0.14, 0, CRIMSON);

        if (Math.random() < 0.25) {
            w.spawnParticle(Particle.DUST, loc, 1, 0.12, 0.12, 0.12, 0, GOLD);
        }

        // Real flame (small amount)
        if (Math.random() < 0.35) {
            w.spawnParticle(Particle.FLAME, loc, 1, 0.08, 0.08, 0.08, 0.002);
        }

        // Light smoke
        if (Math.random() < 0.18) {
            w.spawnParticle(Particle.SMOKE, loc, 1, 0.06, 0.06, 0.06, 0.001);
        }

        // Ember ash
        if (Math.random() < 0.08) {
            w.spawnParticle(Particle.ASH, loc, 1, 0.04, 0.04, 0.04, 0);
        }
    }

    // ============================================================
    // DAMAGE + KNOCKBACK + REGEN SUPPRESSION (MECHANICS UNCHANGED)
    // ============================================================
    private void damageEntitiesInFlame(final Location flameLocation) {
        for (final Entity entity : flameLocation.getWorld().getNearbyEntities(flameLocation, 1.5, 2, 1.5)) {
            if (entity instanceof LivingEntity livingEntity && !livingEntity.equals(this.player)) {

                UUID entityId = livingEntity.getUniqueId();
                if (damagedEntities.containsKey(entityId)) {
                    continue; // already hit this cast
                }

                // trust check
                if (livingEntity instanceof Player targetPlayer &&
                        !this.plugin.getTrustManager().canHarm(this.player, targetPlayer)) {
                    continue;
                }

                // DAMAGE (same as your original)
                DamageUtils.applyAdaptiveDamage(livingEntity, 3.5, player);
                damagedEntities.put(entityId, true);

                // fire 5s
                livingEntity.setFireTicks(100);

                // knockback
                Vector knockback = entity.getLocation().toVector()
                        .subtract(this.player.getLocation().toVector())
                        .normalize()
                        .multiply(2.0)
                        .setY(0.5);
                livingEntity.setVelocity(knockback);

                // regen suppression (same)
                if (livingEntity instanceof Player targetPlayer) {
                    targetPlayer.addPotionEffect(new org.bukkit.potion.PotionEffect(
                            org.bukkit.potion.PotionEffectType.REGENERATION, -60, -1));
                    targetPlayer.sendMessage("§cRegen suppressed by primordial flames!");

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (targetPlayer.isOnline()) {
                                targetPlayer.sendMessage("§aRegen restored.");
                            }
                        }
                    }.runTaskLater(this.plugin, 60L);
                }

                // impact visuals (kept+slightly dust-polished)
                livingEntity.getWorld().spawnParticle(Particle.EXPLOSION,
                        livingEntity.getLocation(), 1, 0, 0, 0, 0);
                livingEntity.getWorld().spawnParticle(Particle.DUST,
                        livingEntity.getLocation().add(0, 1, 0),
                        15, 0.5, 0.5, 0.5, 0, CRIMSON);
                livingEntity.getWorld().playSound(
                        livingEntity.getLocation(),
                        Sound.ENTITY_GENERIC_EXPLODE,
                        0.8f,
                        1.2f
                );
            }
        }
    }

    // ============================================================
    // PRIMORDIAL HALO (molten crown)
    // ============================================================
    private void spawnPrimordialHalo(Location center) {
        World w = center.getWorld();

        new BukkitRunnable() {
            double angle = 0;
            int time = 0;

            @Override
            public void run() {
                if (time++ > 25) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 22; i++) {
                    double a = angle + (Math.PI * 2 * i / 22);
                    double x = Math.cos(a) * 0.75;
                    double z = Math.sin(a) * 0.75;

                    Location loc = center.clone().add(x, 0, z);

                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ORANGE);
                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);

                    if (Math.random() < 0.22)
                        w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, CRIMSON);

                    if (Math.random() < 0.15)
                        w.spawnParticle(Particle.FIREWORK, loc, 1, 0.02, 0.02, 0.02, 0);
                }

                angle += Math.PI / 22;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    @Override
    protected int getCooldownMs() {
        return 65000; // same as your original
    }
}
