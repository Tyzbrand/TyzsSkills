package com.tyzsskills.impl.client.models.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.impl.client.screen.SettingMenu;
import com.tyzsskills.integration.tyzs_lib.settings.EnumSetting;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIBackgroundButton;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class EnumRow<E extends Enum<E>> extends SettingRow<EnumSetting<E>> {
    private MutableComponent label;

    public EnumRow(int offsetX, int offsetY, EnumSetting<E> setting) {
        super(offsetX, offsetY, setting);
    }

    @Override
    protected void refresh() {
        super.refresh();

        label = Component.literal(source.enumClass().getName());
    }

    @Override
    protected void build() {
        var local = new UIContainer(196, 4);
        addChild(local);

        local.addChild(new UIBackgroundButton(0, 0, 36, 9, () -> true, () -> SettingMenu.MAIN_STYLE));
        local.addChild(new UIText(2, 4, () -> label).withScale(.5f, Enums.ScalePivot.TOP_LEFT));
    }
}
