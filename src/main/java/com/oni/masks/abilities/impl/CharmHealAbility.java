package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class CharmHealAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // Soft pink + rose dust colours
    private final Particle.DustOptions PINK =
            new Particle.DustOptions(Color.fromRGB(255, 105, 180), 1.4f);

    private final Particle.DustOptions ROSE =
            new Particle.DustOptions(Color.fromRGB(255, 60, 150), 1.4f);

    public CharmHealAbility(final Player player) {
        super("Charm Heal", player, 30);
    }

    @Override
    public void execute() {

        Location base = player.getLocation();

        // Heal 5 hearts
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 10.0));

        // Gentle heart puff above head
        base.getWorld().spawnParticle(Particle.HEART, base.clone().add(0, 2.0, 0), 6, 0.3, 0.4, 0.3, 0.01);

        // Soft dust swirl (aesthetic)
        spawnDustSwirl(base.clone().add(0, 1.0, 0));

        // Healing dust burst (non spammy)
        for (int i = 0; i < 20; i++) {
            Location loc = base.clone().add(
                    (Math.random() - 0.5) * 1.2,
                    0.5 + Math.random() * 1.0,
                    (Math.random() - 0.5) * 1.2
            );
            base.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, PINK);
            base.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ROSE);
        }

        // Expanding soft pink healing rings
        for (int ring = 1; ring <= 3; ring++) {
            spawnHealingRing(base.clone().add(0, 0.3, 0), ring);
        }

        // Sounds
        base.getWorld().playSound(base, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.5f);
        base.getWorld().playSound(base, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.8f);

        sendAbilityMessage("§d§l[LUST] §7Crimson desire mends your wounds!");
    }

    // ============================================================
    // PARTICLE HELPERS
    // ============================================================

    private void spawnHealingRing(Location base, double radius) {
        World w = base.getWorld();
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2 * i) / 24;
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);

            Location loc = base.clone().add(x, 0.1, z);

            w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, PINK);
            w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ROSE);
        }
    }

    private void spawnDustSwirl(Location center) {
        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 25) {
                    cancel();
                    return;
                }

                double x = Math.cos(angle) * 0.6;
                double z = Math.sin(angle) * 0.6;

                Location loc = center.clone().add(x, 0.1 + angle / 10, z);

                center.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, PINK);
                center.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, ROSE);

                angle += Math.PI / 12;
            }
        }.runTaskTimer(plugin, 0, 2);
    }
}
