package com.oni.masks.shards.types;

import com.oni.masks.OniMasksPlugin;
import com.oni.masks.player.PlayerData;
import com.oni.masks.player.PlayerDataManager;
import com.oni.masks.shards.SinShard;
import com.oni.masks.shards.SinShardType;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public final class LustShard extends SinShard {
    
    private static final String COOLDOWN_KEY = "lust_healing_aura";
    private static final long COOLDOWN_MS = 45000; // 45 seconds
    
    public LustShard(final Player player) {
        super(SinShardType.Lust, player);
    }
    
    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
            new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false)
        );
    }
    
    @Override
    public void applyAbilityBuffs() {
        // Healing aura on periodic tick
    }
    
    @Override
    public void removeAbilityBuffs() {
        // No buffs to remove
    }
    
    @Override
    public void onAbilityUse() {
        // No AOE effects on ability use for Lust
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
        
        // Spawn pink healing particles
        this.player.getWorld().spawnParticle(Particle.HEART,
                this.player.getLocation().add(0, 1, 0), 30, 5, 5, 5, 0.1);
        
        // Heal self
        this.healPlayer(this.player);
        
        // Heal nearby trusted players
        for (final Entity entity : this.player.getNearbyEntities(10, 10, 10)) {
            if (entity instanceof Player target) {
                if (OniMasksPlugin.getInstance().getTrustManager().canHelp(this.player, target)) {
                    this.healPlayer(target);
                }
            }
        }
    }
    
    private void healPlayer(final Player target) {
        final double maxHealth = target.getAttribute(Attribute.MAX_HEALTH).getValue();
        final double newHealth = Math.min(target.getHealth() + 10.0, maxHealth); // 5 hearts
        target.setHealth(newHealth);
        
        // Spawn particles on healed player
        target.getWorld().spawnParticle(Particle.HEART, target.getLocation().add(0, 2, 0), 10, 0.5, 0.5, 0.5, 0);
    }
    
    @Override
    public void playParticles() {
        // Pink love particles
        this.player.getWorld().spawnParticle(org.bukkit.Particle.HEART,
                this.player.getLocation().add(0, 1, 0), 8, 0.5, 0.5, 0.5, 0.1);
    }
}
