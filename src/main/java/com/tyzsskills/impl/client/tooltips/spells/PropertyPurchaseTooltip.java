package com.tyzsskills.impl.client.tooltips.spells;

import com.tyzsskills.Settings;
import com.tyzsskills.api.interfaces.ISpell;
import com.tyzsskills.api.records.SpellProperty;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class PropertyPurchaseTooltip extends UITooltip {
    private final ISpell spell;
    private final SpellProperty property;
    private final ClientCache cache;

    private boolean latestShiftState = false;
    private int latestCacheVersion = -1;

    private MutableComponent currentPriceLine;
    private MutableComponent currentDataLine;

    public PropertyPurchaseTooltip(ISpell spell, SpellProperty property) {
        this.spell = spell;
        this.property = property;
        this.cache = ClientCache.get();

        this.addChild(new UIText(0, 0, () -> currentPriceLine));
        this.addChild(new UIText(0, 11, () -> currentDataLine));

        this.withVisibility(Settings.Server.PURCHASE_SYSTEM::get);

        updateData();
    }

    @Override
    public void updatePosition(int parentX, int parentY) {
        updateData();
        super.updatePosition(parentX, parentY);
    }

    //IMPL
    private void updateData() {
        var currentCacheVersion = cache.getVersion();
        var currentShiftState = Screen.hasShiftDown();

        if (latestCacheVersion == currentCacheVersion && latestShiftState == currentShiftState) return;
        latestCacheVersion = currentCacheVersion; latestShiftState = currentShiftState;

        var currentLvl = cache.SPELLS.getPropertyLevel(spell.getId(), property.key());
        var currentSp = cache.METADATA.getSp();

        refreshPriceLine(currentLvl, currentSp);
        refreshDataLines(currentLvl);
    }

    //UTILS
    //==================TEXTS==================
    private void refreshPriceLine(int currentLvl, int currentSp){
        if(currentLvl >= property.getMaximumLevel()){
            currentPriceLine = Component.translatable("gui.tyzs_skills.level_max").withStyle(ChatFormatting.GOLD);
            return;
        }

        var nextPrice = property.getPrice(currentLvl + 1);
        var priceColor = currentSp < nextPrice ? ChatFormatting.RED : ChatFormatting.BLUE;

        currentPriceLine = Component.empty()
                .append(Component.translatable("gui.tyzs_skills.cost"))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(nextPrice + " ").withStyle(priceColor))
                .append(Component.translatable("gui.tyzs_skills.SP").withStyle(priceColor));
    }

    private void refreshDataLines(int currentLvl){
        if (currentLvl >= property.getMaximumLevel()) {
            currentDataLine = Component.empty();
            return;
        }

        var currentStat = currentLvl == 0 ? property.baseValue() : property.getValue(currentLvl);
        var targetedStat = property.getValue(currentLvl + 1);

        var currentLine = property.isCooldown()
                ? property.getFormatedCooldown(currentStat).withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(" " + FormatTools.defaultFloat(currentStat)).withStyle(ChatFormatting.DARK_GRAY);

        var targetedLine = property.isCooldown()
                ? property.getFormatedCooldown(targetedStat).withStyle(ChatFormatting.GREEN)
                : Component.literal(" " + FormatTools.defaultFloat(targetedStat) + " ").withStyle(ChatFormatting.GREEN)
                .append(Component.translatable(property.unit()));

        currentDataLine = Component.empty()
                .append(Component.literal("◆"))
                .append(currentLine)
                .append(Component.literal(" ->"))
                .append(targetedLine);
    }
}
