package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.client.active.TagMatchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class VenomousAttackEffect extends SkillBehavior {

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                skill,
                LivingIncomingDamageEvent.class,
                event -> event.getSource().getEntity(),
                this::onPlayerAttack
        );
    }

    private void onPlayerAttack(LivingIncomingDamageEvent event, ServerPlayer player, ISkill skill, int lvl) {
        var values = skill.getValueSet("success_probability");
        if(values == null) {
            registerMissingKey(player, skill, "success_probability");
            return;
        }

        var target = event.getEntity();

        var chancePercentage = values.getValue(lvl);
        if(chancePercentage <= 0f) return;

        if(player.getRandom().nextFloat() < (chancePercentage/100f)){
            if(TagMatchManager.isEntityInList(skill.getSpecificParameters(), "entity_blacklist", target.getType())) return;

            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            notifyClient(player, skill);
        }

    }
}
