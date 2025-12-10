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

public class WaterDashAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PluginConfig config = this.plugin.getConfigManager().getPluginConfig();

    // Water palette (same as Water Boots & Wave)
    private final Particle.DustOptions AQUA = new Particle.DustOptions(Color.fromRGB(0, 200, 255), 1.5f);
    private final Particle.DustOptions DEEP = new Particle.DustOptions(Color.fromRGB(0, 90, 255), 1.5f);
    private final Particle.DustOptions TROPICAL = new Particle.DustOptions(Color.fromRGB(0, 150, 255), 1.5f);

    public WaterDashAbility(final Player player) {
        super("Water Dash", player, 30);
    }

    private Particle.DustOptions randomDust() {
        int r = new Random().nextInt(3);
        return (r == 0 ? AQUA : (r == 1 ? DEEP : TROPICAL));
    }

    @Override
    public void execute() {
        final Location startLocation = this.player.getLocation();
        final Vector direction = this.player.getEyeLocation().getDirection();
        direction.setY(0.2);
        direction.normalize();

        // Play base VFX/SFX
        this.plugin.getParticleManager().playWaterWaveAnimation(this.player);
        this.plugin.getSoundManager().playWaterWaveSound(this.player);

        // Speed buff & dash velocity
        this.player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 2));
        this.player.setVelocity(direction.multiply(2.0));

        // Smooth water dash trail logic
        new BukkitRunnable() {
            private int ticks = 0;
            private final Map<UUID, Boolean> damaged = new HashMap<>();

            @Override
            public void run() {

                if (ticks >= 40) {
                    cancel();
                    return;
                }

                Location loc = player.getLocation();

                /* ---------------------------
                   VISUAL EFFECTS UPGRADED 🔥💧
                ----------------------------*/

                // Main water dash streak
                loc.getWorld().spawnParticle(
                        Particle.DUST,
                        loc.clone().add(0, 0.25, 0),
                        6,
                        0.25, 0.15, 0.25,
                        0,
                        randomDust()
                );

                // Splash trailing behind
                if (ticks % 2 == 0) {
                    loc.getWorld().spawnParticle(
                            Particle.SPLASH,
                            loc.clone().add(0, 0.2, 0),
                            10,
                            0.3, 0.1, 0.3, 0.1
                    );
                }

                // Side swirl turbulence
                for (double side = -0.6; side <= 0.6; side += 1.2) {
                    Vector sideOffset = direction.clone().crossProduct(new Vector(0, 1, 0)).multiply(side);
                    Location swirlLoc = loc.clone().add(sideOffset);

                    swirlLoc.getWorld().spawnParticle(
                            Particle.DUST,
                            swirlLoc,
                            2,
                            0.05, 0.05, 0.05,
                            0,
                            randomDust()
                    );
                }

                // Dripping water droplets
                if (Math.random() < 0.4) {
                    loc.getWorld().spawnParticle(
                            Particle.DRIPPING_WATER,
                            loc.clone().add(0, 1, 0),
                            3,
                            0.25, 0.3, 0.25, 0
                    );
                }

                /* ---------------------------
                   DAMAGE / HIT HANDLING
                ----------------------------*/

                for (Entity e : loc.getWorld().getNearbyEntities(loc, 2, 2, 2)) {

                    if (!(e instanceof LivingEntity le) || e.equals(player))
                        continue;

                    if (damaged.containsKey(le.getUniqueId()))
                        continue;

                    // Trust system
                    if (le instanceof Player target && !plugin.getTrustManager().canHarm(player, target))
                        continue;

                    // Damage
                    DamageUtils.applyAdaptiveDamage(le, 1.5, player);
                    damaged.put(le.getUniqueId(), true);

                    // Knockback push
                    le.setVelocity(direction.clone().multiply(0.8));

                    // Simple splash hit VFX
                    le.getWorld().spawnParticle(
                            Particle.SPLASH,
                            le.getLocation().add(0, 1, 0),
                            10, 0.4, 0.4, 0.4, 0.1
                    );
                }

                ticks++;
            }
        }.runTaskTimer(this.plugin, 0L, 1L);

        this.sendAbilityMessage("§b§l[Water Mask] §7You surge forward with the tides!");
    }
}
