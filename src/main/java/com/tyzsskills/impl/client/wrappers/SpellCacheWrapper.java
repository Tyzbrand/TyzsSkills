package com.tyzsskills.impl.client.wrappers;

import com.tyzsskills.api.interfaces.ISpell;
import com.tyzsskills.api.interfaces.ISpellCache;
import com.tyzsskills.api.model.Context;
import com.tyzsskills.api.records.Cooldown;
import com.tyzsskills.api.records.SpellProperty;
import com.tyzsskills.impl.client.cache.ClientCache;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.List;
import java.util.Map;

public class SpellCacheWrapper implements ISpellCache {

    @Override
    public int getPropertyLevel(@NotNull String spellId, @NotNull String propertyKey) {
        return ClientCache.get().SPELLS.getPropertyLevel(spellId, propertyKey);
    }

    @Override
    public boolean isSpellAssigned(@NotNull String spellId) {
        return ClientCache.get().SPELLS.isSpellAssigned(spellId);
    }

    @Override
    public boolean isSlotFree(int slot) {
        return ClientCache.get().SPELLS.isSlotFree(slot);
    }

    @Override
    public @NotNull @UnmodifiableView Map<Integer, String> getSlots() {
        return ClientCache.get().SPELLS.getSlots();
    }

    @Override
    public @Nullable ISpell getSpellInSlot(int slot) {
        return ClientCache.get().SPELLS.getSpellInSlot(slot);
    }

    @Override
    public int getSpellSlot(@NotNull String spellId) {
        return ClientCache.get().SPELLS.getSpellSlot(spellId);
    }

    @Override
    public int getMaxSlots() {
        return ClientCache.get().SPELLS.getMaxSlots();
    }

    @Override
    public @Nullable Cooldown getSpellCooldown(@NotNull String spellId) {
        return ClientCache.get().SPELLS.getSpellCooldown(spellId);
    }

    @Override
    public @NotNull @UnmodifiableView Map<String, Cooldown> getAllCooldowns() {
        return ClientCache.get().SPELLS.getAllCooldowns();
    }

    @Override
    public @Nullable ISpell getSpell(@NotNull String spellId) {
        return ClientCache.get().SPELLS.getSpell(spellId);
    }

    @Override
    public @NotNull @UnmodifiableView Map<String, ISpell> getAllSpells() {
        return ClientCache.get().SPELLS.getAllSpells();
    }

    @Override
    public boolean isSpellPurchased(@NotNull String spellId) {
        return ClientCache.get().SPELLS.isSpellPurchased(spellId);
    }

    @Override
    public @NotNull @UnmodifiableView List<String> getAllPurchasedSpells() {
        return ClientCache.get().SPELLS.getAllPurchasedSpells();
    }

    @Override
    public @NotNull Context.Spell getSpellContext(@NotNull String spellId) {
        return ClientCache.get().SPELLS.getSpellContext(spellId);
    }

    @Override
    public @NotNull Context.Property getPropertyContext(@NotNull SpellProperty property, @NotNull String spellId) {
        return ClientCache.get().SPELLS.getPropertyContext(property, spellId);
    }
}
