package com.tyzsskills;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.events.client.TyzsSkillsClientSetupEvent;
import com.tyzsskills.impl.client.active.SortingManager;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.client.key.Keybinds;
import com.tyzsskills.impl.client.wrappers.TyzsSkillsClientRegistrationWrapper;
import com.tyzsskills.impl.server.core.ErrorManager;
import com.tyzsskills.impl.server.mob_effects.ReprieveMobEffect;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIImage;
import com.tyzsskills.integration.tyzs_lib.ui.models.UIOverlay;
import com.tyzsskills.integration.tyzs_lib.ui.records.UITexture;
import com.tyzsskills.integration.tyzs_lib.ui.renderers.UIOverlayRenderer;
import com.tyzsskills.integration.tyzs_lib.ui.renderers.UIShadowRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Tyzsskills.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = Tyzsskills.MODID, value = Dist.CLIENT)
public class TyzsskillsClient {

    private static net.neoforged.bus.api.IEventBus MOD_BUS;
    public static IEventBus getModBus(){
        if(MOD_BUS == null) throw  new IllegalStateException("Attempt to Access MOD_BUS (client) While it's not yet Initialized.");
        return MOD_BUS;
    }

    public TyzsskillsClient(ModContainer container) {
        MOD_BUS = container.getEventBus();

        Settings.Client.init();
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        getModBus().post(new TyzsSkillsClientSetupEvent(new TyzsSkillsClientRegistrationWrapper()));
    }

    @SubscribeEvent
    static void onModSetup(TyzsSkillsClientSetupEvent event){
        Settings.Client.readSettings();
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) rm -> UIShadowRenderer.clearCache());
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event){
        event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "overlay_renderer"),
                new UIOverlayRenderer());
    }

    @SubscribeEvent
    public static void onClientLogIn(ClientPlayerNetworkEvent.LoggingIn event){
        registerStaticOverlays();
        ErrorManager.printErrors(event.getPlayer(), true);
    }


    @SubscribeEvent
    public static void onClientLogOut(ClientPlayerNetworkEvent.LoggingOut event){
        ClientCache.deleteCache();
        SortingManager.clearData();
        UIOverlayRenderer.clear();
        Settings.Server.resetSettings();
        Tyzsskills.LOGGER.info("CACHE CLEARED");
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event){
        Keybinds.registerKeybinds(event);
    }


    @SubscribeEvent
    public static void onCrosshairRender(RenderGuiLayerEvent.Pre event){
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;

        var player = Minecraft.getInstance().player;
        if(player == null) return;
        if(ReprieveMobEffect.isAffected(player)) event.setCanceled(true);
    }

    //UTILS
    private static void registerStaticOverlays(){
        var overlay = new UIOverlay(0, 0, -1f).withAnchor(Enums.OverlayAnchor.CENTER);
        overlay.withVisibility(() -> {
            var player = Minecraft.getInstance().player;
            return player != null && ReprieveMobEffect.isAffected(Minecraft.getInstance().player);
        });

        var image = new UITexture(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "textures/gui/icons/control_icon.png"), 16, 16);
        overlay.addChild(new UIImage(0, 0, 16, 16, () -> image)
                .withScale(.85f, Enums.ScalePivot.CENTER)
                .withAlpha(() -> .5f));

        UIOverlayRenderer.add(overlay);
    }

}
