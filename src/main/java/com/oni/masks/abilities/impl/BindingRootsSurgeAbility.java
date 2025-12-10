package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;
import com.oni.masks.player.DamageUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class BindingRootsSurgeAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // DARK MAGIC ROOT THEME COLORS (Crimson + Bark Brown)
    private final Particle.DustOptions CRIMSON =
            new Particle.DustOptions(Color.fromRGB(140, 0, 0), 1.6f);

    private final Particle.DustOptions BARK_BROWN =
            new Particle.DustOptions(Color.fromRGB(90, 45, 10), 1.6f);

    public BindingRootsSurgeAbility(Player player) {
        super("Binding Roots Surge", player, 40);
    }

    @Override
    public void execute() {
        Location center = player.getLocation();

        center.getWorld().playSound(center, Sound.BLOCK_ROOTED_DIRT_BREAK, 3.0f, 0.6f);
        center.getWorld().playSound(center, Sound.ENTITY_ENDER_DRAGON_GROWL, 2.0f, 0.8f);

        // Additional ability activation dust pulse
        spawnDustPulse(center, 1.4);

        // ------------------------
        // Find targets in radius
        // ------------------------
        List<LivingEntity> targets = new ArrayList<>();
        for (Entity entity : center.getWorld().getNearbyEntities(center, 10, 10, 10)) {

            if (entity instanceof LivingEntity le && !le.equals(player)) {

                if (le instanceof Player p
                        && !plugin.getTrustManager().canHarm(player, p)) {
                    continue;
                }
                targets.add(le);
            }
        }

        if (targets.isEmpty()) {
            player.sendMessage("§2§l⚘ §7No enemies to bind!");
            return;
        }

        for (LivingEntity target : targets) {
            createRootCage(target);
        }

        sendAbilityMessage("§2§l⚘ BINDING ROOTS SURGE ⚘");
        player.sendMessage("§a§l» §7Bound " + targets.size() + " enemies in living roots!");
    }


    // ============================================================================================
    // ROOT CAGE SYSTEM
    // ============================================================================================
    private void createRootCage(LivingEntity target) {

        Location base = target.getLocation();
        World world = base.getWorld();

        Set<Block> cageBlocks = new HashSet<>();

        int[][] offsets = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1},

                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1},
        };

        // Build a 2-block tall cage
        for (int y = 0; y < 2; y++) {
            for (int[] o : offsets) {

                Location loc = base.clone().add(o[0], y, o[1]);
                Block block = loc.getBlock();

                if (block.getType() == Material.AIR) {

                    block.setType(Material.MANGROVE_ROOTS);
                    block.setMetadata("rootCage", new FixedMetadataValue(plugin, true));
                    cageBlocks.add(block);

                    // DUST burst when root grows
                    spawnMixedDust(loc.clone().add(0.5, 0.5, 0.5), 10, 0.25);

                    // Keep your original block particle but reduced
                    world.spawnParticle(
                            Particle.BLOCK,
                            loc.clone().add(0.5, 0.5, 0.5),
                            4, 0.15, 0.15, 0.15, 0,
                            Material.MANGROVE_ROOTS.createBlockData()
                    );
                }
            }
        }

        world.playSound(base, Sound.BLOCK_ROOTS_PLACE, 2.0f, 0.5f);

        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 140, 255, false, false));
        target.setVelocity(new Vector(0, 0, 0));

        // EXTRA: swirling red/brown dust around the trapped entity
        spawnSwirl(world, base.clone().add(0, 1, 0));

        // ============================================================================================
        //  DAMAGE + BREAK CHECK LOOP
        // ============================================================================================
        new BukkitRunnable() {

            int cycles = 0;

            @Override
            public void run() {

                if (!target.isValid() || target.isDead()) {
                    removeCage(cageBlocks);
                    cancel();
                    return;
                }

                // Break with axe
                for (Player p : world.getPlayers()) {
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if (item != null && item.getType().toString().contains("AXE")) {

                        for (Block b : cageBlocks) {
                            if (p.getLocation().distance(b.getLocation()) <= 2.2) {

                                world.playSound(b.getLocation(), Sound.BLOCK_WOOD_BREAK, 2.5f, 0.8f);

                                spawnMixedDust(b.getLocation().add(0.5, 0.5, 0.5), 25, 0.35);

                                world.spawnParticle(
                                        Particle.BLOCK,
                                        b.getLocation().add(0.5, 0.5, 0.5),
                                        10, 0.25, 0.25, 0.25, 0,
                                        Material.MANGROVE_ROOTS.createBlockData());

                                removeCage(cageBlocks);
                                cancel();
                                return;
                            }
                        }
                    }
                }

                // Damage tick
                DamageUtils.applyAdaptiveDamage(target, 1.0, player);
                target.damage(0.1, player);

                // Dust pulse each second
                spawnMixedDust(base.clone().add(0, 1, 0), 12, 0.45);

                world.playSound(base, Sound.BLOCK_ROOTS_HIT, 1.2f, 0.7f);

                cycles++;
                if (cycles >= 6) {
                    removeCage(cageBlocks);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    // ============================================================================================
    // CLEANUP
    // ============================================================================================
    private void removeCage(Set<Block> blocks) {
        for (Block b : blocks) {
            if (b.hasMetadata("rootCage") && b.getType() == Material.MANGROVE_ROOTS) {
                b.removeMetadata("rootCage", plugin);
                b.setType(Material.AIR);

                // small dust poof when roots vanish
                spawnMixedDust(b.getLocation().add(0.5, 0.5, 0.5), 8, 0.2);
            }
        }
    }

    // ============================================================================================
    // PARTICLE HELPERS
    // ============================================================================================

    private void spawnMixedDust(Location loc, int amount, double spread) {
        World w = loc.getWorld();

        for (int i = 0; i < amount; i++) {
            w.spawnParticle(Particle.DUST, loc, 1, spread, spread, spread, 0, CRIMSON);
            w.spawnParticle(Particle.DUST, loc, 1, spread, spread, spread, 0, BARK_BROWN);
        }
    }

    private void spawnDustPulse(Location center, double radius) {
        World w = center.getWorld();
        for (double a = 0; a < Math.PI * 2; a += Math.PI / 12) {
            Location loc = center.clone().add(Math.cos(a) * radius, 0.2, Math.sin(a) * radius);
            w.spawnParticle(Particle.DUST, loc, 2, 0.05, 0.05, 0.05, 0, CRIMSON);
            w.spawnParticle(Particle.DUST, loc, 2, 0.05, 0.05, 0.05, 0, BARK_BROWN);
        }
    }

    private void spawnSwirl(World w, Location center) {
        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 20) { cancel(); return; }

                double x = Math.cos(angle) * 0.9;
                double z = Math.sin(angle) * 0.9;

                Location loc = center.clone().add(x, 0.2 + angle / 6, z);

                w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, CRIMSON);
                w.spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, BARK_BROWN);

                angle += Math.PI / 10;
            }
        }.runTaskTimer(plugin, 0, 2);
    }
}
