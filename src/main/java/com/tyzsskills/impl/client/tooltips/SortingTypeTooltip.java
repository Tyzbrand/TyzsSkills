package com.tyzsskills.impl.client.tooltips;

import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.function.Supplier;

public class SortingTypeTooltip extends UITooltip {
    public SortingTypeTooltip(Supplier<Enums.SortingType> type) {
        addChild(new UIText(0, 0, () -> getSortingLine(type.get()))
                .withScale(.87f, Enums.ScalePivot.CENTER));
    }

    private MutableComponent getSortingLine(Enums.SortingType type){
        return switch(type){
            case DEFAULT -> Component.translatable("gui.tyzs_skills.sort.by_default");
            case NAME -> Component.translatable("gui.tyzs_skills.sort.by_name");
            case PRICE -> Component.translatable("gui.tyzs_skills.sort.by_price");
            case LEVEL -> Component.translatable("gui.tyzs_skills.sort.by_level");
        };
    }
}
