package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import com.oni.masks.config.PluginConfig;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class WaterWaveAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PluginConfig config = this.plugin.getConfigManager().getPluginConfig();

    // Water particle palette (same as your water boots)
    private final Particle.DustOptions AQUA = new Particle.DustOptions(Color.fromRGB(0, 200, 255), 1.4f);
    private final Particle.DustOptions DEEP = new Particle.DustOptions(Color.fromRGB(0, 90, 255), 1.4f);
    private final Particle.DustOptions TROPICAL = new Particle.DustOptions(Color.fromRGB(0, 150, 255), 1.4f);

    public WaterWaveAbility(final Player player) {
        super("Water Wave", player, 40);
    }

    private Particle.DustOptions randomBlueDust() {
        int r = new Random().nextInt(3);
        return (r == 0) ? AQUA : (r == 1 ? DEEP : TROPICAL);
    }

    @Override
    public void execute() {
        final Location startLocation = this.player.getLocation();
        final Vector direction = this.player.getEyeLocation().getDirection();
        direction.setY(0);
        direction.normalize();

        // Play your existing VFX/SFX
        this.plugin.getParticleManager().playWaterWaveAnimation(this.player);
        this.plugin.getSoundManager().playWaterWaveSound(this.player);

        // Tidal wave forward in cone shape
        new BukkitRunnable() {
            private int ticks = 0;
            private final double maxRange = 10.0;
            private final double coneAngle = Math.PI / 3; // 60 degrees
            private final Map<UUID, Boolean> damagedEntities = new HashMap<>();

            @Override
            public void run() {

                if (this.ticks >= 20) {
                    this.cancel();
                    return;
                }

                final double currentRange = (this.ticks / 20.0) * maxRange;

                // Generate wave cone
                for (double angle = -coneAngle / 2; angle <= coneAngle / 2; angle += 0.12) {
                    for (double distance = 1; distance <= currentRange; distance += 0.45) {

                        final Vector waveDirection = direction.clone();
                        waveDirection.rotateAroundY(angle);

                        final Location waveLoc = startLocation.clone().add(waveDirection.multiply(distance));

                        // --- NEW WATER PARTICLES (blue cyclone dust + water) ---
                        waveLoc.getWorld().spawnParticle(
                                Particle.DUST,
                                waveLoc.clone().add(0, 0.35, 0),
                                4,
                                0.15, 0.15, 0.15,
                                0,
                                randomBlueDust()
                        );

                        // light mist around core
                        if (Math.random() < 0.45) {
                            waveLoc.getWorld().spawnParticle(
                                    Particle.SPLASH,
                                    waveLoc.clone().add(0, 0.4, 0),
                                    6, 0.25, 0.15, 0.25, 0.05
                            );
                        }

                        // magical droplets
                        if (Math.random() < 0.3) {
                            waveLoc.getWorld().spawnParticle(
                                    Particle.DRIPPING_WATER,
                                    waveLoc.clone().add(0, 1, 0),
                                    2, 0.1, 0.1, 0.1, 0
                            );
                        }

                        // Hit detection
                        WaterWaveAbility.this.damageEntitiesInWave(waveLoc, this.damagedEntities);
                    }
                }

                this.ticks++;
            }
        }.runTaskTimer(this.plugin, 0L, 1L);

        this.sendAbilityMessage("§b§l[Water Mask] §7A mighty tidal wave crashes forward!");
    }

    private void damageEntitiesInWave(final Location waveLocation, final Map<UUID, Boolean> damagedEntities) {

        for (final Entity entity : waveLocation.getWorld().getNearbyEntities(waveLocation, 1.5, 2, 1.5)) {

            if (!(entity instanceof LivingEntity) || entity.equals(this.player)) continue;

            final LivingEntity living = (LivingEntity) entity;
            final UUID id = living.getUniqueId();

            if (damagedEntities.containsKey(id)) continue;

            // Trusted system check
            if (entity instanceof Player target && !this.plugin.getTrustManager().canHarm(this.player, target))
                continue;

            // Damage
            DamageUtils.applyAdaptiveDamage(living, 3, player);
            damagedEntities.put(id, true);

            // Knockback
            final Vector knockback = waveLocation.toVector()
                    .subtract(this.player.getLocation().toVector())
                    .normalize()
                    .multiply(2.0)
                    .setY(0.5);
            living.setVelocity(knockback);

            // Slowness for players
            if (living instanceof Player p) {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 1));
            }

            // Splash effects
            living.getWorld().playSound(living.getLocation(), Sound.ENTITY_GENERIC_SPLASH, 1f, 1f);
            living.getWorld().spawnParticle(Particle.SPLASH,
                    living.getLocation().add(0, 1, 0),
                    12, 0.5, 0.4, 0.5, 0.1);
        }
    }
}
