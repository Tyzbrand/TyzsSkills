package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.client.active.TagMatchManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class BackstabEffect extends SkillBehavior {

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
        var target = event.getEntity();
        var dotAngle = player.getLookAngle().dot(target.getLookAngle());
        if(dotAngle <= .5D) return;

        var values = skill.getValueSet("damage_buff");
        if(values == null) {
            registerMissingKey(player, skill, "damage_buff");
            return;
        }

        if(TagMatchManager.isEntityInList(skill.getSpecificParameters(), "entity_blacklist", target.getType())) return;

        var bonusPercentage = 1 + (values.getValue(lvl) / 100f);
        event.setAmount(event.getAmount() * bonusPercentage);
        notifyClient(player, skill);

    }
}
