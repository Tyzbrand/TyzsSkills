package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.records.SpellProperty;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * Read-only interface used to access spell information.
 */
public interface ISpell {

    @NotNull String getId();

    /**
     * @return The SP cost to unlock the spell.
     */
    int getPrice();

    @NotNull ResourceLocation getIcon();

    /**
     * @return A localization key for the spell's display name.
     */
    @NotNull String getDisplayName();

    /**
     * @return A localization key for the spell's description.
     */
    @NotNull String getDescription();

    /**
     * @param propertyKey Key of the targeted property (case-insensitive).
     * @return The {@link SpellProperty} associated with the key, or {@code null} if not found.
     */
    @Nullable SpellProperty getProperty(@NotNull String propertyKey);

    /**
     * @return An unmodifiable list of all properties registered on this spell.
     */
    @NotNull @Unmodifiable List<SpellProperty> getProperties();
}
