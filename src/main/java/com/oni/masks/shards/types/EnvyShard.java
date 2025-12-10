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

public final class EnvyShard extends SinShard {
    
    public EnvyShard(final Player player) {
        super(SinShardType.Envy, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
            new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 0, false, false),
            new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false)
        );
    }
    
    @Override
    public void applyAbilityBuffs() {
        // AOE Darkness on ability use
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        // Spawn green corruption particles
        this.player.getWorld().spawnParticle(Particle.WITCH,
                this.player.getLocation().add(0, 1, 0), 20, 3, 3, 3, 0.1);
        
        // Apply Darkness to nearby untrusted players
        for (final Entity entity : this.player.getNearbyEntities(8, 8, 8)) {
            if (entity instanceof Player target && entity != this.player) {
                if (!OniMasksPlugin.getInstance().getTrustManager().canHarm(this.player, target)) {
                    continue;
                }
                target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 200, 0)); // 10 seconds
            }
        }
    }
    
    @Override
    public void onPeriodicTick() {
        // No periodic effects for Envy
    }
    
    @Override
    public void playParticles() {
        // Green envy particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER,
                this.player.getLocation().add(0, 1, 0), 8, 0.4, 0.4, 0.4, 0.05);
        this.player.getWorld().spawnParticle(org.bukkit.Particle.WITCH,
                this.player.getLocation().add(0, 0.5, 0), 5, 0.2, 0.2, 0.2, 0);
    }
}
