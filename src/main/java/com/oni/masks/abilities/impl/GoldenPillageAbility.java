package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;

public class GoldenPillageAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // GOLD dust colors
    private final Particle.DustOptions BRIGHT_GOLD =
            new Particle.DustOptions(Color.fromRGB(255, 220, 40), 1.6f);
    private final Particle.DustOptions DEEP_GOLD =
            new Particle.DustOptions(Color.fromRGB(200, 150, 20), 1.6f);
    private final Particle.DustOptions WHITE_FLASH =
            new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.2f);

    public GoldenPillageAbility(final Player player) {
        super("Golden Pillage", player, 45);
    }

    @Override
    public void execute() {

        Location base = player.getLocation();
        int targetsHit = 0;

        // GOLDEN HALO (same style as flame halo)
        spawnGoldenHalo(base.clone().add(0, 1.9, 0));

        // ======================================================
        // 1. TARGET EFFECTS
        // ======================================================
        for (Entity entity : base.getWorld().getNearbyEntities(base, 6, 6, 6)) {

            if (entity instanceof LivingEntity le && !le.equals(player)) {

                // Trust check
                if (le instanceof Player p &&
                        !plugin.getTrustManager().canHarm(player, p))
                    continue;

                targetsHit++;

                // Drop gold nuggets (1–2)
                int amount = 1 + (int) (Math.random() * 2);
                for (int i = 0; i < amount; i++) {
                    ItemStack nugget = new ItemStack(Material.GOLD_NUGGET);
                    Item drop = le.getWorld().dropItem(le.getLocation(), nugget);
                    drop.setPickupDelay(20);
                }

                // Golden burst on victim
                spawnGoldenBurst(le.getLocation().add(0, 1, 0));
            }
        }

        // ======================================================
        // 2. PLAYER BUFF (unchanged)
        // ======================================================
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 1));

        // Player golden explosion
        spawnBigGoldenBurst(base.clone().add(0, 1, 0));

        // Sounds
        base.getWorld().playSound(base, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 2f, 0.8f);
        base.getWorld().playSound(base, Sound.BLOCK_ANVIL_LAND, 0.5f, 1.5f);

        sendAbilityMessage("§6§l[GREED] §7Golden pillage claims " + targetsHit + " victims!");
    }

    // ============================================================
    // GOLDEN HALO
    // ============================================================
    private void spawnGoldenHalo(Location center) {
        World w = center.getWorld();

        new org.bukkit.scheduler.BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {

                if (ticks++ > 20) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 18; i++) {
                    double a = angle + (Math.PI * 2 * i / 18);
                    double x = Math.cos(a) * 0.6;
                    double z = Math.sin(a) * 0.6;

                    Location loc = center.clone().add(x, 0, z);

                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, BRIGHT_GOLD);
                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, DEEP_GOLD);

                    if (Math.random() < 0.15)
                        w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, WHITE_FLASH);

                    if (Math.random() < 0.25)
                        w.spawnParticle(Particle.FIREWORK, loc, 1, 0.03, 0.03, 0.03, 0);
                }

                angle += Math.PI / 18;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // ============================================================
    // SMALL GOLD BURST (victims)
    // ============================================================
    private void spawnGoldenBurst(Location loc) {
        World w = loc.getWorld();

        for (int i = 0; i < 12; i++) {
            w.spawnParticle(Particle.DUST, loc, 1, 0.3, 0.3, 0.3, 0, BRIGHT_GOLD);
            w.spawnParticle(Particle.DUST, loc, 1, 0.2, 0.2, 0.2, 0, DEEP_GOLD);

            if (Math.random() < 0.25)
                w.spawnParticle(Particle.FIREWORK, loc, 1, 0.2, 0.2, 0.2, 0);

            if (Math.random() < 0.1)
                w.spawnParticle(Particle.ASH, loc, 1, 0.1, 0.1, 0.1, 0);
        }
    }

    // ============================================================
    // BIG GOLD BURST (player)
    // ============================================================
    private void spawnBigGoldenBurst(Location loc) {
        World w = loc.getWorld();

        for (int i = 0; i < 26; i++) {
            double angle = Math.PI * 2 * i / 26;
            double x = Math.cos(angle) * 2.2;
            double z = Math.sin(angle) * 2.2;

            Location ring = loc.clone().add(x, 0.1, z);

            w.spawnParticle(Particle.DUST, ring, 1, 0, 0, 0, 0, BRIGHT_GOLD);
            w.spawnParticle(Particle.DUST, ring, 1, 0, 0, 0, 0, DEEP_GOLD);

            if (Math.random() < 0.2)
                w.spawnParticle(Particle.FIREWORK, ring, 1, 0.05, 0.05, 0.05, 0);

            if (Math.random() < 0.1)
                w.spawnParticle(Particle.ASH, ring, 1, 0.05, 0.05, 0.05, 0);
        }
    }
}
