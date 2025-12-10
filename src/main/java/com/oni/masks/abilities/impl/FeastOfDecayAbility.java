package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class FeastOfDecayAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // Decay toxic dust colors
    private final Particle.DustOptions TOXIC_GREEN =
            new Particle.DustOptions(Color.fromRGB(60, 255, 120), 1.4f);

    private final Particle.DustOptions DARK_TOXIC =
            new Particle.DustOptions(Color.fromRGB(20, 130, 50), 1.4f);

    private final Particle.DustOptions ASH =
            new Particle.DustOptions(Color.fromRGB(70, 70, 70), 1.2f);

    public FeastOfDecayAbility(Player player) {
        super("Feast of Decay", player, 40);
    }

    @Override
    public void execute() {

        Location base = player.getLocation();
        int targetsHit = 0;

        // ================================
        // APPLY DEBUFFS + TOXIC PARTICLES
        // ================================
        for (Entity entity : base.getWorld().getNearbyEntities(base, 6, 6, 6)) {

            if (entity instanceof LivingEntity le && !le.equals(player)) {

                if (le instanceof Player p &&
                        !plugin.getTrustManager().canHarm(player, p))
                    continue;

                targetsHit++;

                // Poison II + Nausea
                le.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 140, 1));
                le.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 140, 0));

                // Non-spammy toxic dust burst
                spawnToxicBurst(le.getLocation().clone().add(0, 1, 0));
            }
        }

        // ================================
        // AURA AROUND PLAYER
        // ================================
        spawnToxicAura(base.clone().add(0, 1, 0));

        // Sounds
        base.getWorld().playSound(base, Sound.ENTITY_GENERIC_DRINK, 2.0f, 0.5f);
        base.getWorld().playSound(base, Sound.ENTITY_ZOMBIE_INFECT, 1.0f, 0.8f);

        sendAbilityMessage("§8§l[GLUTTONY] §7The feast of decay sickens " + targetsHit + " souls!");
    }

    // =====================================================
    // PARTICLE HELPERS
    // =====================================================

    private void spawnToxicBurst(Location loc) {
        World w = loc.getWorld();

        // Small controlled burst
        for (int i = 0; i < 14; i++) {
            w.spawnParticle(Particle.DUST, loc, 1, 0.35, 0.4, 0.35, 0, TOXIC_GREEN);
            w.spawnParticle(Particle.DUST, loc, 1, 0.25, 0.3, 0.25, 0, DARK_TOXIC);

            if (Math.random() < 0.2)
                w.spawnParticle(Particle.DUST, loc, 1, 0.15, 0.15, 0.15, 0, ASH);
        }
    }

    private void spawnToxicAura(Location base) {
        World w = base.getWorld();

        // Fog ring
        for (int i = 0; i < 26; i++) {
            double angle = (Math.PI * 2 * i) / 26;
            double dx = Math.cos(angle) * 2.2;
            double dz = Math.sin(angle) * 2.2;

            Location loc = base.clone().add(dx, 0.1, dz);

            w.spawnParticle(Particle.DUST, loc, 1, 0.1, 0.1, 0.1, 0, TOXIC_GREEN);
            w.spawnParticle(Particle.DUST, loc, 1, 0.1, 0.1, 0.1, 0, DARK_TOXIC);
        }

        // Light toxic mist in center
        for (int i = 0; i < 20; i++) {
            Location centerMist = base.clone().add(
                    (Math.random() - 0.5) * 1.2,
                    0.2 + Math.random() * 0.8,
                    (Math.random() - 0.5) * 1.2
            );

            w.spawnParticle(Particle.DUST, centerMist, 1, 0, 0, 0, 0, TOXIC_GREEN);
        }
    }
}
