package com.oni.masks.abilities.impl;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.abilities.Ability;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class WallOfFallenTreeAbility extends Ability {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();

    // Forest dust palette
    private final Particle.DustOptions BARK =
            new Particle.DustOptions(Color.fromRGB(92, 62, 33), 1.4f);
    private final Particle.DustOptions ROOTS =
            new Particle.DustOptions(Color.fromRGB(56, 38, 22), 1.4f);
    private final Particle.DustOptions MOSS =
            new Particle.DustOptions(Color.fromRGB(41, 85, 35), 1.4f);

    public WallOfFallenTreeAbility(Player player) {
        super("Wall of the Fallen Tree", player, 45);
    }

    @Override
    public void execute() {

        Location playerLoc = player.getLocation().clone();
        playerLoc.setPitch(0);

        // Determine proper facing direction (N/S/E/W)
        BlockFace face = yawToFace(playerLoc.getYaw());
        Vector forward = face.getDirection().multiply(1);

        Location wallCenter = playerLoc.clone().add(forward.clone().multiply(2.6));

        // Sounds
        wallCenter.getWorld().playSound(wallCenter, Sound.BLOCK_WOOD_PLACE, 2f, 0.7f);
        wallCenter.getWorld().playSound(wallCenter, Sound.BLOCK_MOSS_PLACE, 1.8f, 0.9f);
        wallCenter.getWorld().playSound(wallCenter, Sound.BLOCK_ROOTS_PLACE, 2.2f, 0.8f);

        List<Block> wallBlocks = new ArrayList<>();

        // Build wall 9 wide × 6 tall
        BlockFace perpendicular = getPerpendicular(face);

        for (int x = -4; x <= 4; x++) {
            for (int y = 0; y < 6; y++) {

                Location bLoc = wallCenter.clone()
                        .add(perpendicular.getModX() * x, y, perpendicular.getModZ() * x);

                Block b = bLoc.getBlock();
                if (b.getType() == Material.AIR) {

                    Material type =
                            (y + x) % 3 == 0 ? Material.DARK_OAK_LOG :
                            (y + x) % 3 == 1 ? Material.MANGROVE_LOG :
                                               Material.MANGROVE_ROOTS;

                    b.setType(type);
                    b.setMetadata("fallenTreeWall", new FixedMetadataValue(plugin, true));
                    wallBlocks.add(b);

                    spawnWallBuildFX(b.getLocation());
                }
            }
        }

        // Knockback loop
        BukkitRunnable knockbackTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Block block : wallBlocks) {

                    if (!block.hasMetadata("fallenTreeWall")) continue;

                    block.getWorld().getNearbyEntities(
                            block.getLocation().add(0.5, 0.5, 0.5),
                            1.6, 1.6, 1.6
                    ).forEach(entity -> {

                        if (entity instanceof LivingEntity le && !le.equals(player)) {

                            if (le instanceof Player p &&
                                    !plugin.getTrustManager().canHarm(player, p)) return;

                            Vector push = le.getLocation().toVector()
                                    .subtract(wallCenter.toVector())
                                    .normalize()
                                    .multiply(1.4);

                            push.setY(0.35);
                            le.setVelocity(push);
                            le.damage(3.0, player);

                            // Upgraded slash FX
                            spawnSlashFX(le.getLocation().add(0, 1, 0));
                        }
                    });
                }
            }
        };
        knockbackTask.runTaskTimer(plugin, 12L, 8L);

        // Remove wall after 7s
        new BukkitRunnable() {
            @Override
            public void run() {

                knockbackTask.cancel();

                for (Block block : wallBlocks) {
                    if (block.hasMetadata("fallenTreeWall")) {
                        block.removeMetadata("fallenTreeWall", plugin);
                        block.setType(Material.AIR);
                    }
                }

                spawnWallBreakFX(wallCenter);

            }
        }.runTaskLater(plugin, 140L);

        sendAbilityMessage("⚘ §7Ancient roots rise to shield you!");
    }

    // =============================================================
    // PARTICLE FX
    // =============================================================

    private void spawnWallBuildFX(Location loc) {
        World w = loc.getWorld();
        Location p = loc.clone().add(0.5, 0.7, 0.5);

        w.spawnParticle(Particle.DUST, p, 3, 0.25, 0.25, 0.25, 0, BARK);
        w.spawnParticle(Particle.DUST, p, 2, 0.25, 0.25, 0.25, 0, ROOTS);

        if (Math.random() < 0.3)
            w.spawnParticle(Particle.DUST, p, 2, 0.25, 0.25, 0.25, 0, MOSS);

        if (Math.random() < 0.2)
            w.spawnParticle(Particle.FALLING_SPORE_BLOSSOM, p, 2);
    }

    private void spawnSlashFX(Location loc) {
        World w = loc.getWorld();

        // Sword sweep upgraded
        w.spawnParticle(Particle.SWEEP_ATTACK, loc, 8, 0.5, 0.4, 0.5, 0);

        // Dust slash
        w.spawnParticle(Particle.DUST, loc, 8, 0.3, 0.3, 0.3, 0, BARK);
        w.spawnParticle(Particle.DUST, loc, 6, 0.3, 0.3, 0.3, 0, ROOTS);

        if (Math.random() < 0.25)
            w.spawnParticle(Particle.ASH, loc, 3, 0.2, 0.2, 0.2, 0);

        if (Math.random() < 0.2)
            w.spawnParticle(Particle.FALLING_SPORE_BLOSSOM, loc, 1);
    }

    private void spawnWallBreakFX(Location loc) {
        World w = loc.getWorld();

        w.playSound(loc, Sound.BLOCK_WOOD_BREAK, 2f, 0.7f);

        w.spawnParticle(Particle.CLOUD, loc.clone().add(0, 0.5, 0),
                40, 1.8, 1.2, 1.8, 0.1);

        w.spawnParticle(Particle.DUST, loc, 20, 1.5, 1, 1.5, 0, ROOTS);
        w.spawnParticle(Particle.DUST, loc, 20, 1.5, 1, 1.5, 0, BARK);

        if (Math.random() < 0.25)
            w.spawnParticle(Particle.FALLING_SPORE_BLOSSOM, loc, 8);
    }

    // =============================================================
    // WALL ALIGNMENT HELPERS
    // =============================================================

    private BlockFace yawToFace(float yaw) {
        int i = Math.round(yaw / 90f) & 3;
        return switch (i) {
            case 0 -> BlockFace.SOUTH;
            case 1 -> BlockFace.WEST;
            case 2 -> BlockFace.NORTH;
            default -> BlockFace.EAST;
        };
    }

    private BlockFace getPerpendicular(BlockFace face) {
        return switch (face) {
            case NORTH -> BlockFace.EAST;
            case SOUTH -> BlockFace.WEST;
            case EAST  -> BlockFace.SOUTH;
            case WEST  -> BlockFace.NORTH;
            default    -> BlockFace.EAST;
        };
    }
}
