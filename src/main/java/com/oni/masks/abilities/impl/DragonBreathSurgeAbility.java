package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class DragonBreathSurgeAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // DRAGON BREATH COLORS
    private final Particle.DustOptions PURPLE = 
            new Particle.DustOptions(Color.fromRGB(180, 0, 255), 1.5f);

    private final Particle.DustOptions CRIMSON = 
            new Particle.DustOptions(Color.fromRGB(140, 0, 0), 1.5f);

    public DragonBreathSurgeAbility(Player player) {
        super("Dragon's Breath Surge", player, 35);
    }

    @Override
    public void execute() {

        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        new BukkitRunnable() {

            int ticks = 0;

            @Override
            public void run() {

                if (ticks >= 40) { // 2 seconds only
                    cancel();
                    return;
                }

                double maxRange = 12.0;
                double coneAngle = Math.PI / 8; // tighter, cleaner

                // Smooth cone
                for (double angle = -coneAngle; angle <= coneAngle; angle += 0.15) {

                    Vector coneDir = direction.clone();
                    coneDir.rotateAroundY(angle);

                    for (double d = 1; d <= maxRange; d += 1.1) {

                        Location loc = eye.clone().add(coneDir.clone().multiply(d));

                        // CLEAN DUST VISUALS instead of spam
                        spawnBreathDust(loc);

                        // DAMAGE CHECK
                        for (Entity entity : loc.getWorld().getNearbyEntities(loc, 1.1, 1.1, 1.1)) {
                            if (entity instanceof LivingEntity && !entity.equals(player)) {

                                LivingEntity le = (LivingEntity) entity;

                                if (le instanceof Player p && !plugin.getTrustManager().canHarm(player, p))
                                    continue;

                                DamageUtils.applyAdaptiveDamage(le, 1.2, player);
                                le.setFireTicks(40);
                            }
                        }
                    }
                }

                // SOUNDS every 10 ticks
                if (ticks % 10 == 0) {
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.2f);
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.8f, 0.7f);
                }

                ticks++;
            }

        }.runTaskTimer(plugin, 0L, 1L);

        sendAbilityMessage("§5§l[PRIDE] §7Dragon's breath surges forth in royal fury!");
    }

    // ======================================================
    // PARTICLE HELPERS
    // ======================================================

    private void spawnBreathDust(Location loc) {
        World w = loc.getWorld();

        w.spawnParticle(Particle.DUST, loc, 1, 0.15, 0.15, 0.15, 0, PURPLE);
        w.spawnParticle(Particle.DUST, loc, 1, 0.10, 0.10, 0.10, 0, CRIMSON);

        // occasional sparkle, non-spammy
        if (Math.random() < 0.15) {
            w.spawnParticle(Particle.END_ROD, loc, 1, 0.05, 0.05, 0.05, 0.001);
        }
    }
}
