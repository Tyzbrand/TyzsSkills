package com.tyzsskills.impl.client.models.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.settings.Setting;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIBackgroundButton;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Objects;

public abstract class SettingRow<S extends Setting<?, S>> extends UIContainer {
    public static final int WIDTH = 234, HEIGHT = 16;

    //region STYLES
    private static final UIStyles.BackgroundStyle HOVERED =
            new UIStyles.BackgroundStyle(0xB33D3D3D, Enums.BackgroundType.FULL);

    private static final UIStyles.BackgroundStyle NORMAL =
            new UIStyles.BackgroundStyle(0xB3000000, Enums.BackgroundType.FULL);

    protected static final UIStyles.BackgroundStyle BOX =
            new UIStyles.BackgroundStyle(0xB3000000, Enums.BackgroundType.FULL)
                    .withBorder(new UIStyles.BorderStyle(0xFFFFFFFF, Enums.BorderType.OUTER, .5f));
    //endregion

    protected final S source;
    protected final S copy;

    private MutableComponent label;
    private boolean needUpdate;

    public SettingRow(int offsetX, int offsetY, S setting) {
        super(offsetX, offsetY);

        source = setting;
        copy = source.copy();

        addChild(new UIBackgroundButton(0, 0, WIDTH, HEIGHT, () -> false, () -> NORMAL, () -> HOVERED));
        addChild(new UIText(3, 5, () -> label).withScale(.75f, Enums.ScalePivot.TOP_LEFT));

        refresh();
        build();
    }

    @Override
    public void updatePosition(int parentX, int parentY) {
        super.updatePosition(parentX, parentY);

        if(needUpdate) refresh();
    }

    protected void refresh(){
        ChatFormatting style;
        if(isDirty()) style = ChatFormatting.GOLD;
        else style = copy.isDefault() ? ChatFormatting.WHITE : ChatFormatting.ITALIC;

        label = Component.translatable(source.meta().displayName()).withStyle(style);

        needUpdate = false;
    }

    protected abstract void build();

    //Setters
    public final void markForRefresh(){markForRefresh(true);}
    public final void markForRefresh(boolean refreshNeeded){
        needUpdate = refreshNeeded;
    }

    //Getters
    public boolean isDirty(){return !Objects.equals(source.get(), copy.get());}
    public S settingSource(){return source;}
    public S settingCopy(){return copy;}
}
