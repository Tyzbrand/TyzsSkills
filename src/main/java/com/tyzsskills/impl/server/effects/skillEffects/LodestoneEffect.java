package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.Settings;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.server.core.TagMatchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class LodestoneEffect extends SkillBehavior {

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                skill,
                PlayerTickEvent.Post.class,
                PlayerTickEvent.Post::getEntity,
                this::onPlayerTick
        );
    }

    private static final double ITEM_SPEED = .35D;
    private void onPlayerTick(PlayerTickEvent.Post event, ServerPlayer player, ISkill skill, int lvl) {
        if((player.tickCount + player.getId()) % 2 != 0) return;
        if(player.isDeadOrDying() || player.isCrouching()) return;

        var values = skill.getValueSet("block_radius");
        if(values == null){
            registerMissingKey(player, skill, "block_radius");
            return;
        }

        var blockRadiusValue = values.getValue(lvl);
        var blockRadius = (int)blockRadiusValue;
        if(blockRadius <= 0) return;

        var searchBox = player.getBoundingBox().inflate(blockRadius);
        var items = player.level().getEntitiesOfClass(ItemEntity.class, searchBox);

        if(items.isEmpty()) return;

        var targetX = player.getX();
        var targetY = player.getY() + .5D;
        var targetZ = player.getZ();

        var parameters = skill.getSpecificParameters();
        var smoothMovement = Settings.Server.SMOOTH_ITEM_MOVEMENT.get();
        for(var item : items){
            if(item.hasPickUpDelay() || !item.isAlive()) continue;
            if(TagMatchManager.isItemInList(parameters, "item_blacklist", item.getItem())) continue;

            var dx = targetX - item.getX();
            var dy = targetY - item.getY();
            var dz = targetZ - item.getZ();

            var distSqr = dx * dx + dy * dy + dz * dz;

            if (distSqr > .01D) {
                var invDist = 1D / Math.sqrt(distSqr);

                var motionX = dx * invDist * ITEM_SPEED;
                var motionY = dy * invDist * ITEM_SPEED;
                var motionZ = dz * invDist * ITEM_SPEED;

                var currentMotion = item.getDeltaMovement();
                item.setDeltaMovement(
                        currentMotion.x * .5D + motionX,
                        currentMotion.y * .5D + motionY,
                        currentMotion.z * .5D + motionZ
                );
                if(smoothMovement) item.hurtMarked = true;
            }
        }
    }

}
