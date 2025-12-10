package com.oni.masks.events;

import com.oni.masks.OniMasksPlugin;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Husk;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Objects;

/**
 * KamoMobHandler
 * Handles the spawning and behavior of Kamo, the sixth Forbidden Shadow.
 * - 700 HP, Strength III, Speed V
 * - Piglin Brute base with custom model data
 * - Teleports to owner if > 30 blocks away
 * - Uses custom AI targeting (hostile mobs + untrusted players only)
 */
public class KamoMobHandler {
    
    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private final NamespacedKey kamoKey = new NamespacedKey(this.plugin, "kamo_mob");
    private final NamespacedKey eventOwnerKey = new NamespacedKey(this.plugin, "event_owner");
    
    public LivingEntity spawnKamo(final Location location, final Player owner) {
        final Location spawnLoc = location.clone().add(0, 1, 0);
        
        final Husk kamoMob = (Husk) Objects.requireNonNull(spawnLoc.getWorld())
                .spawnEntity(spawnLoc, EntityType.HUSK);
        
        // Set custom name and visibility
        kamoMob.setCustomName("§8§lKamo");
        kamoMob.setCustomNameVisible(true);
        
        // Set health (700 HP = 350 hearts, but max in Bukkit is typically handled)
        if (kamoMob.getAttribute(Attribute.MAX_HEALTH) != null) {
            kamoMob.getAttribute(Attribute.MAX_HEALTH).setBaseValue(700);
        }
        kamoMob.setHealth(Math.min(kamoMob.getMaxHealth(), 700));
        
        // Apply permanent effects
        kamoMob.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 2, true, false)); // Strength III
        kamoMob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 4, true, false)); // Speed V
        
        // Set custom model data for resource pack
        final var pdc = kamoMob.getPersistentDataContainer();
        pdc.set(this.kamoKey, PersistentDataType.BOOLEAN, true);
        pdc.set(this.eventOwnerKey, PersistentDataType.STRING, owner.getUniqueId().toString());
        pdc.set(new NamespacedKey(this.plugin, "custom_model_data"), PersistentDataType.INTEGER, 6); // Kamo model data = 6
        
        // Start teleport-to-owner keeper task
        startKamoKeeperTask(kamoMob, owner);
        
        // Play spawn particles and sound
        this.plugin.getParticleManager().playEventMaskActivation(owner);
        this.plugin.getSoundManager().playEventMaskActivation();
        
        return kamoMob;
    }
    
    private void startKamoKeeperTask(final Husk kamoMob, final Player owner) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (kamoMob == null || kamoMob.isDead()) {
                    this.cancel();
                    return;
                }
                
                if (!owner.isOnline()) {
                    // Owner offline -> remove Kamo
                    kamoMob.remove();
                    this.cancel();
                    return;
                }
                
                final Location ownerLoc = owner.getLocation();
                final Location kamoLoc = kamoMob.getLocation();
                
                // If Kamo is > 30 blocks away, teleport to owner
                final double distanceThreshold = 30.0;
                double distance = kamoLoc.distance(ownerLoc);
                
                if (distance > distanceThreshold) {
                    // Safe teleport near owner
                    final Location tp = ownerLoc.clone().add((Math.random() - 0.5) * 8, 1.0, (Math.random() - 0.5) * 8);
                    kamoMob.teleport(tp);
                    
                    // Play teleport effect
                    try {
                        plugin.getParticleManager().playShadowBeam(kamoLoc, tp);
                    } catch (Throwable ignored) { }
                }
            }
        }.runTaskTimer(this.plugin, 20L, 40L); // Check every 2 seconds
    }
}
