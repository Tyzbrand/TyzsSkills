package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.records.Modifier;
import com.tyzsskills.api.records.SkillTag;
import com.tyzsskills.api.records.ValueSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * ReadOnly interface used to access skill information.
 */
public interface ISkill {

    @NotNull String getId();

    /**
     * @return The maximum level this skill can reach.
     */
    int getMaximumLevel();

    /**
     * @return An Unmodifiable view of prices (1st price in the list is the price from lvl 0 to lvl 1).
     */
    @NotNull @UnmodifiableView List<Integer> getPrices();

    /**
     * Gets the skill price to buy the specified level.
     * This represents the price for a single upgrade (from level - 1 to the specified level),
     * NOT the cumulative total cost from the actual player level to the targeted level.
     * @param lvl The Targeted level.
     * @return The SP cost required to unlock the specified level.
     */
    int getPrice(int lvl);


    /**
     * @return The {@link Enums.SkillType} of the skill ({@code GENERIC}, {@code CUSTOM} or {@code IMMUTABLE}).
     */
    Enums.SkillType getType();

    /**
     * @return The category ID this skill belongs to.
     */
    String getCategory();


    @NotNull ResourceLocation getIcon();

    /**
     * @return a localization key
     */
    @NotNull String getDisplayName();

    /**
     * @return a localization key
     */
    @NotNull String getDescription();


    /**
     * Retrieves all registered value sets for this skill
     * @return A map view where the key is the ValueSet ID
     * and the value is the corresponding {@link ValueSet} object
     */
    @NotNull @UnmodifiableView Map<String, ValueSet> getValues();

    /**
     * Gets a specific value set by its ID
     * @param key The unique ID of the value set (as defined in your JSON data)
     * @return The {@link ValueSet} associated with the key if found
     */
    @Nullable ValueSet getValueSet(@NotNull String key);

    /**
     * Returns a vew of all modifiers affected by the skill
     * @return A {@link List} of {@link Modifier} objects
     */
    @NotNull @UnmodifiableView List<Modifier> getModifiers();


    /**
     * Gets all skill incompatibilities.
     * @return A list containing all incompatible skill ids. If there are no incompatibilities, return an empty list.
     */
    @NotNull @UnmodifiableView List<String> getRawIncompatibilities();

    /**
     * @return An unmodifiable map of prerequisite skill IDs to their required minimum levels.
     */
    @NotNull @UnmodifiableView Map<String, Integer> getRawPrerequisites();

    /**
     * @return An unmodifiable list of {@link SkillTag}s attached to this skill.
     */
    @NotNull @UnmodifiableView List<SkillTag> getTags();

    /**
     * @return {@code true} if players are allowed to purchase this skill, {@code false} otherwise.
     */
    boolean isPurchasable();

    /**
     * @return {@code true} if players are allowed to refund this skill, {@code false} otherwise.
     */
    boolean isRefundable();

    /**
     * @return {@code true} if the skill is displayed in the skill menu, {@code false} otherwise.
     * @apiNote A skill is always visible if its level > 0.
     */
    boolean isVisible();

    /**
     * @return {@code true} if the skill cannot be deactivated once owned, {@code false} otherwise.
     */
    boolean isPermanent();

    /**
     * @return {@code true} if this skill has a tag matching the specified tag ID.
     */
    default boolean hasTag(@NotNull String tagId){return getTags().stream().anyMatch(tag -> tag.is(tagId));}

    /**
     * @return {@code true} if this skill has the specified {@link SkillTag}.
     */
    default boolean hasTag(@NotNull SkillTag tag){return hasTag(tag.id());}

    /**
     * Gets the global player level required to purchase this skill.
     * @return The level requirement for the skill, {@code 0} if the skill doesn't have one.
     */
    int getRequiredLevel();

    /**
     * @return Custom skill-specific parameters.
     */
    @NotNull CompoundTag getSpecificParameters();

}
