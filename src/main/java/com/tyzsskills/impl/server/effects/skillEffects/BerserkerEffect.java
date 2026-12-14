package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class BerserkerEffect extends SkillBehavior {
    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                EventPriority.HIGH,
                skill,
                LivingIncomingDamageEvent.class,
                event -> event.getSource().getEntity(),
                this::onPlayerAttack
        );
    }

    private void onPlayerAttack(LivingIncomingDamageEvent event, ServerPlayer player, ISkill skill, int lvl) {
        var healthThresholds = skill.getValueSet("health_threshold");
        if(healthThresholds == null) {
            registerMissingKey(player, skill, "health_threshold");
            return;
        }

        var currentHp = player.getHealth();
        var hpThreshold = player.getMaxHealth() * healthThresholds.getValue(lvl) / 100f;
        if(currentHp > hpThreshold) return;

        var damageBuffs = skill.getValueSet("damage_buff");
        if(damageBuffs == null) {
            registerMissingKey(player, skill, "damage_buff");
            return;
        }

        var damageBonus = damageBuffs.getValue(lvl);
        var finalDamage = event.getAmount() * (1f + (damageBonus/100f));
        event.setAmount(finalDamage);

        notifyClient(player, skill);
    }
}
