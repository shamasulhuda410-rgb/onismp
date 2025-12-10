package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.config.PluginConfig;
import com.oni.masks.player.DamageUtils;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FireballBarrageAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PluginConfig config = this.plugin.getConfigManager().getPluginConfig();

    // FLAME DUSTS
    private final Particle.DustOptions ORANGE =
            new Particle.DustOptions(Color.fromRGB(255, 120, 20), 1.6f);
    private final Particle.DustOptions CRIMSON =
            new Particle.DustOptions(Color.fromRGB(160, 0, 0), 1.6f);
    private final Particle.DustOptions GOLD =
            new Particle.DustOptions(Color.fromRGB(255, 200, 40), 1.6f);

    public FireballBarrageAbility(final Player player) {
        super("Fireball Barrage", player, 40);
    }

    @Override
    public void execute() {

        final Location eyeLocation = this.player.getEyeLocation();
        final Vector direction = eyeLocation.getDirection();

        // PLAY ORIGINAL VFX
        this.plugin.getParticleManager().playFlameAnimation(this.player);
        this.plugin.getSoundManager().playFireballSound(this.player);

        // 🔥🔥 FIRE HALO ON PLAYER’S HEAD 🔥🔥
        spawnFireHalo(player.getLocation().clone().add(0, 1.9, 0));

        final List<LivingEntity> targets =
                this.findMultipleTargetsInCone(eyeLocation, direction, 15.0, Math.PI / 4);

        final int maxTargets = Math.min(targets.size(), 30);

        if (targets.isEmpty()) {
            launchFireballInDirection(eyeLocation, direction);
            sendAbilityMessage("§c§l[Flame Mask] §7Fireballs streak through the air!");
            return;
        }

        // MULTI-TARGET FIREBALLS
        for (int i = 0; i < maxTargets; i++) {
            LivingEntity target = targets.get(i);
            new BukkitRunnable() {
                @Override
                public void run() {
                    launchHomingFireball(eyeLocation, target);
                }
            }.runTaskLater(plugin, i * 3L);
        }

        sendAbilityMessage("§c§l[Flame Mask] §7" + maxTargets + " homing fireballs streak toward your enemies!");
    }

    // ====================================================================
    // FIRE HALO ABOVE PLAYER'S HEAD
    // ====================================================================
    private void spawnFireHalo(Location center) {
        World world = center.getWorld();

        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 20) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 20; i++) {
                    double a = angle + (Math.PI * 2 * i / 20);
                    double x = Math.cos(a) * 0.6;
                    double z = Math.sin(a) * 0.6;

                    Location loc = center.clone().add(x, 0, z);

                    world.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ORANGE);
                    world.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);
                    if (Math.random() < 0.2)
                        world.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, CRIMSON);
                }

                angle += Math.PI / 18;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // ====================================================================
    // TARGETING FUNCTIONS (UNCHANGED)
    // ====================================================================
    private List<LivingEntity> findMultipleTargetsInCone(Location eyeLocation, Vector direction,
                                                         double range, double coneAngle) {

        List<LivingEntity> valid = new ArrayList<>();

        for (Entity e : eyeLocation.getWorld().getNearbyEntities(eyeLocation, range, range, range)) {
            if (e instanceof LivingEntity le && !le.equals(player)) {

                if (le instanceof Player p &&
                        !plugin.getTrustManager().canHarm(player, p))
                    continue;

                Vector toTarget = le.getLocation().toVector().subtract(eyeLocation.toVector());
                if (toTarget.lengthSquared() == 0) continue;

                toTarget.normalize();

                double angle = direction.angle(toTarget);
                if (angle <= coneAngle)
                    valid.add(le);
            }
        }

        valid.sort(Comparator.comparingDouble(
                e -> e.getLocation().distanceSquared(eyeLocation)));

        return valid;
    }

    // ====================================================================
    // FIREBALL LAUNCHING + SIGIL
    // ====================================================================
    private void launchHomingFireball(Location eye, LivingEntity target) {

        Vector dir = target.getLocation().toVector()
                .subtract(eye.toVector()).normalize();

        Fireball fireball = eye.getWorld().spawn(
                eye.clone().add(dir.clone().multiply(2)),
                Fireball.class
        );

        fireball.setVelocity(dir.clone().multiply(1.2));
        fireball.setShooter(player);
        fireball.setYield(0.8f);

        // 🔥🔥 ADD FIRE SIGIL EFFECT AROUND FIREBALL 🔥🔥
        spawnFireballSigil(fireball);

        startHomingBehavior(fireball, target);
    }

    private void launchFireballInDirection(Location eye, Vector direction) {
        Fireball fireball = eye.getWorld().spawn(
                eye.clone().add(direction.clone().multiply(2)),
                Fireball.class
        );

        fireball.setVelocity(direction.clone().multiply(1.2));
        fireball.setShooter(player);
        fireball.setYield(0.8f);

        // SIGIL EVEN FOR NORMAL FIREBALL
        spawnFireballSigil(fireball);
    }

    // ====================================================================
    // FIREBALL SIGIL (RING OF FLAMES)
    // ====================================================================
    private void spawnFireballSigil(Fireball fireball) {

        new BukkitRunnable() {
            double angle = 0;

            @Override
            public void run() {

                if (fireball.isDead()) {
                    cancel();
                    return;
                }

                Location base = fireball.getLocation();

                for (int i = 0; i < 12; i++) {
                    double a = angle + (Math.PI * 2 * i / 12);
                    double x = Math.cos(a) * 0.4;
                    double z = Math.sin(a) * 0.4;

                    Location loc = base.clone().add(x, 0.1, z);

                    base.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ORANGE);
                    base.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);

                    if (Math.random() < 0.25)
                        base.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, CRIMSON);
                }

                angle += Math.PI / 20;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // ====================================================================
    // HOMING BEHAVIOR (UNCHANGED)
    // ====================================================================
    private void startHomingBehavior(Fireball fireball, LivingEntity target) {

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {

                if (fireball.isDead() || target.isDead() || ticks > 600) {
                    cancel();
                    return;
                }

                Vector toTarget = target.getLocation().toVector()
                        .subtract(fireball.getLocation().toVector());
                if (toTarget.lengthSquared() > 0) {
                    toTarget.normalize().multiply(0.3);
                    Vector newVel = fireball.getVelocity().add(toTarget)
                            .normalize().multiply(fireball.getVelocity().length());
                    fireball.setVelocity(newVel);
                }

                // TRAIL (CLEAN FLAME)
                fireball.getWorld().spawnParticle(Particle.DUST, fireball.getLocation(),
                        1, 0.07, 0.07, 0.07, 0, ORANGE);

                // IMPACT CHECK
                if (fireball.getLocation().distance(target.getLocation()) < 2.0) {

                    DamageUtils.applyAdaptiveDamage(target, 3, player);
                    target.setFireTicks(60);

                    // Small blast
                    fireball.getWorld().spawnParticle(Particle.EXPLOSION, fireball.getLocation(), 1);
                    fireball.getWorld().spawnParticle(Particle.DUST, fireball.getLocation(), 10,
                            1, 1, 1, 0, CRIMSON);

                    fireball.remove();
                    cancel();
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 1L, 2L);
    }
}
