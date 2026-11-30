package com.tyzsskills.api.model;

import com.tyzsskills.api.interfaces.ISpell;
import com.tyzsskills.impl.server.core.ErrorManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public abstract class SpellBehavior {
    public abstract boolean onSpellCast(@NotNull ServerPlayer player, @NotNull ISpell spell);

    protected final void registerMissingProperty(@NotNull ServerPlayer player, @NotNull ISpell spell, @NotNull String propertyKey){
        var error = Component.literal("Missing '"+ propertyKey + "' property for spell : [" + spell.getId() + "]");
        ErrorManager.printDynamicError(player, error);
    }
}
