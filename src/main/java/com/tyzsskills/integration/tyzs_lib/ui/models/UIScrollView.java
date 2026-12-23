package com.tyzsskills.integration.tyzs_lib.ui.models;

import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums;
import com.tyzsskills.integration.tyzs_lib.ui.abstracts.UIElement;
import net.minecraft.client.gui.GuiGraphics;

public class UIScrollView extends UIContainer{
    private int contentHeight;
    private double scrollAmount;
    private boolean isDragging = false;
    private int dragGrabOffsetY = 0;

    private final Enums.ScrollBarType scrollBarType;
    public final int SCROLL_BAR_WIDTH = 4;

    public UIScrollView(int offsetX, int offsetY, int width, int height) {
        this(offsetX, offsetY, width, height, Enums.ScrollBarType.AUTO);
    }

    public UIScrollView(int offsetX, int offsetY, int width, int height, Enums.ScrollBarType scrollBarType) {
        super(offsetX, offsetY, width, height);
        this.scrollBarType = scrollBarType;
    }

    // PARENTS
    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        recalculateContentHeight();

        var viewX = Math.round(this.getVisualX());
        var viewY = Math.round(this.getVisualY());
        var viewW = Math.round(this.getVisualWidth());
        var viewH = Math.round(this.getVisualHeight());

        gui.enableScissor(viewX, viewY, viewX + viewW, viewY + viewH);

        var hovered = isHovering(mouseX, mouseY);
        var onScrollBar = isMouseOnScrollBar(mouseX, mouseY);
        var childMouseX = (hovered && !onScrollBar) ? mouseX : -1;
        var childMouseY = (hovered && !onScrollBar) ? mouseY : -1;
        var scrolledY = getScrolledY();

        for (var child : children) {
            child.updatePosition(this.getRawX(), scrolledY);

            if (child.getVisualY() + child.getVisualHeight() <= this.getVisualY()
                    || child.getVisualY() >= this.getVisualY() + this.getVisualHeight()) {
                continue;
            }
            child.draw(gui, childMouseX, childMouseY, partialTick, true, isCurrentShaded(), getCurrentAlpha());
        }
        gui.disableScissor();

