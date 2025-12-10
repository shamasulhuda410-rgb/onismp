package com.oni.masks.masks.types;

import com.oni.masks.abilities.Ability;
import com.oni.masks.abilities.impl.RadiantSpearBarrageAbility;
import com.oni.masks.abilities.impl.DivineSkyfallAbility;
import com.oni.masks.masks.Mask;
import com.oni.masks.masks.MaskType;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public class CorruptingLightMask extends Mask {

    public CorruptingLightMask(final Player player) {
        super(MaskType.CORRUPTING_LIGHT, player);
    }

    @Override
    public List<Ability> getAbilities() {
        return List.of(
                new RadiantSpearBarrageAbility(this.player),
                new DivineSkyfallAbility(this.player)
        );
    }

    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
                new PotionEffect(PotionEffectType.GLOWING, Integer.MAX_VALUE, 0, false, false, true),
                new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false, true),
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false, true),
                new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0, false, false, true)
        );
    }

    @Override
    public void onEquip() {
        // Set max hearts to 15 (30 HP)
        this.player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(30.0);
        this.player.setHealth(30.0);
        this.applyPassiveEffects();
    }

    @Override
    public void onUnequip() {
        // Restore default max hearts
        this.player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20.0);
        this.removePassiveEffects();
    }
}
