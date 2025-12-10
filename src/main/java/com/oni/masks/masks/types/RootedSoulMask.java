package com.oni.masks.masks.types;

import com.oni.masks.abilities.Ability;
import com.oni.masks.abilities.impl.BindingRootsSurgeAbility;
import com.oni.masks.abilities.impl.WallOfFallenTreeAbility;
import com.oni.masks.abilities.impl.PoisonBlossomSporesAbility;
import com.oni.masks.masks.Mask;
import com.oni.masks.masks.MaskType;
import com.oni.masks.OniMasksPlugin;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class RootedSoulMask extends Mask {

    private final OniMasksPlugin plugin = OniMasksPlugin.getInstance();
    private BukkitRunnable nighttimeAuraTask;

    public RootedSoulMask(final Player player) {
        super(MaskType.ROOTED_SOUL, player);
    }

    @Override
    public List<Ability> getAbilities() {
        return List.of(
                new BindingRootsSurgeAbility(this.player),
                new WallOfFallenTreeAbility(this.player),
                new PoisonBlossomSporesAbility(this.player)
        );
    }

    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
                new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false, true)
        );
    }

    @Override
    public void onEquip() {
        // Set max hearts to 15 (30 HP)
        this.player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(30.0);
        this.player.setHealth(30.0);
        this.applyPassiveEffects();
        this.startNighttimeAura();
    }

    @Override
    public void onUnequip() {
        // Restore default max hearts
        this.player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20.0);
        this.removePassiveEffects();
        this.stopNighttimeAura();
    }

    private void startNighttimeAura() {
        this.nighttimeAuraTask = new BukkitRunnable() {
            @Override
            public void run() {
                // Only activate at night
                final long time = player.getWorld().getTime();
                if (time >= 13000 && time <= 23000) {
                    applyNighttimeLifesteal();
                }
            }
        };
        this.nighttimeAuraTask.runTaskTimer(this.plugin, 0L, 200L); // Every 10 seconds
    }

    private void stopNighttimeAura() {
        if (this.nighttimeAuraTask != null) {
            this.nighttimeAuraTask.cancel();
        }
    }

    private void applyNighttimeLifesteal() {
        this.player.getWorld().getNearbyEntities(this.player.getLocation(), 5, 5, 5).forEach(entity -> {
            if (entity instanceof Player && !entity.equals(this.player)) {
                final Player target = (Player) entity;
                if (this.plugin.getTrustManager().canHarm(this.player, target)) {
                    // Deal 2 hearts damage
                    target.damage(4.0, this.player);
                    // Heal self for 2 hearts
                    double newHealth = Math.min(this.player.getHealth() + 4.0, this.player.getAttribute(Attribute.MAX_HEALTH).getValue());
                    this.player.setHealth(newHealth);
                    
                    // Visual feedback
                    target.getWorld().spawnParticle(org.bukkit.Particle.SOUL, target.getLocation().add(0, 1, 0), 10, 0.3, 0.5, 0.3, 0.05);
                }
            }
        });
    }
}