        if(hasScrollBarVisible()) renderScrollBar(gui);
    }

    @Override
    public void updatePosition(int parentX, int parentY) {
        super.updatePosition(parentX, parentY);
        var scrolledY = getScrolledY();
        for (var child : children) child.updatePosition(this.getRawX(), scrolledY);
    }

    @Override
    public UIContainer addChild(UIElement child) {
        super.addChild(child);
        recalculateContentHeight();
        return this;
    }

    @Override
    public boolean checkHover(int mouseX, int mouseY) {
        var visualWidth = getVisualWidth();
        var visualHeight = getVisualHeight();
        if (visualWidth <= 0 || visualHeight <= 0) return false;

        var visualX = getVisualX();
        var visualY = getVisualY();
        return mouseX >= visualX && mouseX < visualX + visualWidth
                && mouseY >= visualY && mouseY < visualY + visualHeight;
    }

    @Override
    public UITooltip resolveTooltip(int mouseX, int mouseY) {
        if (isMouseOnScrollBar(mouseX, mouseY)) return null;
        return super.resolveTooltip(mouseX, mouseY);
    }

    @Override
    protected boolean onClick(int mouseX, int mouseY) {
        if (!isHovering(mouseX, mouseY)) return false;

        var trackY = getRawY();

        if (isMouseOnScrollBar(mouseX, mouseY)) {
            var thumbHeight = getThumbHeight();
            var availableTrack = getRawHeight() - thumbHeight;
            var currentThumbY = trackY + (int) ((scrollAmount / getMaxScroll()) * availableTrack);

            if (mouseY >= currentThumbY && mouseY < currentThumbY + thumbHeight) {
                isDragging = true;
                dragGrabOffsetY = mouseY - currentThumbY;
            } else {
                isDragging = true;
                dragGrabOffsetY = thumbHeight / 2;
                updateScrollFromMouse(mouseY, trackY, availableTrack);
            }
            return true;
        }

        return super.onClick(mouseX, mouseY);
    }

    @Override
    protected boolean onScroll(double mouseX, double mouseY, double deltaY) {
        if (!isHovering((int) mouseX, (int) mouseY)) return false;
        if (super.onScroll(mouseX, mouseY, deltaY)) return true;

        setScrollAmount(scrollAmount - (deltaY * Settings.Client.MENU_SCROLL_SPEED.get()));
        return true;
    }

    @Override
    protected boolean onDrag(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && isDragging) {
            var trackY = getRawY();
            var availableTrack = getRawHeight() - getThumbHeight();
            updateScrollFromMouse((int) mouseY, trackY, availableTrack);
            return true;
        }
        return super.onDrag(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    protected boolean onRelease(double mouseX, double mouseY, int button) {
        if (button == 0 && isDragging) {
            isDragging = false;
            return true;
        }
        return super.onRelease(mouseX, mouseY, button);
    }

    @Override
    public void clear() {
        super.clear();
        contentHeight = 0;
        setScrollAmount(0d);
    }

    // IMPLEMENTATION
    private int getScrolledY() {
        return (int) (this.getRawY() - this.scrollAmount);
    }

    private boolean isMouseOnScrollBar(int mouseX, int mouseY) {
        if(!hasScrollBarVisible() || getMaxScroll() <= 0 || !isHovering(mouseX, mouseY)) return false;
        var trackX = getVisualX() + getVisualWidth() - (SCROLL_BAR_WIDTH * getScale());
        return mouseX >= trackX && mouseX < getVisualX() + getVisualWidth();
    }

    private void renderScrollBar(GuiGraphics gui) {
        var trackX = getRawX() + getRawWidth() - SCROLL_BAR_WIDTH;
        var trackY = getRawY();

        gui.fill(trackX, trackY, trackX + SCROLL_BAR_WIDTH, trackY + getRawHeight(), 0x40000000);

        var maxScroll = getMaxScroll();
        if(maxScroll <= 0) return;

        var thumbHeight = getThumbHeight();
        var availableTrack = getRawHeight() - thumbHeight;
        var scrollRatio = (float) (scrollAmount / maxScroll);
        var thumbY = trackY + (int) (scrollRatio * availableTrack);

        gui.fill(trackX, thumbY, trackX + SCROLL_BAR_WIDTH, thumbY + thumbHeight, 0x80FFFFFF);
    }

    public void recalculateContentHeight() {
        var maxBottom = 0;
        var scrolledY = getScrolledY();

        for (var child : children) {
            if (!child.isVisible()) continue;
            child.updatePosition(getRawX(), scrolledY);

            var bottom = Math.round((child.getVisualY() - scrolledY) + child.getVisualHeight());
            if (bottom > maxBottom) maxBottom = bottom;

        }
        contentHeight = maxBottom;
        setScrollAmount(scrollAmount);
    }

    private void updateScrollFromMouse(int mouseY, int trackY, int availableTrack) {
        if (availableTrack <= 0) return;

        var targetThumbY = mouseY - dragGrabOffsetY;
        var relativeY = (float)(targetThumbY - trackY);
        var ratio = Math.clamp(relativeY / availableTrack, 0f, 1f);
        setScrollAmount(ratio * getMaxScroll());
    }

    // GETTERS
    public int getMaxScroll() {return Math.max(0, contentHeight - getRawHeight());}
    public double getScrollAmount() {return scrollAmount;}
    private int getThumbHeight() {
        if (this.contentHeight <= this.getRawHeight()) return this.getRawHeight();
        var visibleRatio = (float) getRawHeight() / this.contentHeight;
        return Math.clamp((int) (getRawHeight() * visibleRatio), 12, getRawHeight());
    }
    private boolean hasScrollBarVisible(){
        if(scrollBarType == Enums.ScrollBarType.FORCED) return true;
        return scrollBarType == Enums.ScrollBarType.AUTO && getMaxScroll() > 0;
    }

    // SETTERS
    public void setScrollAmount(double amount) {scrollAmount = Math.clamp(amount, 0, getMaxScroll());}
}
