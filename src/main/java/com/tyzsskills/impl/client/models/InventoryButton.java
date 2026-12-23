package com.tyzsskills.impl.client.models;

import com.tyzsskills.Settings;
import com.tyzsskills.Tyzsskills;
import com.tyzsskills.api.Enums;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.impl.client.screen.MainMenu;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIImage;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIImageButton;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import com.tyzsskills.integration.tyzs_lib.ui.records.UITexture;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class InventoryButton extends UIContainer {
    private static final UITexture ICON =
            new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/icons/crown.png"), 18, 18);

    private static final UIStyles.ImageStyle ICON_STYLE =
            new UIStyles.ImageStyle(16, 15, 1, 2, ICON);

    private static final UIStyles.ButtonStyle BUTTON =
            new UIStyles.ButtonStyle(24, 24, 137, 353, Styles.MAIN_TEXTURE);


    private final int screenWidth, screenHeight;
    private int dragOffsetX = 0, dragOffsetY = 0;

    private boolean isDragging;

    public InventoryButton(int x, int y, int screenWidth, int screenHeight){
        super(clampX(x, screenWidth), clampY(y, screenHeight));

        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        var tooltip = new UITooltip(Component.translatable("button.tyzs_skills.inventory_btn"));
        this.addChild(new UIImageButton(0, 0, () -> BUTTON, this::openMenu)
                .withTooltip(() -> isDragging ? null : tooltip)
                .withScale(Settings.Client.INVENTORY_SCALE.get(), Enums.ScalePivot.TOP_LEFT));

        this.addChild(new UIImage(3, 3, () -> ICON_STYLE)
                .withShadow(.5f)
                .withScale(Settings.Client.INVENTORY_SCALE.get(), Enums.ScalePivot.TOP_LEFT));

        this.updatePosition(0, 0);
    }

    @Override
    protected boolean onDrag(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!isDragging || button != 1) return false;

        int newX = clampX((int) mouseX - dragOffsetX, screenWidth);
        int newY = clampY((int) mouseY - dragOffsetY, screenHeight);

        setOffsets(newX, newY);
        updatePosition(0, 0);
        return true;
    }

    @Override
    protected boolean onRelease(double mouseX, double mouseY, int button) {
        if (!isDragging || button != 1) return false;

        isDragging = false;
        Settings.Client.INVENTORY_X.set(getOffsetX());
        Settings.Client.INVENTORY_Y.set(getOffsetY());
        Settings.Client.saveSettings();
        return true;
    }


    public boolean tryStartDrag(int mouseX, int mouseY) {
        if (!isVisible() || !isInteractive() || !isHovering(mouseX, mouseY)) return false;

        this.isDragging = true;
        this.dragOffsetX = mouseX - getRawX();
        this.dragOffsetY = mouseY - getRawY();
        return true;
    }


    private boolean openMenu(){
        Minecraft.getInstance().setScreen(new MainMenu());
        return true;
    }

    private static int clampX(int x, int screenWidth){
        return Math.clamp(x, 0, Math.max(0, screenWidth - BUTTON.width()));
    }

    private static int clampY(int y, int screenHeight){
        return Math.clamp(y, 0, Math.max(0, screenHeight - BUTTON.height()));
    }
}
