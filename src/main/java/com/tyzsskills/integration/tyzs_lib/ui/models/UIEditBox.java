package com.tyzsskills.integration.tyzs_lib.ui.models;

import com.tyzsskills.api.Enums;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.integration.tyzs_lib.ui.abstracts.UIElement;
import com.tyzsskills.integration.tyzs_lib.ui.records.Filter;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class UIEditBox extends UIElement {
    private final Consumer<String> onValueChange;
    private final TextFieldHelper textHelper;

    private Enums.TextAlignment alignment = Enums.TextAlignment.LEFT;
    private float textScale = 1f;

    private final List<Filter> filters = new ArrayList<>();

    private String value = "";
    private MutableComponent placeholder;

    private Runnable onFocus;
    private Runnable onUnfocus;

    private boolean shadow = true;
    private boolean isFocused = false;

    private long lastActionTime = 0L;
    private int displayOffset = 0;
    private final int paddingX = 2;

    private static UIEditBox focusedBox;

    //FLuents
    public UIEditBox withPlaceholder(MutableComponent placeholder){this.placeholder = placeholder; return this;}
    public UIEditBox withShadow(boolean shadow){this.shadow = shadow; return this;}
    public UIEditBox withFilter(Filter filter){filters.add(filter); return this;}
    public UIEditBox withAlignment(Enums.TextAlignment alignment) { this.alignment = alignment; return this; }
    public UIEditBox withTextScale(float textScale) { this.textScale = textScale; return this; }
    public UIEditBox withFocusAction(Runnable onFocus){this.onFocus = onFocus; return this;}
    public UIEditBox withUnfocusAction(Runnable onUnfocus){this.onUnfocus = onUnfocus; return this;}

    public UIEditBox(int offsetX, int offsetY, int width, int height, Consumer<String> onValueChange, Supplier<String> initialValue) {
        super(offsetX, offsetY, width, height);

        this.onValueChange = onValueChange;
        value = initialValue.get();

        textHelper = new TextFieldHelper(
                () -> this.value,
                this::setValue,
                TextFieldHelper.createClipboardGetter(Minecraft.getInstance()),
                TextFieldHelper.createClipboardSetter(Minecraft.getInstance()),
                this::validate
        );
    }

    public UIEditBox(int offsetX, int offsetY, int width, int height, Consumer<String> onValueChange) {
        this(offsetX, offsetY, width, height, onValueChange, () -> "");
    }

    public UIEditBox(int offsetX, int offsetY, int width, int height) {
        this(offsetX, offsetY, width, height, null, () -> "");
    }

    @Override
    protected void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        var drawY = getRawY() + (getRawHeight() - (Styles.FONT.lineHeight - 1) * textScale) / 2f;

        if(value.isEmpty() && !isFocused) {
            if(placeholder != null) {
                var phX = getAlignedScreenX(Styles.FONT.width(placeholder));

                gui.pose().pushPose();
                gui.pose().translate(phX, drawY, 0f);
                gui.pose().scale(textScale, textScale, 1f);

                gui.drawString(Styles.FONT, placeholder, 0, 0, 0xFFFFFFFF, shadow);

                gui.pose().popPose();
            }
            return;
        }

        var availableFontW = getAvailableFontWidth();
        updateDisplayOffset(availableFontW);

        var visibleText = Styles.FONT.plainSubstrByWidth(value.substring(displayOffset), availableFontW);
        var drawX = getAlignedScreenX(Styles.FONT.width(visibleText));

        gui.pose().pushPose();
        gui.pose().translate(drawX, drawY, 0f);
        gui.pose().scale(textScale, textScale, 1f);

        gui.drawString(Styles.FONT, visibleText, 0, 0, 0xFFFFFFFF, shadow);

        if(isFocused) {
            var visibleStart = displayOffset;
            var visibleEnd = displayOffset + visibleText.length();
            var cursorPos = Mth.clamp(textHelper.getCursorPos(), 0, value.length());
            var selectionPos = Mth.clamp(textHelper.getSelectionPos(), 0, value.length());

            if(cursorPos != selectionPos) {
                var start = Mth.clamp(Math.min(cursorPos, selectionPos), visibleStart, visibleEnd);
                var end = Mth.clamp(Math.max(cursorPos, selectionPos), visibleStart, visibleEnd);

                if(start != end) {
                    var selX1 = Styles.FONT.width(value.substring(visibleStart, start));
                    var selX2 = Styles.FONT.width(value.substring(visibleStart, end));

                    gui.fill(selX1, -1, selX2, Styles.FONT.lineHeight, 0x803366FF);
                }
            }

            var showCursor = ((Util.getMillis() - lastActionTime) / 500L) % 2L == 0L;

            if(showCursor && cursorPos >= visibleStart && cursorPos <= visibleEnd) {
                var cursorX = Styles.FONT.width(value.substring(visibleStart, cursorPos));
                var barX = (cursorX > 0 || (alignment == Enums.TextAlignment.RIGHT && visibleText.isEmpty())) ? cursorX - 1 : 0;

                gui.fill(barX, 0, barX + 1, Styles.FONT.lineHeight - 1, 0xFFD0D0D0);
            }
        }

        gui.pose().popPose();
    }

    @Override
    protected boolean onClick(int mouseX, int mouseY) {
        if (!isHovering(mouseX, mouseY)) {
            unfocus();
            return false;
        }

        focus();
        this.lastActionTime = Util.getMillis();

        var availableFontW = getAvailableFontWidth();
        var visiblePart = value.substring(Mth.clamp(displayOffset, 0, value.length()));
        var visibleText = Styles.FONT.plainSubstrByWidth(visiblePart, availableFontW);
        var drawX = getAlignedScreenX(Styles.FONT.width(visibleText));

        var relativeFontX = Math.max(0, Math.round((mouseX - drawX) / textScale));
        var textBeforeClick = Styles.FONT.plainSubstrByWidth(visibleText, relativeFontX);
        var clickedIndex = displayOffset + textBeforeClick.length();

        if (clickedIndex < displayOffset + visibleText.length()) {
            var distToChar = relativeFontX - Styles.FONT.width(textBeforeClick);
            var charWidth = Styles.FONT.width(String.valueOf(value.charAt(clickedIndex)));
            if (distToChar > charWidth / 2) clickedIndex++;
        }
        this.textHelper.setCursorPos(clickedIndex, Screen.hasShiftDown());
        return true;
    }

    @Override
    protected boolean onCharTyped(char codePoint, int modifiers) {
        if (!isFocused) return false;

        this.lastActionTime = Util.getMillis();
        return textHelper.charTyped(codePoint);
    }

    @Override
    protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isFocused) return false;

        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            unfocus();
            return true;
        }

        this.lastActionTime = Util.getMillis();
        textHelper.keyPressed(keyCode);
        return true;
    }

    @Override
    public UITooltip getHoveredTooltip(int mouseX, int mouseY) {
        if(isFocused) return null;
        return super.getHoveredTooltip(mouseX, mouseY);
    }

    //UTILS
    private void updateDisplayOffset(int availableWidth) {
        var cursorPos = Mth.clamp(textHelper.getCursorPos(), 0, value.length());

        if(displayOffset > value.length()) displayOffset = value.length();
        if(cursorPos < displayOffset) displayOffset = cursorPos;

        while(displayOffset < cursorPos && Styles.FONT.width(value.substring(displayOffset, cursorPos)) > availableWidth) {
            displayOffset++;
        }

        while(displayOffset > 0 && Styles.FONT.width(value.substring(displayOffset - 1)) <= availableWidth) {
            displayOffset--;
        }
    }

    private int getAvailableFontWidth() {
        var innerScreenW = Math.max(1f, getRawWidth() - paddingX * 2f);
        return Math.max(1, (int)(innerScreenW / textScale));
    }

    private float getAlignedScreenX(int contentFontWidth) {
        var innerX = getRawX() + paddingX;
        var innerW = Math.max(1f, getRawWidth() - paddingX * 2f);
        var contentScreenW = contentFontWidth * textScale;

        return switch (alignment) {
            case LEFT -> innerX;
            case CENTER -> innerX + (innerW - contentScreenW) / 2f;
            case RIGHT -> innerX + innerW - contentScreenW;
        };
    }

    public void setValue(String newValue) {
        this.value = newValue;
        this.lastActionTime = Util.getMillis();
        if (onValueChange != null) onValueChange.accept(this.value);
    }

    private boolean validate(@NotNull String proposedText){
        for(var filter : filters){
            if(!filter.filter().test(proposedText)) return false;
        }
        return true;
    }

    private void focus(){
        if(this.isFocused) return;
        if(focusedBox != null && focusedBox != this) focusedBox.unfocus();

        focusedBox = this;
        this.isFocused = true;

        if(onFocus != null) onFocus.run();
    }

    private void unfocus(){
        if(!this.isFocused) return;
        if(focusedBox == this) focusedBox = null;

        this.isFocused = false;

        if(onUnfocus != null) onUnfocus.run();
    }

    public static void clearFocus(){if(focusedBox != null) focusedBox.unfocus();}
    public static void clearFocusIfOutside(int mouseX, int mouseY){
        if (focusedBox != null && !(focusedBox.isHovered() && focusedBox.isHovering(mouseX, mouseY))) {
            focusedBox.unfocus();
        }
    }

    //GETTERS
    public String getValue() { return value; }
    public boolean isFocused() { return isFocused; }
}
