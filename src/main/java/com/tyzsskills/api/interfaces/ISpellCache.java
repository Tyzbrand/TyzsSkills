package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import com.tyzsskills.api.records.Cooldown;
import com.tyzsskills.api.records.SpellProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.List;
import java.util.Map;

/**
 * Read-only client-side cache for loaded spells and the local player's spell data.
 * @apiNote Requires {@link IClientCache#isReady()} to be {@code true}, otherwise methods throw {@link IllegalStateException}.
 */
public interface ISpellCache {
    /**
     * @param spellId ID of the parent spell.
     * @param propertyKey Key of the targeted property.
     * @return The current cached level of the property, or {@code 0} if not purchased or unknown.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getPropertyLevel(@NotNull String spellId, @NotNull String propertyKey);

    /**
     * @param spellId ID of the targeted spell.
     * @return {@code true} if the spell is currently assigned to a slot, {@code false} otherwise.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    boolean isSpellAssigned(@NotNull String spellId);

    /**
     * @param slot Slot index (1-based).
     * @return {@code true} if no spell is assigned to the specified slot, {@code false} otherwise.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    boolean isSlotFree(int slot);

    /**
     * @return An unmodifiable view mapping slot indices (1-based) to assigned spell IDs.
     * @apiNote May contain slots exceeding the max spell slots.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull @UnmodifiableView Map<Integer, String> getSlots();

    /**
     * @param slot Slot index (1-based).
     * @return The {@link ISpell} assigned to the specified slot, or {@code null} if empty or invalid.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @Nullable ISpell getSpellInSlot(int slot);

    /**
     * @param spellId ID of the targeted spell (case-insensitive).
     * @return The slot index (1-based) containing the spell, or {@code -1} if unassigned.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getSpellSlot(@NotNull String spellId);

    /**
     * @return Maximum number of spell slots available to the local player.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    int getMaxSlots();

    /**
     * @param spellId ID of the targeted spell.
     * @return The active {@link Cooldown} for the spell, or {@code null} if none or expired.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @Nullable Cooldown getSpellCooldown(@NotNull String spellId);

    /**
     * @return An unmodifiable view of cached cooldowns keyed by spell ID.
     * @apiNote May contain expired cooldowns.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull @UnmodifiableView Map<String, Cooldown> getAllCooldowns();

    /**
     * @param spellId ID of the targeted spell (case-insensitive).
     * @return The {@link ISpell} linked to the specified ID, or {@code null} if it doesn't exist.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @Nullable ISpell getSpell(@NotNull String spellId);

    /**
     * @return An unmodifiable view of all loaded spells keyed by their ID.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull @UnmodifiableView Map<String, ISpell> getAllSpells();

    /**
     * @param spellId ID of the targeted spell.
     * @return {@code true} if the local player has purchased the spell, {@code false} otherwise.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    boolean isSpellPurchased(@NotNull String spellId);

    /**
     * @return An unmodifiable view containing the IDs of all spells purchased by the local player.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull @UnmodifiableView List<String> getAllPurchasedSpells();

    /**
     * @param spellId Valid ID of the targeted spell.
     * @return A {@link Context.Spell} representing the cached state of the specified spell.
     * @apiNote Returns a reused {@code MUTABLE} instance. {@code DO NOT} store the reference across calls.
     * @throws NullPointerException if no spell matches the given ID.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull Context.Spell getSpellContext(@NotNull String spellId);

    /**
     * @param property The targeted {@link SpellProperty}.
     * @param spellId ID of the parent spell.
     * @return A {@link Context.Property} representing the cached state of the specified property.
     * @apiNote Returns a reused {@code MUTABLE} instance. {@code DO NOT} store the reference across calls.
     * @throws IllegalStateException If {@link IClientCache#isReady()} isn't {@code true}.
     */
    @NotNull Context.Property getPropertyContext(@NotNull SpellProperty property, @NotNull String spellId);

}
