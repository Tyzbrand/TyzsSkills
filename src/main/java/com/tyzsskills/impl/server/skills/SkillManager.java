package com.tyzsskills.impl.server.skills;

import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.events.skills.*;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.model.Context;
import com.tyzsskills.impl.server.Level.LevelManager;
import com.tyzsskills.impl.server.attachments.PlayerData;
import com.tyzsskills.impl.server.effects.GenericEffects;
import com.tyzsskills.impl.server.payloads.UpdatePayloads;
import com.tyzsskills.impl.server.registries.BehaviorRegistry;
import com.tyzsskills.impl.server.sp.SpManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;

@ApiStatus.Internal
public class SkillManager {

    private static final Map<String, Skill> SKILL_COLLECTION = new HashMap<>();
    private static final Map<String, Skill> SKILL_COLLECTION_VIEW = Collections.unmodifiableMap(SKILL_COLLECTION);

    private static final Set<String> SUBSCRIBED_SKILL_BEHAVIORS = new HashSet<>();

    public static final SkillGraph GRAPH = new SkillGraph();

    private static final Context.Player PLAYER_CONTEXT = new Context.Player();
    private static final Context.Skill SKILL_CONTEXT = new Context.Skill();

    //CORE
    private static boolean setSkillLevelInternal(@NotNull ServerPlayer player, @NotNull ISkill skill, int newLevel, boolean syncClient){
        if(newLevel < 0 || newLevel > skill.getMaximumLevel()) return false;
        int oldLvl = getSkillLevel(player, skill);

        if(oldLvl == newLevel) return false;

        player.getData(PlayerData.DATA).setSkillLevel(skill.getId(), newLevel);
        NeoForge.EVENT_BUS.post(new SkillLevelChangeEvent(player, skill, oldLvl, newLevel));
        if(newLevel == 0 && isSkillDeactivated(player, skill)) tryToggleSkillDeactivation(player, skill);

        if(syncClient) PacketDistributor.sendToPlayer(player, new UpdatePayloads.SkillLevelPayload(skill.getId(), newLevel));

        if(skill.getType() == Enums.SkillType.GENERIC || skill.getType() == Enums.SkillType.CUSTOM){
            GenericEffects.applyEffects(skill, player);
        }

        return true;
    }

