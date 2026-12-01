package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Set;

public class ResistanceEffect  extends SkillBehavior {

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                EventPriority.LOW,
                skill,
                LivingIncomingDamageEvent.class,
                LivingIncomingDamageEvent::getEntity,
                this::onIncomingDamage
        );
    }

    private void onIncomingDamage(LivingIncomingDamageEvent event, ServerPlayer player, ISkill skill, int lvl) {
        var damageSource = event.getSource();
        if(damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) return;

        var damageKey = damageSource.typeHolder().unwrapKey().orElse(null);
        if(damageKey == null || EXCLUDED_DAMAGE_TYPES.contains(damageKey)) return;

        var values = skill.getValueSet("damage_resistance");
        if(values == null) {
            registerMissingKey(player, skill, "damage_resistance");
            return;
        }

        var value = values.getValue(lvl);
        if(value <= 0f) return;

        if(value >= 100f){
            event.setCanceled(true);
            return;
        }

        var damageAbsorption = 1f - (value / 100f);
        var newDmg = event.getAmount() * damageAbsorption;
        event.setAmount(newDmg);
    }

    private static final Set<ResourceKey<DamageType>> EXCLUDED_DAMAGE_TYPES = Set.of(
            //Feu
            DamageTypes.IN_FIRE,
            DamageTypes.ON_FIRE,
            DamageTypes.CAMPFIRE,
            DamageTypes.LAVA,
            DamageTypes.HOT_FLOOR,

            //Misc
            DamageTypes.FALL,
            DamageTypes.STALAGMITE,
            DamageTypes.FLY_INTO_WALL,
            DamageTypes.FALLING_BLOCK,
            DamageTypes.FALLING_ANVIL,
            DamageTypes.FALLING_STALACTITE,

            //Environement
            DamageTypes.DROWN,
            DamageTypes.STARVE,
            DamageTypes.DRY_OUT,
            DamageTypes.FREEZE,
            DamageTypes.IN_WALL,
            DamageTypes.CRAMMING,
            DamageTypes.CACTUS,
            DamageTypes.SWEET_BERRY_BUSH,
            DamageTypes.LIGHTNING_BOLT,

            //Effets
            DamageTypes.WITHER,
            NeoForgeMod.POISON_DAMAGE,

            //Technique
            DamageTypes.FELL_OUT_OF_WORLD,
            DamageTypes.OUTSIDE_BORDER,
            DamageTypes.GENERIC_KILL
    );
}
