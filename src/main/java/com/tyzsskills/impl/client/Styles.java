package com.tyzsskills.impl.client;

import com.tyzsskills.Tyzsskills;
import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import com.tyzsskills.integration.tyzs_lib.ui.records.UITexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;

public class Styles {

    //COLORS
    public static final int COLOR_BG = 0xD5000000;
    public static final int COLOR_BORDER_MAXED = 0xFFA38441;
    public static final int COLOR_BORDER = 0xFFFFFFFF;

    public static final int TOOLTIP_BACKGROUND_START = 0xFF000000;
    public static final int TOOLTIP_BACKGROUND_END = 0xFF202020;
    public static final int TOOLTIP_BORDER_START = 0xFFFFFFFF;
    public static final int TOOLTIP_BORDER_END = 0xFFD0D0D0;

    //MISC
    public static final Font FONT = Minecraft.getInstance().font;
    public static final int TEXT_HEIGHT = 9;

    //Styles
    public static final UITexture MAIN_TEXTURE =
            new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/main_texture.png"), 400, 400);

    public static final UITexture MAIN_TEXTURE_BACKGROUNDS =
            new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/main_texture_backgrounds.png"), 500, 500);

    public static final UITexture LOCKED_ICON =
            new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/icons/lock_icon.png"), 16, 16);

    public static final UITexture STATS_ICON=
            new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/icons/tracker_icon.png"), 14, 14);

    public static final UITexture QUOTA_ICON=
            new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/icons/quota_icon.png"), 10, 14);



    //Backgrounds
    private static final UIStyles.BorderStyle DEFAULT_BORDER = new UIStyles.BorderStyle(COLOR_BORDER, Enums.BorderType.OUTER);
    private static final UIStyles.BorderStyle TOOLTIP_BORDER = new UIStyles.BorderStyle(TOOLTIP_BORDER_START, TOOLTIP_BORDER_END, Enums.BorderType.INNER);

    public static final UIStyles.BackgroundStyle DEFAULT_BACKGROUND = new UIStyles.BackgroundStyle(COLOR_BG, Enums.BackgroundType.CUT, 4, 4);
    public static final UIStyles.BackgroundStyle TOOLTIP =
            new UIStyles.BackgroundStyle(TOOLTIP_BACKGROUND_START, TOOLTIP_BACKGROUND_END, Enums.BackgroundType.CUT, 4, 4)
                    .withBorder(TOOLTIP_BORDER);
}
