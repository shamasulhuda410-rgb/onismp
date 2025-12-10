package com.oni.masks.sins.types;

import com.oni.masks.abilities.Ability;
import com.oni.masks.abilities.impl.HubrisAbility;
import com.oni.masks.sins.Sin;
import com.oni.masks.sins.SinType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public class HubrisSin extends Sin {

    public HubrisSin(final Player player) {
        super(SinType.HUBRIS, player);
    }

    @Override
    public List<Ability> getAbilities() {
        return List.of(new HubrisAbility(this.player));
    }

    @Override
    public List<PotionEffect> getPassiveEffects() {
        return List.of(
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, true, false),
                new PotionEffect(PotionEffectType.HEALTH_BOOST, Integer.MAX_VALUE, 2, true, false)
        );
    }

    @Override
    public void onEquip() {
        this.player.sendMessage("§e§l[HUBRIS] §7You ascend beyond mortals... feel the godhood coursing through you...");
    }

    @Override
    public void onUnequip() {
        // Remove effects handled by parent class
    }
}
