package com.tyzsskills.api.interfaces;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Interface used to manage player and server skills.
 * Client sync is handled automatically when not specified.
 */
public interface ISkillManager {
    /**
     * @return An unmodifiable view of all skills loaded on the server.
     */
    @NotNull @UnmodifiableView Collection<? extends ISkill> getServerSkills();

    //======================SKILL ACTIONS======================
    /**
     * @param skill Valid id of the targeted skill (in lower case).
     * @param newLevel New level to overwrite the current one (must be >= {@code 0})
     * @apiNote If the new level exceeds the skill's max level, the change will fail.
     */
    void setSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill, int newLevel);

    /**
     * Resets all the player skills back to level {@code 0}.
     * @apiNote Works only for loaded skills. Client is not synchronized.
     */
    void resetSkillLevels(@NotNull ServerPlayer player);

    /**
     * @param skill Valid id of the targeted skill (in lowercase).
     * @param amount The amount of levels to add (must be > {@code 0}).
     * @return {@code true} if the addition is successful, {@code false} otherwise.
     * @apiNote If the new level exceeds the skill's max level, the addition will fail.
     */
    boolean tryAddSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill, int amount);

    /**
     * @param skill Valid id of the targeted skill (in lowercase).
     * @param amount The amount of levels to remove (must be > {@code 0}).
     * @return {@code true} if the withdrawal is successful, {@code false} otherwise.
     * @apiNote The player must have sufficient level for the skill.
     */
    boolean tryRemoveSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill, int amount);


    /**
     * Tries to buy a skill according to the rules of the mod (not only a verification).
     * @param skill Valid id of the targeted skill (in lowercase).
     * @return {@code true} if the skill has been purchased, {@code false} otherwise.
     * @apiNote If the process is successful data are handled automatically (sp, skill lvl and stats).
     */
    boolean tryBuySkill(@NotNull ServerPlayer player, @NotNull ISkill skill);


    /**
     * Tries to refund a skill according to the rules of the mod (not only a verification).
     * @param skill Valid id of the targeted skill (in lowercase).
     * @return {@code true} if the skill has been refunded, {@code false} otherwise.
     * @apiNote If the process is successful data are handled automatically (sp, skill lvl, and stats).
     */
    boolean tryRefundSkill(@NotNull ServerPlayer player, @NotNull ISkill skill);

    /**
     * Tries to buy the maximum levels a player can afford, according to the rules of the mod (not only a verification).
     * @param skill Valid id of the targeted skill (in lowercase).
     * @return {@code true} if the bulk has succeeded, {@code false} otherwise.
     * @apiNote If the process is successful data are handled automatically (sp, skill lvl, and stats).
     */
    boolean tryBulkBuy(@NotNull ServerPlayer player, @NotNull ISkill skill);

    /**
     * Tries to refund the skill levels to 0, according to the rules of the mod (not only a verification).
     * @param skill Valid id of the targeted skill (in lowercase).
     * @return {@code true} if the bulk has succeeded, {@code false} otherwise.
     * NOTE: if the process is successful data are handled automatically (sp, skill lvl, and stats).
     */
    boolean tryBulkRefund(@NotNull ServerPlayer player, @NotNull ISkill skill);


    //======================SKILL DATA======================
    /**
     * @param skillId Skill id to check.
     * @return {@code true} if the server skill list contains the skill for the specified id, {@code false} otherwise.
     */
    default boolean isSkillLoaded(@NotNull String skillId){
        return getSkill(skillId) != null;
    }

    /**
     * @param skill Valid id of the targeted skill (in lowercase).
     * @return Targeted skill's level (returns {@code 0} if the skill is invalid).
     */
    int getSkillLevel(@NotNull ServerPlayer player, @NotNull ISkill skill);

    /**
     * @return A copy of the server skill list (contains all loaded skills).
     */
    @NotNull List<ISkill> getSkillList();

    /**
     * @param skillId Valid id of the targeted skill (in lowercase).
     * @return The {@link ISkill} linked to the specified id, or {@code null} if it doesn't exist.
     */
    @Nullable ISkill getSkill(@NotNull String skillId);


    //======================BOOKMARKS======================
    /**
     * Triggers a bookmark if the skill isn't already bookmarked and vice versa.
     * @param skill Valid id of the targeted skill (in lowercase).
     */
    void triggerSkillBookmark(@NotNull ServerPlayer player, @NotNull ISkill skill);

    /**
     * @param skill Valid id of the targeted skill (in lowercase).
     * @return {@code true} if the skill is bookmarked by the player, {@code false} otherwise.
     */
    boolean isSkillBookmarked(@NotNull ServerPlayer player, @NotNull ISkill skill);

    /**
     * @return A copy of player's bookmarks (as a read-only list of skill IDs).
     */
    @NotNull @Unmodifiable List<String> getBookmarkedSkillIDs(@NotNull ServerPlayer player);

    //======================DEACTIVATION======================
    /**
     * Tries to deactivate the skill.
     * @return {@code true} if the state changed, {@code false} otherwise (e.g. skill is permanent or not owned).
     */
    boolean tryToggleSkillDeactivation(@NotNull ServerPlayer player, @NotNull ISkill skill);

    //======================MISC======================
    /**
     * Triggers the skill activation overlay on the client side.
     * Useful for custom events handled outside of standard SkillBehaviors.
     * @param skill The valid ID of the targeted skill used as ref icon (in lowercase).
     */
    void triggerSkillActivationOverlay(@NotNull ServerPlayer player, @NotNull ISkill skill);


}
