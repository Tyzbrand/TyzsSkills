package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.Enums;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Interface used to manage core mod operations (reload, player reset, synchronization, and repair).
 * Client sync is handled automatically when not specified.
 */
public interface ICore {

    /**
     * Reloads all server-side mod data (settings, skills, spells, XP values...).
     * @apiNote Automatically repairs and resynchronizes all connected players.
     */
    void reloadServer(@NotNull MinecraftServer server);

    /**
     * Triggers a client-side reload for the specified player.
     */
    void reloadClient(@NotNull ServerPlayer player);

    /**
     * Triggers a client-side reload for all connected players.
     */
    default void reloadAllClients(@NotNull MinecraftServer server){
        for(var player : server.getPlayerList().getPlayers()) reloadClient(player);
    }

    /**
     * Resets a specific part of the player's mod data.
     * @param resetType The {@link Enums.ResetType} defining which data to reset
     * ({@code ALL}, {@code METADATA}, {@code SKILLS}, {@code SPELLS}, {@code STATS}, {@code QUOTAS}).
     */
    void resetPlayer(@NotNull ServerPlayer player, @NotNull Enums.ResetType resetType);

    /**
     * Resets all mod data for the specified player.
     */
    default void resetPlayer(@NotNull ServerPlayer player){
        resetPlayer(player, Enums.ResetType.ALL);
    }

    /**
     * Forces a full server-to-client data synchronization for the specified player.
     * @apiNote Useful after methods that don't automatically synchronize the client.
     */
    void syncPlayer (@NotNull ServerPlayer player);

    /**
     * Forces a full server-to-client data synchronization for all connected players.
     */
    default void syncAllPlayers(@NotNull MinecraftServer server){
        for(var player : server.getPlayerList().getPlayers()) syncPlayer(player);
    }

    /**
     * Checks and fixes inconsistencies in the player's progression data
     * (pending level-ups, attribute restoration, invalid skill prerequisites/incompatibilities/max levels,
     * invalid slot assignments...).
     */
    void repairPlayer(@NotNull ServerPlayer player);

    /**
     * Checks and fixes inconsistencies progression data for all connected players
     * (pending level-ups, attribute restoration, invalid skill prerequisites/incompatibilities/max levels,
     * invalid slot assignments...).
     */
    default void repairAllPlayers(@NotNull MinecraftServer server){
        for(var player : server.getPlayerList().getPlayers()) repairPlayer(player);
    }
}
