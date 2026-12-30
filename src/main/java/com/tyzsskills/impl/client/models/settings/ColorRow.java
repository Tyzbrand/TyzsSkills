package com.tyzsskills.impl.client.models.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.tools.ColorTools;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.integration.tyzs_lib.settings.ColorSetting;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIBackground;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIEditBox;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIImage;
import com.tyzsskills.integration.tyzs_lib.ui.records.Filter;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;

public class ColorRow extends SettingRow<ColorSetting>{
    private UIEditBox editBox;

    private UIStyles.BackgroundStyle preview;

    private static final UIStyles.ImageStyle CHECKERBOARD =
            new UIStyles.ImageStyle(10, 10, 53, 293, Styles.MAIN_TEXTURE);

    public ColorRow(int offsetX, int offsetY, ColorSetting setting) {
        super(offsetX, offsetY, setting);
    }

    @Override
    protected void refresh() {
        super.refresh();

        updateColor(copy.getHex());
        if(editBox != null) editBox.setValue(copy.get());
    }

    @Override
    protected void build() {
        var local = new UIContainer(178, 3);
        addChild(local);

        local.addChild(new UIImage(44, 0, () -> CHECKERBOARD));
        local.addChild(new UIBackground(44, 0, 10, 10, () -> preview));

        local.addChild(new UIBackground(0, 0, 42, 10, () -> BOX));

        editBox = new UIEditBox(0, 0, 42, 10, this::onValueChange)
                .withFilter(Filter.isColor())
                .withAlignment(Enums.TextAlignment.RIGHT)
                .withTextScale(.7f)
                .withUnfocusAction(this::handleChange);

        editBox.setValue(copy.get());

        local.addChild(editBox);
    }

    private void updateColor(int color){
        preview = new UIStyles.BackgroundStyle(color, Enums.BackgroundType.FULL).withBorder(BOX.border());
    }

    private void onValueChange(String value){
        if(value.matches(ColorSetting.REGEX)) updateColor(ColorTools.parseHex(value));
    }

    private void handleChange(){
        var raw = editBox.getValue();

        if(raw.matches(ColorSetting.REGEX)){
            var clean = raw.replace("#", "").toUpperCase();
            if(clean.length() == 6) clean = "FF" + clean;
            copy.set("#" + clean);
        }

        markForRefresh();
    }
}
