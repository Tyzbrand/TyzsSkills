package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.Collections;

public class JinxedEffect extends SkillBehavior {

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
        if(!(event.getEntity() instanceof ServerPlayer target)) return;

        var values = skill.getValueSet("success_probability");
        if(values == null) {
            registerMissingKey(player, skill, "success_probability");
            return;
        }

        var chancePercentage = values.getValue(lvl);
        if(chancePercentage <= 0f) return;

        if(player.getRandom().nextFloat() < (chancePercentage/100f)){
            disruptHotbar(target);
            notifyClient(player, skill);
        }
    }

    private void disruptHotbar(ServerPlayer target){
        var inventory = target.getInventory();
        var hotbarSnapshot = new ArrayList<ItemStack>();

        for(int i = 0; i < 9; i++) hotbarSnapshot.add(inventory.getItem(i).copy());
        Collections.shuffle(hotbarSnapshot);
        for(int i = 0; i < 9; i++) inventory.setItem(i, hotbarSnapshot.get(i));

        target.containerMenu.broadcastChanges();
    }
}
