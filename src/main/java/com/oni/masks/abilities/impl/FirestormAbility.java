package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FirestormAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // Flame dust colors
    private final Particle.DustOptions ORANGE =
            new Particle.DustOptions(Color.fromRGB(255, 110, 20), 1.5f);
    private final Particle.DustOptions CRIMSON =
            new Particle.DustOptions(Color.fromRGB(150, 0, 0), 1.5f);
    private final Particle.DustOptions GOLD =
            new Particle.DustOptions(Color.fromRGB(255, 200, 40), 1.4f);

    public FirestormAbility(Player player) {
        super("Firestorm", player, 45);
    }

    @Override
    public void execute() {

        final Location origin = player.getLocation();
        final Set<UUID> damagedEntities = new HashSet<>();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {

                if (ticks >= 100) { // 5 seconds
                    cancel();
                    return;
                }

                // ------------------------------------------------
                // 1. MASS FIREBALL RAIN (NO GRIEFING)
                // ------------------------------------------------
                for (int i = 0; i < 3; i++) {

                    double x = (Math.random() - 0.5) * 30;
                    double z = (Math.random() - 0.5) * 30;
                    double y = 15 + Math.random() * 10;

                    Location spawnLoc = origin.clone().add(x, y, z);

                    Fireball fb = spawnLoc.getWorld().spawn(spawnLoc, Fireball.class);

                    fb.setDirection(new org.bukkit.util.Vector(0, -1, 0));

                    fb.setYield(0);               // ❌ ZERO EXPLOSION POWER
                    fb.setIsIncendiary(false);    // ❌ NO FIRE ON BLOCKS
                    fb.setShooter(player);

                    // Clean flame dust tail
                    spawnFireballTail(fb);
                }

                // ------------------------------------------------
                // 2. NON-SPAMMY PARTICLE RAIN (Dust instead)
                // ------------------------------------------------
                for (int i = 0; i < 10; i++) {

                    double x = (Math.random() - 0.5) * 30;
                    double z = (Math.random() - 0.5) * 30;
                    double y = Math.random() * 5;

                    Location pLoc = origin.clone().add(x, y + 10, z);

                    for (int j = 0; j < 2; j++)
                        origin.getWorld().spawnParticle(Particle.DUST, pLoc, 1, 0.25, 0.25, 0.25, 0, ORANGE);

                    if (Math.random() < 0.3)
                        origin.getWorld().spawnParticle(Particle.DUST, pLoc, 1, 0.1, 0.1, 0.1, 0, CRIMSON);
                }

                // ------------------------------------------------
                // 3. DAMAGE ENTITIES
                // ------------------------------------------------
                for (Entity e : origin.getWorld().getNearbyEntities(origin, 15, 15, 15)) {

                    if (!(e instanceof LivingEntity target)) continue;
                    if (target.equals(player)) continue;

                    if (target instanceof Player tp &&
                            !plugin.getTrustManager().canHarm(player, tp))
                        continue;

                    if (damagedEntities.contains(target.getUniqueId())) continue;

                    // 10% random hit chance per tick
                    if (Math.random() < 0.10) {

                        DamageUtils.applyAdaptiveDamage(target, 2.5, player);
                        target.setFireTicks(100);

                        damagedEntities.add(target.getUniqueId());

                        // Hit effect
                        Location hit = target.getLocation().add(0, 1, 0);
                        hit.getWorld().spawnParticle(Particle.DUST, hit, 12, 0.4, 0.4, 0.4, 0, CRIMSON);
                        hit.getWorld().spawnParticle(Particle.DUST, hit, 12, 0.4, 0.4, 0.4, 0, GOLD);
                    }
                }

                // ------------------------------------------------
                // 4. SOUND EFFECTS
                // ------------------------------------------------
                if (ticks % 30 == 0) {
                    player.getWorld().playSound(origin, Sound.ENTITY_BLAZE_SHOOT, 1f, 1.2f);
                    player.getWorld().playSound(origin, Sound.ITEM_FIRECHARGE_USE, 1f, 0.8f);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);

        sendAbilityMessage("§c§l[WRATH] §7The infernal storm rains down upon your enemies!");
    }

    // ======================================================
    // CLEAN FIREBALL TAIL
    // ======================================================
    private void spawnFireballTail(Fireball fb) {

        new BukkitRunnable() {
            @Override
            public void run() {
                if (fb.isDead()) {
                    cancel();
                    return;
                }

                Location l = fb.getLocation();

                // Flame dust trail
                l.getWorld().spawnParticle(Particle.DUST, l, 1, 0.15, 0.15, 0.15, 0, ORANGE);
                l.getWorld().spawnParticle(Particle.DUST, l, 1, 0.1, 0.1, 0.1, 0, CRIMSON);

                if (Math.random() < 0.2)
                    l.getWorld().spawnParticle(Particle.DUST, l, 1, 0.08, 0.08, 0.08, 0, GOLD);

            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
