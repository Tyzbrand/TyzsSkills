package com.tyzsskills.impl.client.tooltips;

import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class SearchBarTooltip extends UITooltip {
    public SearchBarTooltip(){
        var lineSpace = 11;
        var currentY = 0;

        var line1 = Component.translatable("gui.tyzs_skills.query.header").withStyle(ChatFormatting.BLUE);
        addChild(new UIText(0, currentY, () -> line1));

        var line2 = Component.translatable("gui.tyzs_skills.query.prefixes").withStyle(ChatFormatting.GRAY);
        addChild(new UIText(0, currentY += lineSpace * 2, () -> line2));

        var line3 = Component.literal("@ ").append(Component.translatable("gui.tyzs_skills.query.description")).withStyle(ChatFormatting.DARK_GRAY);
        addChild(new UIText(0, currentY += lineSpace, () -> line3));

        var line4 = Component.literal("# ").append(Component.translatable("gui.tyzs_skills.query.id")).withStyle(ChatFormatting.DARK_GRAY);
        addChild(new UIText(0, currentY + lineSpace, () -> line4));
    }
}
