package com.tyzsskills.impl.client.models.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.settings.IntSetting;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIBackground;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIEditBox;
import com.tyzsskills.integration.tyzs_lib.ui.records.Filter;

public class IntRow extends SettingRow<IntSetting> {
    private UIEditBox editBox;

    public IntRow(int offsetX, int offsetY, IntSetting setting) {
        super(offsetX, offsetY, setting);
    }

    @Override
    protected void refresh() {
        super.refresh();

        if(editBox != null) editBox.setValue(String.valueOf(copy.get()));
    }

    @Override
    protected void build() {
        var local = new UIContainer(200, 3);
        addChild(local);


        local.addChild(new UIBackground(0, 0, 32, 10, () -> BOX));

        editBox = new UIEditBox(0, 0, 32, 10)
                .withTextScale(.7f)
                .withAlignment(Enums.TextAlignment.RIGHT)
                .withFilter(Filter.isInteger())
                .withUnfocusAction(this::handleChange);

        editBox.setValue(String.valueOf(copy.get()));

        local.addChild(editBox);
    }

    private void handleChange(){
        var value = editBox.getValue();

        try{copy.set(Integer.parseInt(value));}
        catch (NumberFormatException ignore){}

        markForRefresh();
    }
}
