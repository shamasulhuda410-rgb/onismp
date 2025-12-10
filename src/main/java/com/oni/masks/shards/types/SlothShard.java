package com.oni.masks.shards.types;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.shards.SinShard;
import com.oni.masks.shards.SinShardType;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public final class SlothShard extends SinShard {
    
    private static final String COOLDOWN_KEY = "sloth_debuff_aura";
    private static final long COOLDOWN_MS = 20000; // 20 seconds
    
    public SlothShard(final Player player) {
        super(SinShardType.Sloth, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of();
    }
    
    @Override
    public void applyAbilityBuffs() {
        // Debuff aura on periodic tick
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        // No AOE effects on ability use for Sloth
    }
    
    @Override
    public void onPeriodicTick() {
        final PlayerDataManager pdm = OniMasksPlugin.getInstance().getPlayerDataManager();
        final PlayerData playerData = pdm.getPlayerData(this.player.getUniqueId());
        
        // Check cooldown
        if (playerData.isAbilityOnCooldown(COOLDOWN_KEY)) {
            return;
        }
        
        // Set cooldown
        playerData.setCooldown(COOLDOWN_KEY, COOLDOWN_MS);
        
        // Spawn gray sloth particles
        this.player.getWorld().spawnParticle(Particle.SMOKE,
                this.player.getLocation().add(0, 1, 0), 30, 5, 5, 5, 0.05);
        
        // Apply debuffs to nearby untrusted players
        for (final Entity entity : this.player.getNearbyEntities(8, 8, 8)) {
            if (entity instanceof Player target && entity != this.player) {
                if (!OniMasksPlugin.getInstance().getTrustManager().canHarm(this.player, target)) {
                    continue;
                }
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1)); // 5 seconds, Slowness II
                target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0)); // 5 seconds, Weakness I
            }
        }
    }
    
    @Override
    public void playParticles() {
        // Gray sloth particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.SMOKE,
                this.player.getLocation().add(0, 1, 0), 8, 0.4, 0.4, 0.4, 0.02);
        this.player.getWorld().spawnParticle(org.bukkit.Particle.SOUL,
                this.player.getLocation().add(0, 0.5, 0), 5, 0.2, 0.2, 0.2, 0.01);
    }
}
