package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import org.jetbrains.annotations.NotNull;

/**
 * Read-only interface used to access the local player's client-side cache.
 * Only available on the physical client.
 * Always verify {@link #isReady()} before querying cached data.
 */
public interface IClientCache {
    /**
     * @return The current cache version, incremented on every server sync.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getVersion();

    /**
     * @return {@code true} if the client cache is initialized and synchronized with the server, {@code false} otherwise.
     * @apiNote Safe to call before joining a world (e.g. on the title screen or after disconnecting).
     */
    boolean isReady();

    /**
     * @return A {@link Context.Player} representing the local player's current cached state.
     * @apiNote Returns a reused {@code MUTABLE} instance. {@code DO NOT} store the reference across calls.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull Context.Player getPlayerContext();

    /**
     * @return The {@link IMetadataCache} providing access to cached SP, level, XP, and quota data.
     */
    @NotNull IMetadataCache metadata();

    /**
     * @return The {@link ISkillCache} providing access to cached skills and player skill states.
     */
    @NotNull ISkillCache skills();

    /**
     * @return The {@link ISpellCache} providing access to cached spells, slots, properties, and cooldowns.
     */
    @NotNull ISpellCache spells();
}
