package com.tyzsskills.impl.client.models.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.integration.tyzs_lib.settings.EnumSetting;
import com.tyzsskills.integration.tyzs_lib.ui.models.*;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class EnumRow<E extends Enum<E>> extends SettingRow<EnumSetting<E>> {
    private MutableComponent label;

    private static final UIStyles.ImageStyle RIGHT =
            new UIStyles.ImageStyle(4, 6, 58, 285, Styles.MAIN_TEXTURE);

    private static final UIStyles.ImageStyle LEFT =
            new UIStyles.ImageStyle(4, 6, 53, 285, Styles.MAIN_TEXTURE);


    public EnumRow(int offsetX, int offsetY, EnumSetting<E> setting) {
        super(offsetX, offsetY, setting);
    }

    @Override
    protected void refresh() {
        super.refresh();

        label = Component.literal(FormatTools.title(copy.get().name().toLowerCase()));
    }

    @Override
    protected void build() {
        var local = new UIContainer(176, 3);
        addChild(local);

        local.addChild(new UIBackground(0, 0, 56, 10, () -> BOX));

        //local.addChild(new UIBackgroundButton(0, 0, 10, 10, this::handlePrev, () -> UIStyles.BackgroundStyle.NONE));
        local.addChild(new UIImage(3, 2, () -> LEFT).withScale(.7f, Enums.ScalePivot.CENTER));

        local.addChild(new UIBackgroundButton(10, 0, 36, 10, () -> Boolean.FALSE, () -> UIStyles.BackgroundStyle.NONE));
        local.addChild(new UIText(28, 3, () -> label).withAlignment(Enums.TextAlignment.CENTER).withScale(.5f, Enums.ScalePivot.TOP_LEFT));

        local.addChild(new UIBackgroundButton(46, 0, 10, 10, this::handleNext, () -> UIStyles.BackgroundStyle.NONE));
        local.addChild(new UIImage(49, 2, () -> RIGHT).withScale(.7f, Enums.ScalePivot.CENTER));
    }

    private boolean handlePrev(){return cycle(-1);}
    private boolean handleNext(){return cycle(1);}

    private boolean cycle(int offset){
        var elements = copy.enumClass().getEnumConstants();

        var nextIdx = Math.floorMod(copy.get().ordinal() + offset, elements.length);

        copy.set(elements[nextIdx]);

        markForRefresh();
        return true;
    }
}
