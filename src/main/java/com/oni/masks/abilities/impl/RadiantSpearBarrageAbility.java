package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class RadiantSpearBarrageAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    public RadiantSpearBarrageAbility(Player player) {
        super("Radiant Spear Barrage", player, 35);
    }

    @Override
    public void execute() {
        Location center = player.getLocation();

        // -----------------------------
        // Acquire targets
        // -----------------------------
        List<LivingEntity> targets = new ArrayList<>();
        for (Entity entity : center.getWorld().getNearbyEntities(center, 20, 20, 20)) {
            if (entity instanceof LivingEntity living && !living.equals(player)) {

                if (living instanceof Player targetPlayer
                        && !plugin.getTrustManager().canHarm(player, targetPlayer)) {
                    continue;
                }
                targets.add(living);
            }
        }

        if (targets.isEmpty()) {
            player.sendMessage("§c✦ No valid targets in range!");
            return;
        }

        // -----------------------------
        // Sounds + Initial FX
        // -----------------------------
        center.getWorld().playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 2.0f, 1.8f);
        center.getWorld().playSound(center, Sound.ENTITY_ENDER_DRAGON_SHOOT, 2.2f, 1.8f);
        center.getWorld().playSound(center, Sound.ITEM_TRIDENT_THROW, 2.0f, 1.4f);

        // subtle radiant burst around player
        center.getWorld().spawnParticle(Particle.END_ROD, center.add(0, 1, 0), 40, 0.4, 0.7, 0.4, 0.05);
        center.getWorld().spawnParticle(Particle.GLOW, center, 20, 0.3, 0.5, 0.3, 0.02);

        sendAbilityMessage("§f§l✦ RADIANT SPEAR BARRAGE ✦");
        player.sendMessage("§e§l» §fLocking onto §e" + targets.size() + "§f targets...");

        // -----------------------------
        // 3 Spear Waves every 5 ticks
        // -----------------------------
        new BukkitRunnable() {
            int wave = 0;

            @Override
            public void run() {
                if (wave >= 3 || targets.isEmpty()) {
                    cancel();
                    return;
                }

                // small sound per wave
                player.getWorld().playSound(player.getLocation(),
                        Sound.BLOCK_BEACON_POWER_SELECT, 1.8f, 2.0f);

                for (LivingEntity target : targets) {
                    if (!target.isValid() || target.isDead()) continue;

                    for (int i = 0; i < 4; i++) { // 4 clean spears = polished, not spammy
                        launchRadiantSpear(player.getEyeLocation(), target);
                    }
                }

                wave++;
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    // ------------------------------------------------------------------
    // CLEAN, BEAUTIFUL SPEAR ANIMATION
    // ------------------------------------------------------------------
    private void launchRadiantSpear(Location start, LivingEntity target) {
        new BukkitRunnable() {

            Location loc = start.clone();
            int life = 0;
            boolean hit = false;

            @Override
            public void run() {
                if (hit || life > 50 || !target.isValid()) {
                    cancel();
                    return;
                }

                // direction towards chest
                Vector dir = target.getLocation().add(0, 1, 0).toVector()
                        .subtract(loc.toVector())
                        .normalize()
                        .multiply(1.25);

                loc.add(dir);

                // -----------------------------
                // POLISHED PARTICLES — RADIANT SPEAR
                // -----------------------------
                loc.getWorld().spawnParticle(Particle.END_ROD, loc, 4, 0.05, 0.05, 0.05, 0.02);
                loc.getWorld().spawnParticle(Particle.GLOW, loc, 2, 0.03, 0.03, 0.03, 0.01);
                loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc, 1, 0.05, 0.05, 0.05, 0);

                // golden trail line
                loc.getWorld().spawnParticle(Particle.WAX_ON, loc, 2, 0.05, 0.05, 0.05, 0.01);

                // -----------------------------
                // Impact
                // -----------------------------
                if (loc.distance(target.getLocation()) < 1.2) {
                    hit = true;

                    DamageUtils.applyAdaptiveDamage(target, 1.5, player);
                    target.damage(0.1, player);

                    // Clean, bright burst
                    Location hitLoc = target.getLocation().add(0, 1, 0);
                    hitLoc.getWorld().spawnParticle(Particle.FLASH, hitLoc, 1);
                    hitLoc.getWorld().spawnParticle(Particle.END_ROD, hitLoc, 25, 0.4, 0.5, 0.4, 0.05);
                    hitLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, hitLoc, 12, 0.4, 0.7, 0.4, 0.05);
                    hitLoc.getWorld().spawnParticle(Particle.GLOW, hitLoc, 6, 0.3, 0.5, 0.3, 0.01);

                    hitLoc.getWorld().playSound(hitLoc, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.7f);
                    hitLoc.getWorld().playSound(hitLoc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.3f, 2.0f);

                    cancel();
                }

                life++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
