package com.tyzsskills.impl.client.tooltips.skills;

import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.tools.ColorTools;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.server.registries.TagRegistry;
import com.tyzsskills.impl.server.skills.SkillRules;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIContainer;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIImage;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIText;
import com.tyzsskills.integration.tyzs_lib.ui.models.UITooltip;
import com.tyzsskills.integration.tyzs_lib.ui.records.UIStyles;
import com.tyzsskills.integration.tyzs_lib.ui.records.UITexture;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;


public class SkillTooltip extends UITooltip {
    private final ClientCache cache;
    private final ISkill skill;

    private int latestCacheVersion = -1;
    private boolean lastExtendedState;

    private final UITexture skillIcon;
    private final UIContainer tagContainer;
    private boolean isSkillAvailable;

    private MutableComponent title;
    private MutableComponent currentDescription;
    private MutableComponent currentRequirements;
    private MutableComponent fullBodyText;

    //region STYLES
    private static final UIStyles.BackgroundStyle ACTIVE_BG =
            new UIStyles.BackgroundStyle(TagRegistry.ACTIVE.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.ACTIVE.color()), Enums.BorderType.OUTER));

    private static final UIStyles.BackgroundStyle INACTIVE_BG =
            new UIStyles.BackgroundStyle(TagRegistry.INACTIVE.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.INACTIVE.color()), Enums.BorderType.OUTER));

    private static final UIStyles.BackgroundStyle PERMANENT_BG =
            new UIStyles.BackgroundStyle(TagRegistry.PERMANENT.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.PERMANENT.color()), Enums.BorderType.OUTER));

    private static final UIStyles.BackgroundStyle LOCKED_BG =
            new UIStyles.BackgroundStyle(TagRegistry.LOCKED.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(TagRegistry.LOCKED.color()), Enums.BorderType.OUTER));

    private static final MutableComponent ACTIVE_TXT = Component.translatable(TagRegistry.ACTIVE.displayName());
    private static final MutableComponent INACTIVE_TXT = Component.translatable(TagRegistry.INACTIVE.displayName());
    private static final MutableComponent PERMANENT_TXT = Component.translatable(TagRegistry.PERMANENT.displayName());
    private static final MutableComponent LOCKED_TXT = Component.translatable(TagRegistry.LOCKED.displayName());

    private static final UIStyles.ImageStyle SLOT =
            new UIStyles.ImageStyle(30, 30, 97, 347, Styles.MAIN_TEXTURE);
    //endregion

    public SkillTooltip(ISkill skill){
        super(() -> Styles.TOOLTIP);

        this.skill = skill;

        skillIcon = new UITexture(skill.getIcon(), 16, 16);

        tagContainer = new UIContainer(40 ,22);
        this.addChild(tagContainer);

        cache = ClientCache.get();

        updateData();

        this.addChild(new UIImage(2, 2, () -> SLOT));
        this.addChild(new UIImage(9, 9, 16, 16, () -> isSkillAvailable ? skillIcon : Styles.LOCKED_ICON)
                .withShadow(2f)
                .withScale(1.3f, Enums.ScalePivot.CENTER));

        var titleText = new UIText(38, 5, () -> title)
                .withScale(1.2f, Enums.ScalePivot.TOP_LEFT);

        titleText.updatePosition(0, 0);
        tagContainer.updatePosition(0, 0);

        var titleRight = titleText.getVisualX() + titleText.getVisualWidth();
        var tagRight = tagContainer.getVisualX() + tagContainer.getVisualWidth();
        var headerRight = Math.round(Math.max(tagRight, titleRight));

        var wrapWidth = Math.max(headerRight - 2, 140);

        this.addChild(titleText);
        this.addChild(new UIText(2, 40, () -> fullBodyText, true).withWrapWidth(wrapWidth));
    }

    @Override
    public void updatePosition(int parentX, int parentY) {
        updateData();
        super.updatePosition(parentX, parentY);
    }

    //UPDATES
    private void updateData(){
        var currentCacheVersion = cache.getVersion();
        var isExtended = Settings.Client.EXTEND_TOOLTIPS.get() || Screen.hasShiftDown();

        var cacheChanged = currentCacheVersion != latestCacheVersion;
        var extendChanged = isExtended != lastExtendedState;

        if(!cacheChanged && !extendChanged) return;

        if(cacheChanged){
            latestCacheVersion = currentCacheVersion;

            var sCtx = cache.SKILLS.getSkillContext(skill.getId());
            var pCtx = cache.getPlayerContext();
            var currentLvl = cache.SKILLS.getSkillLevel(skill.getId());

            isSkillAvailable = SkillRules.isAvailable(sCtx, pCtx);
            title = Component.translatable(skill.getDisplayName()).withStyle(ChatFormatting.DARK_PURPLE);

            updateDescription(currentLvl);
            updateTags();
        }

        lastExtendedState = isExtended;

        updateRequirements();

        fullBodyText = currentRequirements == null
                ? currentDescription
                : Component.empty().append(currentDescription).append("\n\n").append(currentRequirements);
    }

    //IMPL
    private void updateDescription(int currentLvl){
        var rawDesc = Component.translatable(skill.getDescription()).getString();

        if(skill.getType() == Enums.SkillType.GENERIC){
            var modifiers = skill.getModifiers();
            for(int i = 0; i < modifiers.size(); i++){
                var targetText = i == 0 ? "{value}" : String.format("{value%d}", i + 1);

                if (rawDesc.contains(targetText)) {
                    var value = modifiers.get(i).getValue(currentLvl);
                    rawDesc = rawDesc.replace(targetText, getFormatedValue(value));
                }
            }
        }
        else{
            for(var entry : skill.getValues().entrySet()){
                String targetText = "{" + entry.getKey() + "}";

                if (rawDesc.contains(targetText)) {
                    var value = entry.getValue().getValue(currentLvl);
                    rawDesc = rawDesc.replace(targetText, getFormatedValue(value));
                }
            }
        }
        currentDescription = Component.literal(rawDesc).withStyle(ChatFormatting.GRAY);
    }

    private void updateTags(){
        tagContainer.clear();

        var tags = skill.getTags();
        var scale = .57f;

        var stateText = new UIText(0, 0, this::getDynamicTagText)
                .withBackground(this::geDynamicTagBg)
                .withScale(scale, Enums.ScalePivot.TOP_LEFT);

        tagContainer.addChild(stateText);

        var startX = Math.round(stateText.getVisualWidth() + 3);
        for (var tag : tags){
            var tagDisplay = Component.translatable(tag.displayName());
            var bgStyle = new UIStyles.BackgroundStyle(tag.color(), Enums.BackgroundType.CUT)
                    .withBorder(new UIStyles.BorderStyle(ColorTools.darken(tag.color()), Enums.BorderType.OUTER));

            var tagText = new UIText(startX, 0, () -> tagDisplay)
                    .withBackground(() -> bgStyle)
                    .withScale(scale, Enums.ScalePivot.TOP_LEFT);

            tagContainer.addChild(tagText);
            startX += Math.round(tagText.getVisualWidth()) + 3;
        }
    }

    private void updateRequirements(){
        var requiredLvl = skill.getRequiredLevel();
        var incompatibilities = cache.SKILLS.GRAPH.getIncompatibilitiesFor(skill.getId());
        var prerequisites = cache.SKILLS.GRAPH.getPrerequisitesFor(skill.getId());

        var hasInfos = requiredLvl != 0 || !incompatibilities.isEmpty() || !prerequisites.isEmpty();
        if(!hasInfos) {currentRequirements = null; return;}

        if(!lastExtendedState){
            currentRequirements = Component.translatable("gui.tyzs_skills.requirements").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
            return;
        }

        var tempComponent = Component.empty();

        if(requiredLvl != 0) {
            var color = requiredLvl <= cache.METADATA.getLevel() ? ChatFormatting.GREEN : ChatFormatting.RED;
            appendLine(tempComponent, Component.empty()
                    .append(Component.literal("◆").withStyle(ChatFormatting.BLUE))
                    .append(Component.translatable("gui.tyzs_skills.level_lock").withStyle(ChatFormatting.BLUE))
                    .append(Component.literal(": ").withStyle(ChatFormatting.BLUE))
                    .append(Component.literal(String.valueOf(requiredLvl)).withStyle(color)));
        }

        if (!incompatibilities.isEmpty()) {
            appendLine(tempComponent, Component.empty()
                    .append(Component.literal("◆").withStyle(ChatFormatting.BLUE))
                    .append(Component.translatable("gui.tyzs_skills.incompatibilities"))
                    .append(Component.literal(":")).withStyle(ChatFormatting.BLUE));

            for (var conflict : incompatibilities) {
                var conflictSkill = cache.SKILLS.getSkill(conflict);
                if (conflictSkill == null) continue;

                var color = cache.SKILLS.getSkillLevel(conflict) > 0 ? ChatFormatting.RED : ChatFormatting.DARK_GRAY;
                appendLine(tempComponent, Component.empty()
                        .append(Component.literal("- ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.translatable(conflictSkill.getDisplayName()).withStyle(color)));
            }
        }
        if (!prerequisites.isEmpty()) {
            appendLine(tempComponent, Component.empty()
                    .append(Component.literal("◆").withStyle(ChatFormatting.BLUE))
                    .append(Component.translatable("gui.tyzs_skills.prerequisite"))
                    .append(Component.literal(":")).withStyle(ChatFormatting.BLUE));

            for (var prerequisite : prerequisites.entrySet()) {
                var id = prerequisite.getKey();
                var requiredLevel = prerequisite.getValue();
                var prerequisiteSkill = cache.SKILLS.getSkill(id);

                if (prerequisiteSkill == null) continue;

                var color = cache.SKILLS.getSkillLevel(id) < requiredLevel ? ChatFormatting.RED : ChatFormatting.GREEN;
                appendLine(tempComponent, Component.empty()
                        .append(Component.literal("- ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.translatable(prerequisiteSkill.getDisplayName()).withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.translatable("gui.tyzs_skills.Lvl").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(" " + requiredLevel).withStyle(color)));
            }
        }
        currentRequirements = tempComponent;
    }


    //EXTRACTED LOGIC
    private MutableComponent getDynamicTagText(){
        if(cache.SKILLS.getSkillLevel(skill.getId()) == 0) return LOCKED_TXT;
        return skill.isPermanent() ? PERMANENT_TXT : cache.SKILLS.isSkillDeactivated(skill.getId()) ? INACTIVE_TXT : ACTIVE_TXT;
    }

    private UIStyles.BackgroundStyle geDynamicTagBg(){
        if(cache.SKILLS.getSkillLevel(skill.getId()) == 0) return LOCKED_BG;
        return skill.isPermanent() ? PERMANENT_BG : cache.SKILLS.isSkillDeactivated(skill.getId()) ? INACTIVE_BG : ACTIVE_BG;
    }


    //UTILS
    private String getFormatedValue(float value){
        var color = ChatFormatting.WHITE;
        if(value < 0){color = ChatFormatting.RED;}
        else if (value > 0){color = ChatFormatting.GREEN;}

        return color + FormatTools.bigFloat(value) + ChatFormatting.GRAY;
    }

    private void appendLine(MutableComponent parent, Component line) {
        if (!parent.getSiblings().isEmpty()) parent.append("\n");
        parent.append(line);
    }
}
