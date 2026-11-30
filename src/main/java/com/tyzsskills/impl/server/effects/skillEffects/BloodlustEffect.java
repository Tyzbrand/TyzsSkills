package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.client.active.TagMatchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public class BloodlustEffect extends SkillBehavior {

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                skill,
                LivingDeathEvent.class,
                event -> event.getSource().getEntity(),
                this::onPlayerKill
        );
    }


    private void onPlayerKill(LivingDeathEvent event, ServerPlayer player, ISkill skill, int lvl) {
        var target = event.getEntity();
        if(!(target instanceof Enemy)) return;

        var values = skill.getValueSet("health_percentage");
        if (values == null) {
            registerMissingKey(player, skill, "health_percentage");
            return;
        }

        if(TagMatchManager.isEntityInList(skill.getSpecificParameters(), "entity_blacklist", target.getType())) return;

        var targetHealth = target.getMaxHealth();
        var percentage = values.getValue(lvl) / 100f;
        var healthAmount = percentage * targetHealth;

        player.heal(healthAmount);
        notifyClient(player, skill);
    }
}
