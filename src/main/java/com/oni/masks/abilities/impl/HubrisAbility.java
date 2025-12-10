package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import com.oni.masks.config.PluginConfig;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class HubrisAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final PluginConfig config = this.plugin.getConfigManager().getPluginConfig();

    private final double RADIUS = 12.0;
    private final int PHASE_2_DURATION_TICKS = 80; // 4 seconds
    private final int PHASE_1_DURATION_TICKS = 30; // 1.5 seconds

    private final Particle.DustOptions GOLD = new Particle.DustOptions(Color.fromRGB(255, 215, 0), 2.0f);
    private final Particle.DustOptions WHITE = new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.8f);
    private final Particle.DustOptions LIGHTNING_BLUE = new Particle.DustOptions(Color.fromRGB(100, 200, 255), 1.5f);

    private List<UUID> levitatedEntities = new ArrayList<>();

    public HubrisAbility(Player player) {
        super("Ascension of a False God", player, 600);
    }

    @Override
    public void execute() {
        Location baseLocation = player.getLocation();
        World world = baseLocation.getWorld();

        phase1Trembling(baseLocation, world);

        new BukkitRunnable() {
            @Override
            public void run() {
                phase2DivineLevitation(baseLocation, world);
            }
        }.runTaskLater(plugin, PHASE_1_DURATION_TICKS);

        Component message = Component.text()
                .append(Component.text("🌩️ [HUBRIS] ", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text("ASCENSION OF A FALSE GOD!", NamedTextColor.YELLOW))
                .build();

        player.sendMessage(message);
    }

    private void phase1Trembling(Location baseLocation, World world) {
        player.sendMessage(Component.text("Phase 1: THE WORLD TREMBLES", NamedTextColor.GOLD));

        List<LivingEntity> affectedEntities = getNearbyEntities(baseLocation);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= PHASE_1_DURATION_TICKS) {
                    cancel();
                    return;
                }

                // Sky darkening effect (via darkness)
                for (LivingEntity entity : affectedEntities) {
                    if (entity instanceof Player p) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 2, 0, true, false));
                    }
                }

                // Thunder sound & rumble
                if (ticks % 10 == 0) {
                    world.playSound(baseLocation, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.5f, 0.8f);
                }

                // Orbiting gold/white swirl particles
                spawnPhase1Particles(baseLocation);

                // Apply slowness to all entities
                for (LivingEntity entity : affectedEntities) {
                    if (entity != player) {
                        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 15, 3, true, false));
                    }
                }

                // Ground cracks with dust
                spawnGroundCracks(baseLocation);

                // Deep heartbeat
                if (ticks == 0 || ticks == 15) {
                    world.playSound(baseLocation, Sound.BLOCK_BEACON_ACTIVATE, 0.7f, 0.5f);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void phase2DivineLevitation(Location baseLocation, World world) {
        player.sendMessage(Component.text("Phase 2: DIVINE LEVITATION FIELD", NamedTextColor.GOLD));

        List<LivingEntity> affectedEntities = getNearbyEntities(baseLocation);
        levitatedEntities.clear();

        // You rise in a glowing pillar
        Location playerLoc = player.getLocation();
        spawnAscensionPillar(playerLoc);

        // Apply effects to player
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 0, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 400, 0, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 400, 0, true, false));

        // Levitate entities upward
        for (LivingEntity entity : affectedEntities) {
            if (entity != player && !isEntityImmune(entity)) {
                levitatedEntities.add(entity.getUniqueId());
                entity.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, PHASE_2_DURATION_TICKS + 20, 2, true, false));

                // Movement lock via slowness
                entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, PHASE_2_DURATION_TICKS + 20, 255, true, false));

                // Damage during suspension
                DamageUtils.applyAdaptiveDamage(entity, 3.0, player);
            }
        }

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= PHASE_2_DURATION_TICKS) {
                    cancel();
                    // Immediately start phase 3
                    phase3SlamDown(baseLocation, world, new ArrayList<>(levitatedEntities));
                    return;
                }

                // Maintain ascension pillar
                spawnAscensionPillar(playerLoc);

                // Golden spirals and glyphs around affected entities
                for (UUID uuid : levitatedEntities) {
                    Entity e = Bukkit.getEntity(uuid);
                    if (e != null && e instanceof LivingEntity le && !le.isDead()) {
                        spawnLevitationParticles(le.getLocation());

                        // Lightning sparks connecting to player
                        spawnLightningConnection(playerLoc, le.getLocation());
                    }
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void phase3SlamDown(Location baseLocation, World world, List<UUID> entitiesToSlam) {
        player.sendMessage(Component.text("Phase 3: THE FALL OF MORTALS", NamedTextColor.RED));

        // Snap arm down sound
        world.playSound(baseLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.8f);
        world.playSound(baseLocation, Sound.BLOCK_BEACON_DEACTIVATE, 0.9f, 0.6f);

        // Slam all levitated entities down
        for (UUID uuid : entitiesToSlam) {
            Entity e = Bukkit.getEntity(uuid);
            if (e != null && e instanceof LivingEntity le && !le.isDead()) {
                le.setVelocity(new Vector(0, -3.0, 0));

                // Schedule impact after fall
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!le.isDead()) {
                            // Impact damage
                            DamageUtils.applyAdaptiveDamage(le, 3.0, player);

                            // Shockwave knockback
                            Vector knockback = le.getLocation().toVector()
                                    .subtract(baseLocation.toVector())
                                    .normalize()
                                    .multiply(2.5)
                                    .setY(0.8);
                            le.setVelocity(knockback);

                            // Blindness
                            le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, true, false));

                            // Impact particles
                            spawnImpactExplosion(le.getLocation());
                        }
                    }
                }.runTaskLater(plugin, 10L);
            }
        }

        // Giant shockwave eruption
        spawnShockwaveExplosion(baseLocation);

        // Dust ripple
        spawnGroundRipple(baseLocation);
    }

    private void phase4Backlash() {
        player.sendMessage(Component.text("Phase 4: THE GOD COMPLEX BACKLASH", NamedTextColor.DARK_RED));

        // You drop with slow falling (already applied in phase 2)
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 100, 0, true, false));

        // Half heart recoil damage
        DamageUtils.applyAdaptiveDamage(player, 0.5, player);

        // Lose glowing
        player.removePotionEffect(PotionEffectType.GLOWING);

        player.sendMessage(Component.text("The price of pride is paid...", NamedTextColor.DARK_RED));
    }

    // ============================================================
    // PARTICLE EFFECTS - CINEMATIC MASTERPIECE
    // ============================================================

    private void spawnPhase1Particles(Location center) {
        World w = center.getWorld();

        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2 * i / 16) + (System.currentTimeMillis() % 10000) / 1000.0;
            double radius = 2.0;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;

            Location loc = center.clone().add(x, 1.0, z);

            w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);
            w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, WHITE);

            if (Math.random() < 0.3) {
                w.spawnParticle(Particle.ELECTRIC_SPARK, loc, 2, 0.1, 0.1, 0.1, 0);
            }
        }

        // Upward spirals
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8;
            double x = Math.cos(angle) * 1.5;
            double z = Math.sin(angle) * 1.5;

            Location loc = center.clone().add(x, 0.5 + (Math.random() * 2), z);
            w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, LIGHTNING_BLUE);
        }
    }

    private void spawnGroundCracks(Location center) {
        World w = center.getWorld();

        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2 * i / 12;
            double distance = 0.5 + Math.random() * 2.0;
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;

            Location crackLoc = center.clone().add(x, 0.05, z);

            w.spawnParticle(Particle.DUST, crackLoc, 2, 0.1, 0.1, 0.1, 0, GOLD);

            if (Math.random() < 0.4) {
                w.spawnParticle(Particle.DUST, crackLoc.add(0, 0.2, 0), 1, 0.05, 0.05, 0.05, 0, WHITE);
            }
        }
    }

    private void spawnAscensionPillar(Location center) {
        World w = center.getWorld();

        for (int height = 0; height < 5; height++) {
            Location pillarLoc = center.clone().add(0, height * 0.3, 0);

            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2 * i / 8;
                double x = Math.cos(angle) * 0.8;
                double z = Math.sin(angle) * 0.8;

                Location loc = pillarLoc.clone().add(x, 0, z);

                w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);

                if (Math.random() < 0.5) {
                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, WHITE);
                }
            }
        }

        // Center glow
        w.spawnParticle(Particle.SOUL, center, 3, 0.15, 0.15, 0.15, 0);
    }

    private void spawnLevitationParticles(Location center) {
        World w = center.getWorld();

        // Particle rings
        for (int ring = 0; ring < 3; ring++) {
            double ringRadius = 1.0 + (ring * 0.4);
            for (int i = 0; i < 12; i++) {
                double angle = Math.PI * 2 * i / 12;
                double x = Math.cos(angle) * ringRadius;
                double z = Math.sin(angle) * ringRadius;

                Location loc = center.clone().add(x, 0, z);

                w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);

                if (Math.random() < 0.6) {
                    w.spawnParticle(Particle.ENCHANT, loc, 1, 0.1, 0.1, 0.1, 0.01);
                }
            }
        }

        // Glyphic sparkles
        w.spawnParticle(Particle.ELECTRIC_SPARK, center, 5, 0.3, 0.3, 0.3, 0);
    }

    private void spawnLightningConnection(Location from, Location to) {
        World w = from.getWorld();

        int steps = 10;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Location midLoc = from.clone().add(
                    (to.getX() - from.getX()) * t,
                    (to.getY() - from.getY()) * t,
                    (to.getZ() - from.getZ()) * t
            );

            w.spawnParticle(Particle.DUST, midLoc, 1, 0, 0, 0, 0, LIGHTNING_BLUE);

            if (Math.random() < 0.3) {
                w.spawnParticle(Particle.ELECTRIC_SPARK, midLoc, 2, 0.05, 0.05, 0.05, 0);
            }
        }
    }

    private void spawnImpactExplosion(Location center) {
        World w = center.getWorld();

        w.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
        w.playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 0.8f, 0.8f);

        // Main explosion
        w.spawnParticle(Particle.EXPLOSION, center, 3, 0.5, 0.5, 0.5, 0);

        // Dust clouds
        for (int i = 0; i < 30; i++) {
            double angle = Math.PI * 2 * Math.random();
            double distance = Math.random() * 2.0;
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;

            Location dustLoc = center.clone().add(x, Math.random() * 1.5, z);

            w.spawnParticle(Particle.DUST, dustLoc, 2, 0.1, 0.1, 0.1, 0, WHITE);
            w.spawnParticle(Particle.DUST, dustLoc, 1, 0.08, 0.08, 0.08, 0, GOLD);
        }
    }

    private void spawnShockwaveExplosion(Location center) {
        World w = center.getWorld();

        w.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.8f);

        for (int ring = 1; ring <= 3; ring++) {
            double ringRadius = 3.0 * ring;
            for (int i = 0; i < 24; i++) {
                double angle = Math.PI * 2 * i / 24;
                double x = Math.cos(angle) * ringRadius;
                double z = Math.sin(angle) * ringRadius;

                Location loc = center.clone().add(x, 0.5, z);

                w.spawnParticle(Particle.DUST, loc, 2, 0.2, 0.2, 0.2, 0, WHITE);
                w.spawnParticle(Particle.DUST, loc, 1, 0.15, 0.15, 0.15, 0, GOLD);
            }
        }
    }

    private void spawnGroundRipple(Location center) {
        World w = center.getWorld();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 20) {
                    cancel();
                    return;
                }

                double rippleRadius = (double) ticks / 20.0 * 8.0;

                for (int i = 0; i < 16; i++) {
                    double angle = Math.PI * 2 * i / 16;
                    double x = Math.cos(angle) * rippleRadius;
                    double z = Math.sin(angle) * rippleRadius;

                    Location loc = center.clone().add(x, 0.1, z);

                    w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, GOLD);

                    if (Math.random() < 0.5) {
                        w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, WHITE);
                    }
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // ============================================================
    // UTILITY METHODS
    // ============================================================

    private List<LivingEntity> getNearbyEntities(Location center) {
        List<LivingEntity> entities = new ArrayList<>();

        for (Entity entity : center.getWorld().getNearbyEntities(center, RADIUS, RADIUS, RADIUS)) {
            if (entity instanceof LivingEntity le && !le.equals(player)) {

                if (le instanceof Player p && !plugin.getTrustManager().canHarm(player, p)) {
                    continue;
                }

                if (center.distance(entity.getLocation()) <= RADIUS) {
                    entities.add(le);
                }
            }
        }

        return entities;
    }

    private boolean isEntityImmune(Entity entity) {
        if (entity instanceof Player p) {
            return !plugin.getTrustManager().canHarm(player, p);
        }
        return false;
    }

    @Override
    protected int getCooldownMs() {
        return 600000; // 10 minutes
    }
}
