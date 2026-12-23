package com.tyzsskills.impl.client.tooltips;

import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class SortingDirectionTooltip extends UITooltip {

    public SortingDirectionTooltip(Supplier<Enums.SortingDirection> direction) {
        var ascending = Component.translatable("gui.tyzs_skills.sort.ascending");
        var descending = Component.translatable("gui.tyzs_skills.sort.descending");

        addChild(new UIText(0, 0, () -> direction.get() == Enums.SortingDirection.ASCENDING ? ascending : descending)
                .withScale(.87f, Enums.ScalePivot.CENTER));
    }

}
