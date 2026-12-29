package com.tyzsskills.impl.client.models;

import com.tyzsskills.api.Enums;
import com.tyzsskills.impl.client.models.settings.*;
import com.tyzsskills.impl.client.screen.SettingMenu;
import com.tyzsskills.integration.tyzs_lib.settings.*;
import com.tyzsskills.integration.tyzs_lib.ui.models.*;
import com.tyzsskills.integration.tyzs_lib.ui.records.Dimension;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.*;
import java.util.function.Supplier;

public class SettingPanel extends UIContainer {
    private static final int WIDTH = 300, HEIGHT = 183;
    private static final int SPACE = 1;

    private static final Dimension categoriesSide = new Dimension(0, 0, 65, HEIGHT/3 * 2);
    private final UIContainer categoriesPanel = new UIContainer(categoriesSide);

    private static final Dimension buttonsSide = new Dimension(0, categoriesSide.height() + SPACE, 65, (HEIGHT/3) - SPACE);
    private final UIContainer buttonsPanel = new UIContainer(buttonsSide);

    protected static final Dimension mainsSide = new Dimension(categoriesSide.width() + SPACE, 0, 234, HEIGHT);
    private final UIContainer mainPanel = new UIContainer(mainsSide);

    private final UIScrollView mainScroll = new UIScrollView(0, 0, mainsSide.width() + 4, mainsSide.height());

    private final SettingMenu configScreen;
    private final boolean isClient;
    private final Collection<Setting<?, ?>> settings;

    protected Enums.SettingCategory currentCategory;
    private final List<SettingRow<?>> rows = new ArrayList<>();

    public SettingPanel(int offsetX, int offsetY, Collection<Setting<?, ?>> settingsSource, SettingMenu configScreen, boolean isClient) {
        super(offsetX, offsetY);

        this.configScreen = configScreen;
        this.isClient = isClient;

        settings = settingsSource.stream()
                .sorted(Comparator.comparingInt(s -> s.group().ordinal()))
                .toList();

        init();
        renderLimits();
    }

    //IMPLEMENTATION
    private void init(){
        addChild(categoriesPanel);
        addChild(buttonsPanel);
        addChild(mainPanel);

        mainPanel.addChild(mainScroll);

        buildCategories();
        buildButtons();
        buildSettings();
    }
    private void renderLimits(){
        var catArea = new UIBackground(0, 0, categoriesSide.width(), categoriesSide.height(), () -> SettingMenu.MAIN_STYLE);
        //categoriesPanel.addChild(catArea);

        var btnArea = new UIBackground(0, 0, buttonsSide.width(), buttonsSide.height(), () -> SettingMenu.MAIN_STYLE);
        //buttonsPanel.addChild(btnArea);

        var mainArea = new UIBackground(0, 0, mainsSide.width(), mainsSide.height(), () -> SettingMenu.MAIN_STYLE);
        //mainPanel.addChild(mainArea);
    }

    public void refresh(){refresh(mainScroll.getScrollAmount());}
    public void refresh(double scrollAmount){
        buildSettings();
        mainScroll.setScrollAmount(scrollAmount);
    }


    //BUILDERS
    private void buildCategories(){
        var affectedCategories = new ArrayList<Enums.SettingCategory>();
        for(var setting : settings) {
            var cat = setting.category();
            if(!affectedCategories.contains(cat)) affectedCategories.add(cat);
        }

        affectedCategories.sort(Comparator.comparingInt(Enums.SettingCategory::ordinal));
        currentCategory = affectedCategories.getFirst();

        var x = 0; var startY = 0;
        for(var category : affectedCategories){
            categoriesPanel.addChild(new UIBackgroundButton(x, startY, categoriesSide.width(), 15,
                    () -> handleCategoryChange(category),
                    () -> currentCategory != category ? SettingMenu.SECONDARY_STYLE : SettingMenu.MAIN_STYLE,
                    () -> currentCategory != category ? SettingMenu.SECONDARY_STYLE_HOVER : SettingMenu.MAIN_STYLE_HOVER));

            var raw = Component.translatable(category.label()).getString().toLowerCase();
            var trad = Component.literal(raw);
            categoriesPanel.addChild(new UIText(x + 3, startY + 4, () -> trad)
                    .withScale(.75f, Enums.ScalePivot.TOP_LEFT));

            startY += 15;
        }
    }
    private void buildButtons(){
        var size = 15; var startY = size;

        //TODO: translation
        var applyBtn = Component.literal("Apply");
        buildButton(startY, size, this::handleApply, () -> applyBtn);
        startY+=size;

        //TODO: translation
        var resetBtn = Component.literal("Reset");
        buildButton(startY, size, this::handleReset, () -> resetBtn);
        startY+=size;

        //TODO: translation
        var backBtn = Component.literal("< back");
        buildButton(startY, size, this::handleBack, () -> backBtn);
    }
    private void buildSettings(){
        mainScroll.clear();
        rows.clear();

        var x = 0; var startY = 0;
        Enums.SettingGroup previousGroup = null;

        for(var setting : settings){
            if(setting.category() != currentCategory) continue;

            var currentGrp = setting.group();
            if(previousGroup != null && previousGroup != currentGrp) startY += 5;

            var row = getRowType(x, startY, setting);
            mainScroll.addChild(row);
            rows.add(row);

            startY+= SettingRow.HEIGHT;
            previousGroup = currentGrp;
        }
    }

    //EXTRACTED LOGIC
    private boolean handleCategoryChange(Enums.SettingCategory category){
        currentCategory = category;
        buildSettings();
        return true;
    }
    private boolean handleBack(){configScreen.home(); return true;}
    private boolean handleApply(){
        var map = new HashMap<String, String>();
        for(var row : rows) {
            if(!row.isDirty()) continue;

            var setting = row.settingCopy();
            map.put(setting.key(), setting.serialize());
        }

        if(map.isEmpty()) return false;

        if(!configScreen.saveSettings(isClient, map)) return false;

        refresh();
        return true;
    }
    private boolean handleReset(){
        for(var row : rows){
            var copy = row.settingCopy();
            if(copy.isDefault()) continue;

            copy.reset();
            row.markForRefresh();
        }

        return true;
    }

    //UTILS
    private void buildButton(int y, int size, Supplier<Boolean> onClick, Supplier<MutableComponent> text){
        var x = 0;

        buttonsPanel.addChild(new UIBackgroundButton(x, y, buttonsSide.width(), size,
                onClick, () -> SettingMenu.MAIN_STYLE, () -> SettingMenu.MAIN_STYLE_HOVER));

        buttonsPanel.addChild(new UIText(x + 3, y + 4, text)
                .withScale(.75f, Enums.ScalePivot.TOP_LEFT));
    }
    private SettingRow<?> getRowType(int x, int y, Setting<?, ?> setting){
        return switch (setting){
            case BoolSetting set -> new BoolRow(x, y, set);
            case IntSetting set -> new IntRow(x, y, set);
            case FloatSetting set -> new FloatRow(x, y, set);
            case ColorSetting set -> new ColorRow(x, y, set);
            case EnumSetting<? extends Enum<?>> set -> new EnumRow<>(x, y, set);
        };
    }
}
