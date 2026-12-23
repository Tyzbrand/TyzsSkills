package com.tyzsskills.impl.client.active;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tyzsskills.Settings;
import com.tyzsskills.Tyzsskills;
import com.tyzsskills.impl.client.models.InventoryButton;
import com.tyzsskills.integration.tyzs_lib.ui.renderers.UITooltipRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = Tyzsskills.MODID, value = Dist.CLIENT)
public class InventoryButtonRenderer {
    private static InventoryButton inventoryButton;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        var screen = event.getScreen();

        inventoryButton = !isScreenValid(screen) || !Settings.Client.INVENTORY_BUTTON.get()
                ? null
                : new InventoryButton(Settings.Client.INVENTORY_X.get(), Settings.Client.INVENTORY_Y.get(), screen.width, screen.height);
    }

    @SubscribeEvent
    public static void onScreenRenderer(ScreenEvent.Render.Post event){
        var screen = event.getScreen();
        if(inventoryButton == null || !isScreenValid(screen)) return;

        var gui = event.getGuiGraphics();
        var mouseX = event.getMouseX();
        var mouseY = event.getMouseY();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        inventoryButton.draw(gui, mouseX, mouseY, event.getPartialTick());

        var tooltip = inventoryButton.resolveTooltip(mouseX, mouseY);
        if(tooltip != null) UITooltipRenderer.render(gui, tooltip, mouseX, mouseY, screen.width, screen.height);
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event){
        var screen = event.getScreen();
        if(inventoryButton == null || !isScreenValid(screen)) return;

        var mouseX = (int)event.getMouseX();
        var mouseY = (int)event.getMouseY();

        if(event.getButton() == 0 && inventoryButton.handleClick(mouseX, mouseY)) event.setCanceled(true);
        else if(event.getButton() == 1 && inventoryButton.tryStartDrag(mouseX, mouseY)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseDragged(ScreenEvent.MouseDragged.Pre event) {
        if(inventoryButton == null || !isScreenValid(event.getScreen())) return;

        if(inventoryButton.handleDrag(event.getMouseX(), event.getMouseY(), event.getMouseButton(), event.getDragX(), event.getDragY())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if(inventoryButton == null || !isScreenValid(event.getScreen())) return;

        if(inventoryButton.handleRelease(event.getMouseX(), event.getMouseY(), event.getButton())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if(isScreenValid(event.getScreen())) inventoryButton = null;
    }

    //utils
    private static boolean isScreenValid(Screen screen){
        return screen instanceof InventoryScreen ||screen instanceof CreativeModeInventoryScreen;
    }
}
