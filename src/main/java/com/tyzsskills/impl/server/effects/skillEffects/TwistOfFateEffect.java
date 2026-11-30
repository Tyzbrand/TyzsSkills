package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.client.active.TagMatchManager;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TwistOfFateEffect extends SkillBehavior {

    private static final Set<GlobalPos> PROCESSING_CHESTS = ConcurrentHashMap.newKeySet();

    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                skill,
                PlayerInteractEvent.RightClickBlock.class,
                PlayerInteractEvent.RightClickBlock::getEntity,
                this::onRightClickBlock
        );
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event, ServerPlayer player, ISkill skill, int lvl) {
        var pos = event.getPos(); var state = event.getLevel().getBlockState(pos);
        if(!state.hasBlockEntity()) return;

        var blockEntity = player.level().getBlockEntity(pos);
        if (!(blockEntity instanceof RandomizableContainerBlockEntity container)) return;

        if(container.getLootTable() == null) return;

        var values = skill.getValueSet("loot_multiplier");
        if (values == null){
            registerMissingKey(player, skill, "loot_multiplier");
            return;
        }

        var bonusPercentage = values.getValue(lvl);
        if(bonusPercentage <= 0f) return;

        var server = player.getServer();
        if(server == null) return;

        var globalPos = GlobalPos.of(player.level().dimension(), pos);
        if(PROCESSING_CHESTS.contains(globalPos)) return;

        var parameters = skill.getSpecificParameters();
        if (TagMatchManager.isBlockInList(parameters, "container_blacklist", state)) return;

        PROCESSING_CHESTS.add(globalPos);
        server.tell(new TickTask(server.getTickCount() + 1, () -> {
            try{
                if(container.isRemoved()) return;

                var triggered = false;

                var freeSlots = new ArrayList<Integer>();
                for (int i = 0; i < container.getContainerSize(); i++) {
                    if (container.getItem(i).isEmpty()) freeSlots.add(i);
                }
                Collections.shuffle(freeSlots);

                var baseLoot = new ArrayList<ItemStack>();
                for (int i = 0; i < container.getContainerSize(); i++) {
                    ItemStack stack = container.getItem(i);
                    if (!stack.isEmpty()) baseLoot.add(stack.copy());
                }

                for (ItemStack original : baseLoot) {
                    var rawBonus = original.getCount() * (bonusPercentage / 100f);
                    int extraCount = (int) rawBonus;

                    if (player.getRandom().nextFloat() < (rawBonus - extraCount)) extraCount++;
                    if (extraCount <= 0) continue;
                    if(TagMatchManager.isItemInList(parameters, "item_blacklist", original)) continue;

                    while (extraCount > 0 && !freeSlots.isEmpty()) {
                        triggered = true;
                        var toAdd = Math.min(extraCount, original.getMaxStackSize());

                        var bonusStack = original.copy();
                        bonusStack.setCount(toAdd);

                        var targetSlot = freeSlots.removeFirst();
                        container.setItem(targetSlot, bonusStack);

                        extraCount -= toAdd;
                    }
                }
                if (triggered) notifyClient(player, skill);
            }
            finally {
                PROCESSING_CHESTS.remove(globalPos);
            }
        }));
    }
}





