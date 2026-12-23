package com.tyzsskills.impl.client.tooltips.spells;

import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.interfaces.ISpell;
import com.tyzsskills.api.tools.ColorTools;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.server.registries.TagRegistry;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIImage;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import com.tyzsskills.integration.tyzs_lib.ui.records.UITexture;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;


public class SpellTooltip extends UITooltip {
    private final ClientCache cache;
    private final ISpell spell;

    private int latestCacheVersion = -1;
    private boolean lastExtendedState;

    private final UITexture spellIcon;
    private final UIContainer tagContainer;

    private MutableComponent title;
    private MutableComponent description;
    private MutableComponent properties;
    private MutableComponent fullBodyText;

    //region STYLES
    private static final UIStyles.BackgroundStyle ASSIGNED_BG =
            new UIStyles.BackgroundStyle(TagRegistry.ASSIGNED.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.ASSIGNED.color()), Enums.BorderType.OUTER));

    private static final UIStyles.BackgroundStyle UNASSIGNED_BG =
            new UIStyles.BackgroundStyle(TagRegistry.UNASSIGNED.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.UNASSIGNED.color()), Enums.BorderType.OUTER));

    private static final UIStyles.BackgroundStyle LOCKED_BG =
            new UIStyles.BackgroundStyle(TagRegistry.LOCKED.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.LOCKED.color()), Enums.BorderType.OUTER));

    private static final UIStyles.ImageStyle SLOT =
            new UIStyles.ImageStyle(32, 32, 96, 346, Styles.MAIN_TEXTURE);
    //endregion

    public SpellTooltip(ISpell spell){
        super(() -> Styles.TOOLTIP);
        this.spell = spell;

        spellIcon = new UITexture(spell.getIcon(), 16, 16);

        tagContainer = new UIContainer(40 ,22);
        this.addChild(tagContainer);

        cache = ClientCache.get();

        updateData();

        this.addChild(new UIImage(2, 2, () -> SLOT));
        this.addChild(new UIImage(10, 10, 16, 16, () -> spellIcon)
                .withShadow(2f)
                .withScale(1.27f, Enums.ScalePivot.CENTER));

        var titleText = new UIText(38, 5, () -> title)
                .withScale(1.2f, Enums.ScalePivot.TOP_LEFT);

        titleText.updatePosition(0, 0);
        tagContainer.updatePosition(0, 0);

        var titleRight = titleText.getVisualX() + titleText.getVisualWidth();
        var tagRight = tagContainer.getVisualX() + tagContainer.getVisualWidth();
        var headerRight = Math.round(Math.max(tagRight, titleRight));

        var wrapWidth = Math.max(headerRight - 2, 140);

        this.addChild(titleText);
        this.addChild(new UIText(2, 40, () -> fullBodyText, true)
                .withWrapWidth(wrapWidth));
    }

    @Override
    public void updatePosition(int parentX, int parentY) {
        updateData();
        super.updatePosition(parentX, parentY);
    }

    //UPDATES
    private void updateData(){
        var currentCacheVersion = cache.getVersion();
        var isExtended = Settings.Client.EXTEND_TOOLTIPS.get() || Screen.hasShiftDown();

        var cacheChanged = currentCacheVersion != latestCacheVersion;
        var extendChanged = isExtended != lastExtendedState;

        if(!cacheChanged && !extendChanged) return;

        if(cacheChanged){
            latestCacheVersion = currentCacheVersion;

            title = Component.translatable(spell.getDisplayName()).withStyle(ChatFormatting.DARK_PURPLE);
            updateTags();

            description = Component.translatable(spell.getDescription()).withStyle(ChatFormatting.GRAY);
        }

        lastExtendedState = isExtended;

        updateProperties();
        fullBodyText = Component.empty().append(description).append("\n\n").append(properties);
    }

    //IMPL
    private void updateProperties(){
        if(!lastExtendedState){
            properties = Component.translatable("gui.tyzs_skills.hold_properties").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
            return;
        }

        var tempComponent = Component.literal("◆").append(Component.translatable("gui.tyzs_skills.properties")).append(Component.literal(":")).withStyle(ChatFormatting.BLUE);

        for(var property : spell.getProperties()){
            var propertyLabel = Component.empty()
                    .append(Component.literal("- "))
                    .append(Component.translatable(property.displayName()))
                    .append(Component.literal(":"))
                    .withStyle(ChatFormatting.GRAY);


            var value = property.getValue(cache.SPELLS.getPropertyLevel(spell.getId(), property.key()));
            MutableComponent valueLabel = property.isCooldown()
                    ? property.getFormatedCooldown(value).withStyle(ChatFormatting.GREEN)
                    : Component.empty()
                        .append(Component.literal(" " + FormatTools.defaultFloat(value)).withStyle(ChatFormatting.GREEN))
                        .append(Component.literal(" "))
                        .append(Component.translatable(property.unit()).withStyle(ChatFormatting.GREEN));


            tempComponent.append("\n").append(propertyLabel).append(valueLabel);
        }
        properties = tempComponent;
    }

    private void updateTags(){
        tagContainer.clear();

        var assigned = Component.translatable(TagRegistry.ASSIGNED.displayName());
        var UNASSIGNED = Component.translatable(TagRegistry.UNASSIGNED.displayName());
        var LOCKED = Component.translatable(TagRegistry.LOCKED.displayName());

        var scale = .57f;

        var isPurchased = cache.SPELLS.isSpellPurchased(spell.getId());
        var isAssigned = cache.SPELLS.isSpellAssigned(spell.getId());

        var text = isPurchased ? isAssigned ? assigned : UNASSIGNED : LOCKED;
        var bgStyle = isPurchased ? isAssigned ? ASSIGNED_BG : UNASSIGNED_BG : LOCKED_BG;

        var stateText = new UIText(0, 0, () -> text)
                .withBackground(() -> bgStyle)
                .withScale(scale, Enums.ScalePivot.TOP_LEFT);

        tagContainer.addChild(stateText);
    }

}
