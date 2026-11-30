package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.client.active.TagMatchManager;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;

public class ShepherdsBlessingEffect extends SkillBehavior {

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                skill,
                BabyEntitySpawnEvent.class,
                BabyEntitySpawnEvent::getCausedByPlayer,
                this::onBabySpawn
        );
    }

    private void onBabySpawn(BabyEntitySpawnEvent event, ServerPlayer player, ISkill skill, int lvl) {
        if(!(event.getChild() instanceof AgeableMob baby)) return;

        var server = player.getServer();
        if(server == null) return;

        var values = skill.getValueSet("growth_speed");
        if(values == null) {
            registerMissingKey(player, skill, "growth_speed");
            return;
        }

        var speedBonus = values.getValue(lvl);
        if(speedBonus <= 0f) return;

        var factor = 1f + (speedBonus / 100f);

        if(TagMatchManager.isEntityInList(skill.getSpecificParameters(), "entity_blacklist", event.getChild().getType())) return;

        server.tell(new TickTask(server.getTickCount() + 1, () -> {
            if(!baby.isAlive()) return;

            var newAge = (int)(-24000 / factor);
            baby.setAge(newAge);

            notifyClient(player, skill);
        }));
    }
}
