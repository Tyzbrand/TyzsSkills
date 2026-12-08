package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.records.LevelData;
import org.jetbrains.annotations.NotNull;

/**
 * Read-only client-side cache for the local player's progression metadata (SP, level, XP, and quotas).
 * @apiNote Requires {@link IClientCache#isReady()} to be {@code true}, otherwise methods throw {@link IllegalStateException}.
 */
public interface IMetadataCache {
    /**
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getSp();

    /**
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getLevel();

    /**
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    float getXp();

    /**
     * @return The {@link LevelData} (XP goal and SP reward) for the player's current level.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull LevelData getLevelData();

    /**
     * @return The SP reward granted upon completing the current level.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    default int spReward(){return getLevelData().reward();}

    /**
     * @return The amount of XP needed to complete the current level.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    default float xpGoal(){return getLevelData().goal();}

    /**
     * @return Amount of SP earned during the current quota reset interval.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getSpQuota();

    /**
     * @return Amount of XP earned during the current quota reset interval.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    float getXpQuota();
}
