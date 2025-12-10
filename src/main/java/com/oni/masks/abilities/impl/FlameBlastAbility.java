package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import com.oni.masks.config.PluginConfig;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FlameBlastAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PluginConfig config = this.plugin.getConfigManager().getPluginConfig();

    // Flame dust colors
    private final Particle.DustOptions ORANGE =
            new Particle.DustOptions(Color.fromRGB(255, 120, 20), 1.6f);
    private final Particle.DustOptions CRIMSON =
            new Particle.DustOptions(Color.fromRGB(160, 0, 0), 1.6f);
    private final Particle.DustOptions GOLD =
            new Particle.DustOptions(Color.fromRGB(255, 200, 40), 1.6f);

    public FlameBlastAbility(Player player) {
        super("Flame Blast", player, 50);
    }

    @Override
    public void execute() {

        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();

        // ORIGINAL ABILITY FX
        plugin.getParticleManager().playFlameAnimation(player);
        plugin.getSoundManager().playFireballSound(player);

        // 🔥 FLAME HALO
        spawnFireHalo(player.getLocation().clone().add(0, 1.9, 0));

        // FIRE CONE
        new BukkitRunnable() {
            int ticks = 0;
            final Map<UUID, Boolean> damaged = new HashMap<>();

            @Override
            public void run() {

                if (ticks >= 20) {
                    cancel();
                    return;
                }

                double coneAngle = Math.PI / 6;

                for (int i = 0; i < 5; i++) {

                    double angle = (Math.random() - 0.5) * coneAngle;

                    Vector dir = direction.clone();
                    double cos = Math.cos(angle);
                    double sin = Math.sin(angle);

                    double x = dir.getX() * cos - dir.getZ() * sin;
                    double z = dir.getX() * sin + dir.getZ() * cos;
                    dir.setX(x);
                    dir.setZ(z);

                    Location fireLoc = eye.clone().add(dir.multiply(ticks * 0.5));

                    // ✨ Real flame + dust combo
                    spawnFlameFX(fireLoc);

                    // DAMAGE (unchanged)
                    for (Entity e : fireLoc.getWorld().getNearbyEntities(fireLoc, 1.5, 1.5, 1.5)) {
                        if (e instanceof LivingEntity le && !le.equals(player)) {

                            UUID id = le.getUniqueId();
                            if (damaged.containsKey(id)) continue;

                            DamageUtils.applyAdaptiveDamage(le, 2, player);
                            le.setFireTicks(60);

                            damaged.put(id, true);
                        }
                    }
                }

                ticks++;
            }

        }.runTaskTimer(plugin, 0L, 1L);

        sendAbilityMessage("§c§l[Flame Mask] §7Cone of flames erupts forward!");
    }

    // ============================================================
    // FIRE HALO
    // ============================================================
    private void spawnFireHalo(Location center) {
        World w = center.getWorld();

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

                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ORANGE);
                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);

                    if (Math.random() < 0.25)
                        w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, CRIMSON);

                    if (Math.random() < 0.15)
                        w.spawnParticle(Particle.FLAME, loc, 1, 0.02, 0.02, 0.02, 0);
                }

                angle += Math.PI / 18;
            }

        }.runTaskTimer(plugin, 0, 1);
    }

    // ============================================================
    // REAL FIRE + DUST MIXED FLAME FX
    // ============================================================
    private void spawnFlameFX(Location loc) {

        World w = loc.getWorld();

        // --- Dust fire (primary shape)
        w.spawnParticle(Particle.DUST, loc, 1, 0.15, 0.15, 0.15, 0, ORANGE);
        w.spawnParticle(Particle.DUST, loc, 1, 0.1, 0.1, 0.1, 0, CRIMSON);

        if (Math.random() < 0.25)
            w.spawnParticle(Particle.DUST, loc, 1, 0.08, 0.08, 0.08, 0, GOLD);

        // --- Real fire particle (small amount)
        if (Math.random() < 0.4)
            w.spawnParticle(Particle.FLAME, loc, 1, 0.05, 0.05, 0.05, 0.001);

        // --- Light smoke for realism
        if (Math.random() < 0.15)
            w.spawnParticle(Particle.SMOKE, loc, 1, 0.06, 0.06, 0.06, 0.001);

        // --- Ember ash specks
        if (Math.random() < 0.1)
            w.spawnParticle(Particle.ASH, loc, 1, 0.05, 0.05, 0.05, 0.001);
    }
}
