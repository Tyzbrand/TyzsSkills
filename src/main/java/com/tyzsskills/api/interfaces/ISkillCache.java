package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Map;

/**
 * Read-only client-side cache for loaded skills and the local player's skill data.
 * @apiNote Requires {@link IClientCache#isReady()} to be {@code true}, otherwise methods throw {@link IllegalStateException}.
 */
public interface ISkillCache {

    /**
     * @param skillId Valid ID of the targeted skill (in lowercase).
     * @return The cached skill level, or {@code 0} if not owned or unknown.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getSkillLevel(@NotNull String skillId);

    /**
     * @return An unmodifiable view mapping owned skill IDs to their current levels.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull @UnmodifiableView Map<String, Integer> getOwnedSkills();

    /**
     * @param skillId Valid ID of the targeted skill (in lowercase).
     * @return {@code true} if the skill is bookmarked by the player, {@code false} otherwise.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    boolean isSkillBookMarked(@NotNull String skillId);

    /**
     * @param skillId Valid ID of the targeted skill (in lowercase).
     * @return {@code true} if the skill is currently deactivated by the player, {@code false} otherwise.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    boolean isSkillDeactivated(@NotNull String skillId);

    /**
     * @param skillId ID of the targeted skill.
     * @return The {@link ISkill} with the specified ID, or {@code null} if it doesn't exist.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @Nullable ISkill getSkill(@NotNull String skillId);

    /**
     * @return An unmodifiable view of all loaded skills keyed by their ID.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull @UnmodifiableView Map<String, ISkill> getAllSkills();

    /**
     * @param skillId Valid ID of the targeted skill.
     * @return A {@link Context.Skill} representing the cached state of the specified skill.
     * @apiNote Returns a reused {@code MUTABLE} instance. {@code DO NOT} store the reference across calls.
     * @throws  NullPointerException if no skill matches the given ID.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull Context.Skill getSkillContext(@NotNull String skillId);
}