    //PUBLIC
    public static boolean tryAddSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill, int amount){
        return setSkillLevelInternal(player, skill, getSkillLevel(player, skill) + amount, true);
    }
    public static boolean tryRemoveSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill, int amount){
        return setSkillLevelInternal(player, skill, getSkillLevel(player, skill) - amount, true);
    }
    public static void setSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill, int newLevel){
        setSkillLevelInternal(player, skill, newLevel, true);
    }
    public static void resetSkillLevels(@NotNull ServerPlayer player){
        for(var skill : SKILL_COLLECTION.values()) setSkillLevelInternal(player, skill, 0, false);
    }
    public static boolean tryBuySkill(@NotNull ServerPlayer player, @NotNull ISkill skill) {
        var currentLvl = getSkillLevel(player, skill);

        if(!SkillRules.canBuy(getSkillContext(player, skill), getPlayerContext(player), Settings.Server.PURCHASE_SYSTEM.get()))
            return false;

        var price = skill.getPrices().get(currentLvl);

        var event = new SkillPurchaseEvent.Pre(player, skill, currentLvl, currentLvl + 1);
        NeoForge.EVENT_BUS.post(event);
        if(event.isCanceled()) return false;

        if(price > 0 && !SpManager.tryRemoveSp(player, price)) return false;
        if(!setSkillLevelInternal(player, skill, currentLvl + 1, true)) {
            if(price > 0) SpManager.tryAddSp(player, price);
            return false;
        }

        NeoForge.EVENT_BUS.post(new SkillPurchaseEvent.Post(player, skill, currentLvl, currentLvl + 1));
        return true;
    }
    public static boolean tryBulkBuy(@NotNull ServerPlayer player, @NotNull ISkill skill){
        var currentLvl = player.getData(PlayerData.DATA).getSkillLevel(skill.getId());
        var maxLvl = skill.getMaximumLevel();

        if (currentLvl >= maxLvl) return false;

        var bulkResult = SkillRules.checkBulkBuy(getSkillContext(player, skill), getPlayerContext(player), Settings.Server.PURCHASE_SYSTEM.get());
        if (bulkResult.levelToAdd() > 0) {
            var event = new SkillPurchaseEvent.Pre(player, skill, currentLvl, currentLvl + bulkResult.levelToAdd());
            NeoForge.EVENT_BUS.post(event);
            if(event.isCanceled()) return false;

            var cost = bulkResult.spToWithdraw();
            var newLvl = currentLvl + bulkResult.levelToAdd();

            if(cost > 0 && !SpManager.tryRemoveSp(player, cost)) return false;

            if(!setSkillLevelInternal(player, skill, newLvl, true)) {
                if(cost > 0) SpManager.tryAddSp(player, cost);
                return false;
            }
            NeoForge.EVENT_BUS.post(new SkillPurchaseEvent.Post(player, skill, currentLvl, newLvl));
            return true;
        }
        return false;
    }
    public static boolean tryRefundSkill(@NotNull ServerPlayer player, @NotNull ISkill skill) {
        if(!SkillRules.canRefund(getSkillContext(player, skill), getPlayerContext(player), Settings.Server.REFUND_SYSTEM.get())) return false;

        var currentLvl = player.getData(PlayerData.DATA).getSkillLevel(skill.getId());

        var initialPrice = skill.getPrices().get(currentLvl - 1);
        var refundRate = Settings.Server.REFUND_PERCENTAGE.get() / 100f;
        int finalPrice;

        if(initialPrice == 0) finalPrice = 0;
        else finalPrice = Math.round(initialPrice * refundRate);

        var event = new SkillRefundEvent.Pre(player, skill, currentLvl, currentLvl - 1);
        NeoForge.EVENT_BUS.post(event);
        if(event.isCanceled()) return false;

        if(setSkillLevelInternal(player, skill, currentLvl - 1, true)) {
            if(finalPrice > 0) SpManager.tryAddSp(player, finalPrice);
            NeoForge.EVENT_BUS.post(new SkillRefundEvent.Post(player, skill, currentLvl, currentLvl - 1));
            return true;
        }

        return false;
    }
    public static boolean tryBulkRefund(@NotNull ServerPlayer player, @NotNull ISkill skill){
        int currentLvl = player.getData(PlayerData.DATA).getSkillLevel(skill.getId());
        if (currentLvl <= 0 || currentLvl > skill.getMaximumLevel()) return false;

        var bulkResult = SkillRules.checkBulkRefund(getSkillContext(player, skill), getPlayerContext(player),
                Settings.Server.REFUND_PERCENTAGE.get(), Settings.Server.REFUND_SYSTEM.get());

        if(bulkResult.levelToRemove() > 0){
            var newLvl = currentLvl - bulkResult.levelToRemove();
            var event = new SkillRefundEvent.Pre(player, skill, currentLvl, newLvl);
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) return false;

            if(setSkillLevelInternal(player, skill, newLvl, true)) {
                if (bulkResult.spToRefund() > 0) SpManager.tryAddSp(player, bulkResult.spToRefund());
                NeoForge.EVENT_BUS.post(new SkillRefundEvent.Post(player, skill, currentLvl, newLvl));
                return true;
            }
        }
        return false;
    }
    public static void bookmarkSkill(@NotNull ServerPlayer player, @NotNull ISkill skill){
        var data = player.getData(PlayerData.DATA);

        var isCurrentlyBookmarked = data.isBookmarked(skill.getId());
        var newValue = !isCurrentlyBookmarked;

        data.triggerBookmark(skill.getId());
        PacketDistributor.sendToPlayer(player, new UpdatePayloads.BookmarksPayload(skill.getId(), newValue));

        var event = newValue ? new SkillBookmarkEvent(player, skill) : new SkillUnbookmarkEvent(player, skill);
        NeoForge.EVENT_BUS.post(event);
    }
    public static boolean tryToggleSkillDeactivation(@NotNull ServerPlayer player, @NotNull ISkill skill){
        var isCurrentlyDeactivated = isSkillDeactivated(player, skill);
        if(!isCurrentlyDeactivated && getSkillLevel(player, skill) <= 0) return false;

        if(skill.isPermanent() && !isCurrentlyDeactivated) return false;

        var data = player.getData(PlayerData.DATA);
        var newValue = !isCurrentlyDeactivated;

        var preEvent = !newValue ? new SkillActivationEvent.Pre(player, skill) : new SkillDeactivationEvent.Pre(player, skill);
        NeoForge.EVENT_BUS.post(preEvent);
        if(preEvent.isCanceled()) return false;

        data.triggerDeactivation(skill.getId());
        PacketDistributor.sendToPlayer(player, new UpdatePayloads.DeactivationsPayload(skill.getId(), newValue));

        var postEvent = !newValue ? new SkillActivationEvent.Post(player, skill) : new SkillDeactivationEvent.Post(player, skill);
        NeoForge.EVENT_BUS.post(postEvent);

        if(skill.getType() == Enums.SkillType.GENERIC || skill.getType() == Enums.SkillType.CUSTOM){
            GenericEffects.applyEffects(skill, player);
        }
        return true;
    }

    //API
    public static void registerSkill(@NotNull Skill skill) {
        var preEvent = new SkillLoadEvent.Pre(skill);
        NeoForge.EVENT_BUS.post(preEvent);
        if(preEvent.isCanceled()) return;

        var id = skill.getId();

        var behaviour = BehaviorRegistry.getSkillBehavior(skill);
        if(behaviour != null && !SUBSCRIBED_SKILL_BEHAVIORS.contains(id)){
            behaviour.registerEvent(NeoForge.EVENT_BUS, skill);
            SUBSCRIBED_SKILL_BEHAVIORS.add(id);
        }

        SKILL_COLLECTION.put(skill.getId().toLowerCase(), skill);

        NeoForge.EVENT_BUS.post(new SkillLoadEvent.Post(skill));
    }
    public static void clearSkills() {SKILL_COLLECTION.clear();}
    public static void buildGraph() {GRAPH.build(getServerSkills());}

    //getters
    public static @Nullable ISkill getSkill(@NotNull String skillId){return SKILL_COLLECTION.get(skillId.toLowerCase());}
    public static boolean isSkillLoaded(@NotNull String skillId){return getSkill(skillId) != null;}
    public static boolean isSkillBookmarked(@NotNull ServerPlayer player, @NotNull ISkill skill) {return player.getData(PlayerData.DATA).isBookmarked(skill.getId());}
    public static boolean isSkillDeactivated(@NotNull ServerPlayer player, @NotNull ISkill skill){return player.getData(PlayerData.DATA).isDeactivated(skill.getId());}

    public static @NotNull Context.Player getPlayerContext(@NotNull ServerPlayer player){
        return PLAYER_CONTEXT.updateContext(player, LevelManager.getLevel(player), SpManager.getSP(player), getOwnedSkill(player));
    }
    public static @NotNull Context.Skill getSkillContext(@NotNull ServerPlayer player, @NotNull ISkill skill){
        return SKILL_CONTEXT.updateContext(skill, getSkillLevel(player, skill), GRAPH);
    }

    public static int getSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill) {
        return player.getData(PlayerData.DATA).getSkillLevel(skill.getId());}

    public static @NotNull @UnmodifiableView Map<String, Integer> getOwnedSkill(@NotNull ServerPlayer player){
        return player.getData(PlayerData.DATA).getOwnedSkill();
    }

    public static @NotNull @UnmodifiableView List<String> getBookmarkedSkills(@NotNull ServerPlayer player){return player.getData(PlayerData.DATA).getBookmarks();}
    public static @NotNull @UnmodifiableView List<String> getDeactivatedSkills(@NotNull ServerPlayer player){return player.getData(PlayerData.DATA).getDeactivatedSkills();}

    public static @NotNull Collection<Skill> getServerSkills() {return SKILL_COLLECTION_VIEW.values();}

}