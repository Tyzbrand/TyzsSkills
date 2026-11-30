package com.tyzsskills.impl.server.effects.skillEffects;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.SkillBehavior;
import com.tyzsskills.impl.client.active.TagMatchManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.Collections;

public class SparePartsEffect extends SkillBehavior {
    @Override
    public void registerEvent(IEventBus eventBus, ISkill skill) {
        registerAction(
                eventBus,
                skill,
                PlayerEvent.ItemCraftedEvent.class,
                PlayerEvent.ItemCraftedEvent::getEntity,
                this::onItemCrafted
        );
    }

    private void onItemCrafted(PlayerEvent.ItemCraftedEvent event, ServerPlayer player, ISkill skill, int lvl) {
        var parameters = skill.getSpecificParameters();

        var container = event.getInventory();
        var ingredientCount = 0;
        var allIdentical = true;

        Item firstIngredientType = null;

        for (int i = 0; i < container.getContainerSize(); i++) {
            var ingredient = container.getItem(i);
            if (ingredient.isEmpty()) continue;

            ingredientCount++;

            if (firstIngredientType == null) firstIngredientType = ingredient.getItem();
            else if (firstIngredientType != ingredient.getItem()) allIdentical = false;
        }

        if(ingredientCount <= 1) return;
        if((ingredientCount == 4 || ingredientCount == 9) && allIdentical) return;
        if(allIdentical && event.getCrafting().is(firstIngredientType)) return;

        var values = skill.getValueSet("refund_chance");
        if (values == null) {
            registerMissingKey(player, skill, "refund_chance");
            return;
        }

        var maxMaterials = skill.getValueSet("max_materials");
        if(maxMaterials == null){
            registerMissingKey(player, skill, "max_materials");
            return;
        }

        var chance = values.getValue(lvl);
        var maxRefunds = (int) maxMaterials.getValue(lvl);
        if(chance <= 0f || maxRefunds <= 0) return;

        if(TagMatchManager.isItemInList(parameters, "product_blacklist", event.getCrafting())) return;

        var refundedCount = 0;
        var validSlots = new ArrayList<Integer>();

        for (int i = 0; i < container.getContainerSize(); i++) {
            var ingredient = container.getItem(i);
            if(!isEligibleForRefund(ingredient, parameters)) continue;
            validSlots.add(i);
        }

        if(validSlots.isEmpty()) return;
        Collections.shuffle(validSlots);

        for (int slot : validSlots) {
            if (refundedCount >= maxRefunds) break;

            if (player.getRandom().nextFloat() < (chance / 100f)) {
                var ingredient = container.getItem(slot);
                var refundedItem = new ItemStack(ingredient.getItem(), 1);

                var drop = new ItemEntity(player.level(),
                        player.getX(),
                        player.getEyeY() - 0.2,
                        player.getZ(),
                        refundedItem
                );

                var look = player.getLookAngle();
                drop.setDeltaMovement(look.x * 0.3, (look.y * 0.3) + 0.1, look.z * 0.3);
                drop.setPickUpDelay(20);
                player.level().addFreshEntity(drop);

                refundedCount++;
            }
        }

        if(refundedCount > 0) notifyClient(player, skill);
    }

    //Utils
    private boolean isEligibleForRefund(ItemStack ingredient, CompoundTag parameters) {
        if (ingredient.isEmpty() || ingredient.getItem().hasCraftingRemainingItem(ingredient)) return false;
        if (ingredient.isDamaged() || !ingredient.isComponentsPatchEmpty()) return false;
        return !TagMatchManager.isItemInList(parameters, "ingredient_blacklist", ingredient);
    }
}
