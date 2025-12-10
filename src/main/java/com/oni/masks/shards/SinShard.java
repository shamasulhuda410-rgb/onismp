package com.oni.masks.shards;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.List;

@Getter
@RequiredArgsConstructor
public abstract class SinShard {
    
    protected final SinShardType shardType;
    protected final Player player;
    
    public abstract List<PotionEffect> getPassiveEffects();
    public abstract void applyAbilityBuffs();
    public abstract void removeAbilityBuffs();
    public abstract void playParticles();
    
    public abstract void onAbilityUse();
    
    public abstract void onPeriodicTick();
    
    public String getName() {
        return this.shardType.getDisplayName();
    }
    
    public String getMaskNameSuffix() {
        return this.shardType.getMaskNameSuffix();
    }
    
    public void applyPassiveEffects() {
        final List<PotionEffect> effects = this.getPassiveEffects();
        if (effects != null && !effects.isEmpty()) {
            for (final PotionEffect effect : effects) {
                this.player.addPotionEffect(effect);
            }
        }
    }
    
    public void removePassiveEffects() {
        final List<PotionEffect> effects = this.getPassiveEffects();
        if (effects != null && !effects.isEmpty()) {
            for (final PotionEffect effect : effects) {
                this.player.removePotionEffect(effect.getType());
            }
        }
    }
    
    public void onEquip() {
        this.applyPassiveEffects();
        this.applyAbilityBuffs();
    }
    
    public void onUnequip() {
        this.removePassiveEffects();
        this.removeAbilityBuffs();
    }
}
