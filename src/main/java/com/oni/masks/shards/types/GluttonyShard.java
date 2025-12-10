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

public final class GluttonyShard extends SinShard {
    
    public GluttonyShard(final Player player) {
        super(SinShardType.Gluttony, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
            new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0, false, false)
        );
    }
    
    @Override
    public void applyAbilityBuffs() {
        // AOE hunger on ability use
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        // Spawn green decay particles
        this.player.getWorld().spawnParticle(Particle.ITEM_SLIME,
                this.player.getLocation().add(0, 1, 0), 20, 5, 5, 5, 0.1);
        
        // Apply Hunger to nearby untrusted players
        for (final Entity entity : this.player.getNearbyEntities(8, 8, 8)) {
            if (entity instanceof Player target && entity != this.player) {
                if (!OniMasksPlugin.getInstance().getTrustManager().canHarm(this.player, target)) {
                    continue;
                }
                target.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 200, 2)); // 10 seconds, Hunger III
            }
        }
    }
    
    @Override
    public void onPeriodicTick() {
        // No periodic effects for Gluttony
    }
    
    @Override
    public void playParticles() {
        // Slime green gluttony particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.ITEM_SLIME,
                this.player.getLocation().add(0, 1, 0), 10, 0.4, 0.4, 0.4, 0.1);
        this.player.getWorld().spawnParticle(org.bukkit.Particle.GLOW_SQUID_INK,
                this.player.getLocation().add(0, 0.5, 0), 5, 0.2, 0.2, 0.2, 0);
    }
}
