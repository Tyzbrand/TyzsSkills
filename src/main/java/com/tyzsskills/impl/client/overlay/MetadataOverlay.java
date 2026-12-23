package com.tyzsskills.impl.client.overlay;

import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIOverlay;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIStackOverlay;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class MetadataOverlay extends UIStackOverlay {
    public static final String ID = "metadata_notification";

    public MetadataOverlay(int offsetX, int offsetY) {
        super(offsetX, offsetY, -1f, 2);
        this.withId(ID).withAnchor(Enums.OverlayAnchor.BOTTOM_LEFT);
        this.withScale(Settings.Client.META_SCALE.get(), Enums.ScalePivot.BOTTOM_LEFT);
    }

    //region XP OVERLAY
    private float currentXpGains;
    private MutableComponent xpText;
    private static final String XP_ID = "xp_overlay";

    public void addXp(float gain){
        if(gain <= 0f || !Settings.Client.XP_OVERLAY.get()) return;

        var existing = getOverlay(XP_ID, UIOverlay.class);
        if(existing != null) {
            currentXpGains += gain;
            updateXpText();
            existing.refresh();
            return;
        }

        currentXpGains = gain;
        updateXpText();

        var bgColor = Settings.Client.XP_BG.getHex();
        var bdColor = Settings.Client.XP_BD.getHex();
        var backgroundStyle = new UIStyles.BackgroundStyle(bgColor, Enums.BackgroundType.CUT)
                .withBorder(new UIStyles.BorderStyle(bdColor, Enums.BorderType.OUTER));

        var overlay = new UIOverlay(0, 0, Settings.Client.XP_DURATION.get())
                .withId(XP_ID)
                .withAnchor(Enums.OverlayAnchor.BOTTOM_LEFT)
                .withFade(200L, 500L);

        overlay.addChild(new UIText(0, 0, () -> xpText)
                .withBackground(() -> backgroundStyle));

        this.addOverlay(overlay);
    }

    private void updateXpText(){
        xpText = Component.empty()
                .append(Component.literal("+" + FormatTools.defaultFloat(currentXpGains) + " "))
                .append(Component.translatable("gui.tyzs_skills.xp").getString().toLowerCase());


        if(Settings.Client.Xp_OVERLAY_PROGRESS.get()){
            var cache = ClientCache.get().METADATA;
            var progress = (int)(cache.getXp() / cache.getXpGoal() * 100f);
            xpText.append(Component.literal(" (" + progress + "%)").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
    //endregion

    //region LEVEL OVERLAY
    private int currentSpGains;
    private MutableComponent levelText;
    private static final String LEVEL_ID = "level_overlay";

    public void addLevel(int currentLvl, int spGain){
        if(!Settings.Client.LVL_OVERLAY.get()) return;

        var existing = getOverlay(LEVEL_ID, UIOverlay.class);
        if(existing != null) {
            currentSpGains += spGain;
            updateLevelText(currentLvl);
            existing.refresh();
            return;
        }

        currentSpGains += spGain;
        updateLevelText(currentLvl);

        var bgColor = Settings.Client.LVL_BG.getHex();
        var bdColor = Settings.Client.LVL_BD.getHex();
        var backgroundStyle = new UIStyles.BackgroundStyle(bgColor, Enums.BackgroundType.CUT)
                .withBorder(new UIStyles.BorderStyle(bdColor, Enums.BorderType.OUTER));

        var overlay = new UIOverlay(0, 0, Settings.Client.LVL_DURATION.get())
                .withId(LEVEL_ID)
                .withAnchor(Enums.OverlayAnchor.BOTTOM_LEFT)
                .withFade(200L, 500L);

        overlay.addChild(new UIText(0, 0, () -> levelText)
                .withBackground(() -> backgroundStyle));

        this.addOverlay(overlay);
    }

    private void updateLevelText(int currentLvl){
        var spRaw = Component.translatable("gui.tyzs_skills.SP").getString().toUpperCase();
        levelText = Component.empty()
                .append(Component.translatable("overlay.tyzs_skills.level"))
                .append(Component.literal(" " + currentLvl))
                .append(Component.literal(" [+" + currentSpGains + " " + spRaw + "]").withStyle(ChatFormatting.GREEN));
    }
    //endregion
}
