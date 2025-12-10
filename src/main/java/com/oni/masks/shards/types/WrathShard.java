package com.oni.masks.shards.types;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.shards.SinShard;
import com.oni.masks.shards.SinShardType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public final class WrathShard extends SinShard {
    
    public WrathShard(final Player player) {
        super(SinShardType.Wrath, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
            new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false)
        );
    }
    
    @Override
    public void applyAbilityBuffs() {
        // Flame wave on ability use
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        final Location location = this.player.getLocation();
        
        // Spawn flame wave particles
        for (int i = 0; i < 360; i += 20) {
            final double angle = Math.toRadians(i);
            final double x = location.getX() + (3 * Math.cos(angle));
            final double z = location.getZ() + (3 * Math.sin(angle));
            final Location particleLoc = new Location(location.getWorld(), x, location.getY() + 0.5, z);
            
            location.getWorld().spawnParticle(Particle.FLAME, particleLoc, 3, 0.1, 0.1, 0.1, 0.05);
        }
        
        // Damage and ignite nearby untrusted entities
        for (final Entity entity : this.player.getNearbyEntities(3, 3, 3)) {
            if (entity instanceof LivingEntity living && entity != this.player) {
                if (entity instanceof Player target) {
                    if (!OniMasksPlugin.getInstance().getTrustManager().canHarm(this.player, target)) {
                        continue;
                    }
                }
                living.damage(4.0, this.player); // 2 hearts
                living.setFireTicks(60); // 3 seconds
            }
        }
    }
    
    @Override
    public void onPeriodicTick() {
        // No periodic effects for Wrath
    }
    
    @Override
    public void playParticles() {
        // Flame particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.FLAME,
                this.player.getLocation().add(0, 1.5, 0), 10, 0.5, 0.5, 0.5, 0.05);
        this.player.getWorld().spawnParticle(org.bukkit.Particle.LAVA,
                this.player.getLocation().add(0, 0.5, 0), 5, 0.3, 0.3, 0.3, 0);
    }
}
