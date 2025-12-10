package com.oni.masks.shards.types;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.shards.SinShard;
import com.oni.masks.shards.SinShardType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public final class PrideShard extends SinShard {
    
    public PrideShard(final Player player) {
        super(SinShardType.Pride, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of();
    }
    
    @Override
    public void applyAbilityBuffs() {
        // Pride shard deals +2 hearts armor-piercing damage on ability use
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        // This is handled in the ability execution - adds 4.0 damage (2 hearts)
    }
    
    @Override
    public void onPeriodicTick() {
        // No periodic effects for Pride
    }
    
    @Override
    public void playParticles() {
        // Purple royal particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.END_ROD,
                this.player.getLocation().add(0, 1.5, 0), 8, 0.4, 0.4, 0.4, 0.1);
        this.player.getWorld().spawnParticle(org.bukkit.Particle.DRAGON_BREATH,
                this.player.getLocation().add(0, 1, 0), 6, 0.3, 0.3, 0.3, 0.02);
    }
}
