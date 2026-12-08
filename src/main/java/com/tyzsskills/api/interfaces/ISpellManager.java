package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import com.tyzsskills.api.records.Cooldown;
import com.tyzsskills.api.records.SpellProperty;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Interface used to access server-side spells and player spell progression data (purchases, properties, slots, and cooldowns).
 */
public interface ISpellManager {
    /**
     * @return An unmodifiable view of all spells loaded on the server.
     */
    @NotNull @UnmodifiableView Collection<? extends ISpell> getServerSpells();

    /**
     * @param spellId Valid ID of the targeted spell (case-insensitive).
     * @return The {@link ISpell} linked to the specified ID, or {@code null} if it doesn't exist.
     */
    @Nullable ISpell getSpell(@NotNull String spellId);

    /**
     * @param spellId Spell ID to check.
     * @return {@code true} if the server has a loaded spell for the specified ID, {@code false} otherwise.
     */
    default boolean isSpellLoaded(@NotNull String spellId){
        return this.getSpell(spellId) != null;
    }

    /**
     * @return {@code true} if the player has purchased the specified spell, {@code false} otherwise.
     */
    boolean isSpellPurchased(@NotNull ServerPlayer player, @NotNull ISpell spell);

    /**
     * @return {@code true} if the specified spell is currently assigned to one of the player's slots, {@code false} otherwise.
     */
    boolean isSpellAssigned(@NotNull ServerPlayer player, @NotNull ISpell spell);

    /**
     * @param slot Slot index (1-based).
     * @return {@code true} if the slot is valid and has no spell assigned, {@code false} otherwise.
     */
    boolean isSlotFree(@NotNull ServerPlayer player, int slot);

    /**
     * @param slot Slot index (1-based).
     * @return The ID of the spell assigned to the specified slot, or {@code ""} if empty.
     */
    @NotNull String getSpellInSlot(@NotNull ServerPlayer player, int slot);

    /**
     * @return Maximum number of spell slots available to the player.
     */
    int getMaxSlots(@NotNull ServerPlayer player);

    /**
     * @return An unmodifiable view mapping full property IDs ({@code spellId:propertyKey}) to their current levels.
     */
    @NotNull @UnmodifiableView Map<String, Integer> getPlayerProperties(@NotNull ServerPlayer player);

    /**
     * @return An unmodifiable view containing the IDs of all spells purchased by the player.
     */
    @NotNull @UnmodifiableView List<String> getPlayerSpells(@NotNull ServerPlayer player);

    /**
     * @return An unmodifiable view mapping slot indices (1-based) to assigned spell IDs.
     * @apiNote May contain slots exceeding max spell slots.
     */
    @NotNull @UnmodifiableView Map<Integer, String> getPlayerSlots(@NotNull ServerPlayer player);

    /**
     * @return The current level of the specified property, or {@code 0} if the parent spell is not purchased.
     */
    int getPropertyLevel(@NotNull ServerPlayer player, @NotNull SpellProperty property);

    /**
     * @return The active {@link Cooldown} for the specified spell, or {@code null} if none or expired.
     */
    @Nullable Cooldown getSpellCooldown(@NotNull ServerPlayer player, @NotNull ISpell spell);

    /**
     * @return An unmodifiable view of the player's cooldowns keyed by spell ID.
     * @apiNote May still contain expired cooldowns.
     */
    @NotNull @UnmodifiableView Map<String, Cooldown> getPlayerCooldowns(@NotNull ServerPlayer player);

    /**
     * @return A {@link Context.Spell} representing the player's current state for the specified spell.
     * @apiNote Returns a reused {@code MUTABLE} instance. {@code DO NOT} store the reference across calls.
     */
    @NotNull Context.Spell getSpellContext(@NotNull ServerPlayer player, @NotNull ISpell spell);

    /**
     * @return A {@link Context.Property} representing the player's current state for the specified property.
     * @apiNote Returns a reused {@code MUTABLE} instance. {@code DO NOT} store the reference across calls.
     */
    @NotNull Context.Property getPropertyContext(@NotNull ServerPlayer player, @NotNull SpellProperty property);
}
