package com.tyzsskills.impl.server.payloads;

import com.tyzsskills.Settings;
import com.tyzsskills.Tyzsskills;
import com.tyzsskills.impl.server.debug.Reload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public record CASettingsPayload(Map<String, String> settings) implements CustomPacketPayload{
    public static final CustomPacketPayload.Type<CASettingsPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Tyzsskills.MODID, "settings_payload"));


    public static final StreamCodec<RegistryFriendlyByteBuf, CASettingsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8), CASettingsPayload::settings,
            CASettingsPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type(){
        return TYPE;
    }

    public static void Handle(final CASettingsPayload payload, final IPayloadContext ctx){
        ctx.enqueueWork(() -> {
            for(var setting : payload.settings().entrySet()){
                var source = Settings.Server.getByKey(setting.getKey());
                if(source == null) continue;

                source.safeParse(setting.getValue());
            }

            Settings.Server.saveSettings();
            Reload.reload(ctx.player().getServer());
        });
    }

}

