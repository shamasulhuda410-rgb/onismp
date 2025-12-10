package com.oni.masks.shards.types;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.shards.SinShard;
import com.oni.masks.shards.SinShardType;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public final class GreedShard extends SinShard {
    
    public GreedShard(final Player player) {
        super(SinShardType.Greed, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
            new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false),
            new PotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE, Integer.MAX_VALUE, 1, false, false)
        );
    }
    
    @Override
    public void applyAbilityBuffs() {
        // AOE poison and nausea on ability use
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        // Spawn gold toxic particles
        this.player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK,
                this.player.getLocation().add(0, 1, 0), 30, 5, 5, 5, 0.1);
        
        // Apply poison and nausea to nearby untrusted players
        for (final Entity entity : this.player.getNearbyEntities(8, 8, 8)) {
            if (entity instanceof Player target && entity != this.player) {
                if (!OniMasksPlugin.getInstance().getTrustManager().canHarm(this.player, target)) {
                    continue;
                }
                target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 0)); // 5 seconds
                target.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 200, 0)); // 10 seconds
            }
        }
    }
    
    @Override
    public void onPeriodicTick() {
        // No periodic effects for Greed
    }
    
    @Override
    public void playParticles() {
        // Gold greed particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.ELECTRIC_SPARK,
                this.player.getLocation().add(0, 1, 0), 10, 0.4, 0.4, 0.4, 0.1);
        this.player.getWorld().spawnParticle(org.bukkit.Particle.END_ROD,
                this.player.getLocation().add(0, 0.5, 0), 6, 0.3, 0.3, 0.3, 0.05);
    }
}
