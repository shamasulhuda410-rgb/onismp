package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class DivineSkyfallAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // DUST THEMES
    private final Particle.DustOptions HOLY =
            new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.7f);

    private final Particle.DustOptions GOLD =
            new Particle.DustOptions(Color.fromRGB(255, 215, 0), 1.7f);

    private final Particle.DustOptions CORRUPTED =
            new Particle.DustOptions(Color.fromRGB(140, 0, 0), 1.7f);

    public DivineSkyfallAbility(Player player) {
        super("Divine Skyfall", player, 50);
    }

    @Override
    public void execute() {

        Location center = player.getLocation().clone();

        // AUDIO OPENING
        center.getWorld().playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0f, 1.15f);
        center.getWorld().playSound(center, Sound.ENTITY_ENDER_DRAGON_GROWL, 3.0f, 0.8f);

        sendAbilityMessage("§f§l[Corrupting Light] §7The heavens tear open!");

        // SKYBEAM
        spawnSkybeam(center);

        // FIRST STRIKE
        new BukkitRunnable() {
            @Override
            public void run() {
                List<LivingEntity> firstTargets = getTargets(center, 10);
                strikeEntitiesFromSky(firstTargets, 2.0);

                // SECOND STRIKE
                new BukkitRunnable() {
                    @Override
                    public void run() {

                        Location newCenter = player.getLocation().clone();
                        List<LivingEntity> secondTargets = getTargets(newCenter, 10);

                        drawTrails(center, secondTargets);

                        strikeEntitiesFromSky(secondTargets, 3.0);

                    }
                }.runTaskLater(plugin, 40);
            }
        }.runTaskLater(plugin, 10);
    }

    // ============================================================================================
    // SKYBEAM
    // ============================================================================================
    private void spawnSkybeam(Location center) {
        for (int y = 0; y < 50; y++) {
            Location loc = center.clone().add(0, y, 0);

            // Replace old spam particles with clean dust pulses
            spawnMixedDust(loc, 7, 0.22);
            spawnMixedDust(loc.clone().add(0, 0, 0), 4, 0.12);

            center.getWorld().spawnParticle(Particle.FLASH, loc, 1, 0, 0, 0, 0);
        }

        center.getWorld().playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 2.2f, 1.5f);
    }

    // ============================================================================================
    // TARGET ACQUISITION
    // ============================================================================================
    private List<LivingEntity> getTargets(Location center, double radius) {
        List<LivingEntity> list = new ArrayList<>();

        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (e instanceof LivingEntity le && !le.equals(player)) {

                if (le instanceof Player p && !plugin.getTrustManager().canHarm(player, p))
                    continue;

                list.add(le);
            }
        }
        return list;
    }

    // ============================================================================================
    // SKY SPEAR STRIKE
    // ============================================================================================
    private void strikeEntitiesFromSky(List<LivingEntity> targets, double hearts) {
        for (LivingEntity target : targets) {
            spawnSkySpear(target, hearts);
        }
    }

    private void spawnSkySpear(LivingEntity target, double hearts) {

        Location loc = target.getLocation().clone().add(0, 35, 0);

        new BukkitRunnable() {
            @Override
            public void run() {

                loc.subtract(0, 1.4, 0);

                // spear trail (holy + gold + corrupted fusion)
                spawnMixedDust(loc, 14, 0.15);

                if (loc.getY() <= target.getLocation().getY() + 1) {

                    Location hit = target.getLocation().add(0, 1, 0);

                    // CLEAN DUST EXPLOSION
                    spawnImpactBurst(hit);

                    hit.getWorld().playSound(hit, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 2.5f, 1.65f);

                    // DAMAGE
                    DamageUtils.applyAdaptiveDamage(target, hearts, player);
                    target.damage(0.1, player);

                    // HEAL THE PLAYER (DIVINE CORRUPTED ENERGY)
                    double heal = hearts / 2;
                    double max = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                    player.setHealth(Math.min(player.getHealth() + heal, max));

                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // ============================================================================================
    // TRAILS FROM CENTER → TARGETS
    // ============================================================================================
    private void drawTrails(Location center, List<LivingEntity> targets) {
        for (LivingEntity target : targets) {

            new BukkitRunnable() {
                double t = 0;

                @Override
                public void run() {
                    t += 0.15;

                    if (t >= 1) {
                        cancel();
                        return;
                    }

                    Location point = center.clone().add(
                            (target.getLocation().getX() - center.getX()) * t,
                            0.2,
                            (target.getLocation().getZ() - center.getZ()) * t
                    );

                    spawnMixedDust(point, 3, 0.1);
                }
            }.runTaskTimer(plugin, 0, 1);
        }
    }

    // ============================================================================================
    // PARTICLE HELPERS
    // ============================================================================================

    private void spawnMixedDust(Location loc, int amount, double spread) {
        World w = loc.getWorld();

        for (int i = 0; i < amount; i++) {
            w.spawnParticle(Particle.DUST, loc, 1, spread, spread, spread, 0, HOLY);
            w.spawnParticle(Particle.DUST, loc, 1, spread, spread, spread, 0, GOLD);
            w.spawnParticle(Particle.DUST, loc, 1, spread, spread, spread, 0, CORRUPTED);
        }
    }

    private void spawnImpactBurst(Location hit) {
        World w = hit.getWorld();

        // Holy flash center
        w.spawnParticle(Particle.FLASH, hit, 1);

        // Expanding triple-dust shockwave
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2 * i / 24;

            for (double r = 0.4; r <= 1.4; r += 0.5) {
                Location loc = hit.clone().add(Math.cos(angle) * r, 0.1, Math.sin(angle) * r);
                spawnMixedDust(loc, 3, 0.06);
            }
        }
    }
}
