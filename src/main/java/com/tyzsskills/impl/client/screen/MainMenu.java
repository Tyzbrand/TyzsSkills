package com.tyzsskills.impl.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.tyzsskills.Settings;
import com.tyzsskills.Tyzsskills;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.impl.client.active.SortingManager;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.client.key.Keybinds;
import com.tyzsskills.impl.client.models.SkillPanel;
import com.tyzsskills.impl.client.models.SpellPanel;
import com.tyzsskills.impl.client.tooltips.QuotasTooltip;
import com.tyzsskills.impl.client.tooltips.StatsTooltip;
import com.tyzsskills.impl.client.tooltips.XpTooltip;
import com.tyzsskills.integration.tyzs_lib.ui.models.*;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import com.tyzsskills.integration.tyzs_lib.ui.records.UITexture;
import com.tyzsskills.integration.tyzs_lib.ui.renderers.UITooltipRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MainMenu extends Screen {
    public static final int WIDTH = 352, HEIGHT = 139;

    protected final UIContainer mainPanel;
    protected final ClientCache cache;

    private final SkillPanel skillPanel;
    private final SpellPanel spellPanel;

    private int leftPos;
    private int topPos;

    //region STYLES
    private static final UIStyles.ImageStyle BACKGROUND =
            new UIStyles.ImageStyle(66, 112, 0, 0, Styles.MAIN_TEXTURE);

    private static final UIStyles.ImageStyle XP_BAR =
            new UIStyles.ImageStyle(62, 5, 8, 217, Styles.MAIN_TEXTURE);

    private static final UIStyles.ButtonStyle TYPE_SELECTED =
            new UIStyles.ButtonStyle(22, 20, 40, 240, Styles.MAIN_TEXTURE);
    private static final UIStyles.ButtonStyle TYPE_UNSELECTED =
            new UIStyles.ButtonStyle(22, 20, 40, 260, Styles.MAIN_TEXTURE);

    private static final UIStyles.ImageStyle STATS =
            new UIStyles.ImageStyle(14, 14, 52, 224, Styles.MAIN_TEXTURE);
    //endregion

    //PARENT
    public MainMenu(){
        super(Component.translatable("gui.tyzs_skills.title"));
        cache = ClientCache.get();

        mainPanel = new UIContainer(0, 0);

        skillPanel = new SkillPanel(93, 0);
        skillPanel.withVisibility(() -> SortingManager.getCurrentMenuType() == Enums.MenuFocus.SKILL);

        spellPanel = new SpellPanel(93, 1);
        spellPanel.withVisibility(() -> SortingManager.getCurrentMenuType() == Enums.MenuFocus.SPELL);
    }

    @Override
    protected void init(){
        super.init();
        leftPos = (width - WIDTH)/2;
        topPos = (height - HEIGHT)/2;

        mainPanel.clear();
        mainPanel.updatePosition(leftPos, topPos);

        buildDefaultUis();
        mainPanel.addChild(skillPanel);
        mainPanel.addChild(spellPanel);
    }

    //IMPLEMENTATION
    protected void buildDefaultUis(){
        //Background Icon
        mainPanel.addChild(new UIImage(0, 0, () -> BACKGROUND));

        var decoration = new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/cadre_decoration.png"), 52, 80);
        mainPanel.addChild(new UIImage(7, 7, decoration.width(), decoration.height(), () -> decoration));

        //Helpers
        var statsTooltip = new StatsTooltip();
        mainPanel.addChild(new UIImage(45, 73, 14, 14, () -> Styles.STATS_ICON)
                .withScale(.75f, Enums.ScalePivot.BOTTOM_RIGHT)
                .withTooltip(() -> statsTooltip));

        var quotaTooltip = new QuotasTooltip();
        mainPanel.addChild(new UIImage(48, 59, 10, 14, () -> Styles.QUOTA_ICON)
                .withVisibility(this::hasQuotas)
                .withScale(.75f, Enums.ScalePivot.BOTTOM_RIGHT)
                .withTooltip(() -> quotaTooltip));

        //Type Selector
        var skillTooltip = new UITooltip(Component.translatable("gui.tyzs_skills.skills"));
        mainPanel.addChild(new UIImageButton(63, 6,
                () -> SortingManager.getCurrentMenuType() == Enums.MenuFocus.SKILL ? TYPE_SELECTED : TYPE_UNSELECTED,
                () -> handleTypeChange(Enums.MenuFocus.SKILL))
                .withTooltip(() -> skillTooltip));

        if(Settings.Server.USE_SPELLS.get()){
            var spellTooltip = new UITooltip(Component.translatable("gui.tyzs_skills.spells"));
            mainPanel.addChild(new UIImageButton(63, 27,
                    () -> SortingManager.getCurrentMenuType() == Enums.MenuFocus.SPELL ? TYPE_SELECTED : TYPE_UNSELECTED,
                    () -> handleTypeChange(Enums.MenuFocus.SPELL))
                    .withTooltip(() -> spellTooltip));
        }

        //Entity
        mainPanel.addChild(new UIEntity(8, 14, 40, 70, () -> this.minecraft.player, 39)
                .withVisibility(Settings.Client.RENDER_PLAYER::get));


        //Progress Bar
        var xpTooltip = new XpTooltip();
        mainPanel.addChild(new UIProgressBar(2, 105, () -> XP_BAR, () -> cache.METADATA.getXp()/cache.METADATA.getXpGoal())
                .withTooltip(() -> xpTooltip));


        //Texts
        var textScale = .63f;
        mainPanel.addChild(new UIText(4, 96 , () -> Component.translatable("gui.tyzs_skills.Lvl"))
                .withScale(textScale, Enums.ScalePivot.TOP_LEFT));
        mainPanel.addChild(new UIText(30, 96, () -> Component.literal(FormatTools.bigFloat(cache.METADATA.getLevel())))
                .withAlignment(Enums.TextAlignment.RIGHT)
                .withScale(textScale, Enums.ScalePivot.TOP_LEFT));

        mainPanel.addChild(new UIText(37, 96, () -> Component.translatable("gui.tyzs_skills.SP"))
                .withScale(textScale, Enums.ScalePivot.TOP_LEFT));
        mainPanel.addChild(new UIText(63, 96, () -> Component.literal(FormatTools.bigFloat(cache.METADATA.getSp())))
                .withAlignment(Enums.TextAlignment.RIGHT)
                .withScale(textScale, Enums.ScalePivot.TOP_LEFT));
    }


    //OVERRIDES
    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick){
        super.renderBackground(gui, mouseX, mouseY, partialTick);

        mainPanel.draw(gui, mouseX, mouseY, partialTick);

        var activeTooltip = mainPanel.resolveTooltip(mouseX, mouseY);
        if(activeTooltip != null) UITooltipRenderer.render(gui, activeTooltip, mouseX, mouseY, width, height);
    }
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button){
        int mX = (int) mouseX;
        int mY = (int) mouseY;

        if(button != 0) return false;
        if(mainPanel.handleClick(mX, mY)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (mainPanel.handleKeyPressed(keyCode, scanCode, modifiers)) return true;

        if(Keybinds.OPEN_SKILL_MENU.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))){
            this.onClose();
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (mainPanel.handleCharTyped(codePoint, modifiers)) return true;
        return super.charTyped(codePoint, modifiers);
    }
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mainPanel.handleScroll(mouseX, mouseY, scrollY)) return true;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (mainPanel.handleDrag(mouseX, mouseY, button, dragX, dragY)) return true;
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if(mainPanel.handleRelease( mouseX,  mouseY, button)) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    @Override
    public void removed() {
        if(!Settings.Client.QUERY_PERSISTENCE.get()) SortingManager.setSearchQuery("");
        super.removed();

        UIEditBox.clearFocus();
    }
    @Override
    protected void renderBlurredBackground(float partialTick){}
    @Override
    public boolean isPauseScreen(){
        return false;
    }

    //region EXTRACTED LOGIC
    // ==================== BUTTON CLICKS ====================
    private boolean handleTypeChange(Enums.MenuFocus type){
        if(!Settings.Server.USE_SPELLS.get()) type = Enums.MenuFocus.SKILL;
        SortingManager.setMenuType(type);
        return true;
    }

    private boolean hasQuotas(){
        return Settings.Server.SP_LIMIT.get() > 0 || Settings.Server.XP_LIMIT.get() > 0;
    }
    //endregion
}
