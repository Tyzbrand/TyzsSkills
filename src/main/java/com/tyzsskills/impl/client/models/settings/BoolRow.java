package com.tyzsskills.impl.client.models.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.settings.BoolSetting;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIBackground;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIBackgroundButton;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;

public class BoolRow extends SettingRow<BoolSetting> {

    //region STYLES
    private static final UIStyles.BackgroundStyle BOX =
            new UIStyles.BackgroundStyle(0xB3000000, Enums.BackgroundType.FULL)
                    .withBorder(new UIStyles.BorderStyle(0xFFFFFFFF, Enums.BorderType.OUTER, .5f));

    private static final UIStyles.BackgroundStyle CHECK =
            new UIStyles.BackgroundStyle(0xFFFFFFFF, Enums.BackgroundType.FULL);

    //endregion

    public BoolRow(int offsetX, int offsetY, BoolSetting setting) {super(offsetX, offsetY, setting);}

    @Override
    protected void build(){
        var local = new UIContainer(224, 4);
        addChild(local);

        local.addChild(new UIBackgroundButton(0, 0, 8, 8, this::handleToggle, () -> BOX));
        local.addChild(new UIBackground(2, 2, 4, 4, () -> CHECK).withVisibility(copy::get));
    }

    private boolean handleToggle(){
        copy.set(!copy.get());
        setDirty();
        return true;
    }
}
