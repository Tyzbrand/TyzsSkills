package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import com.tyzsskills.api.records.Cooldown;
import com.tyzsskills.api.records.SpellProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.List;
import java.util.Map;

public interface ISpellCache {
    int getPropertyLevel(@NotNull String spellId, @NotNull String propertyKey);

    boolean isSpellAssigned(@NotNull String spellId);

    boolean isSlotFree(int slot);

    @NotNull @UnmodifiableView Map<Integer, String> getSlots();

    @Nullable ISpell getSpellInSlot(int slot);

    int getSpellSlot(@NotNull String spellId);

    int getMaxSlots();

    @Nullable Cooldown getSpellCooldown(@NotNull String spellId);

    @NotNull @UnmodifiableView Map<String, Cooldown> getAllCooldowns();

    @Nullable ISpell getSpell(@NotNull String spellId);

    @NotNull @UnmodifiableView Map<String, ISpell> getAllSpells();

    boolean isSpellPurchased(@NotNull String spellId);

    @NotNull @UnmodifiableView List<String> getAllPurchasedSpells();

    @NotNull Context.Spell getSpellContext(@NotNull String spellId);

    @NotNull Context.Property getPropertyContext(@NotNull SpellProperty property, @NotNull String spellId);


}
