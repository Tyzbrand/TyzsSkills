package com.tyzsskills.impl.server.core;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.interfaces.ICore;
import com.tyzsskills.impl.server.debug.Reload;
import com.tyzsskills.impl.server.debug.Repair;
import com.tyzsskills.impl.server.debug.Reset;
import com.tyzsskills.impl.server.payloads.ClientReloadPayload;
import com.tyzsskills.impl.server.payloads.UpdatePayloads;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public class CoreWrapper implements ICore {
    @Override
    public void reloadServer(@NotNull MinecraftServer server) {
        Reload.reload(server);
    }

    @Override
    public void reloadClient(@NotNull ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ClientReloadPayload());
    }

    @Override
    public void resetPlayer(@NotNull ServerPlayer player, @NotNull Enums.ResetType resetType) {
        Reset.reset(player, resetType);
    }

    @Override
    public void syncPlayer(@NotNull ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, UpdatePayloads.getInitPayload(player));
    }

    @Override
    public void repairPlayer(@NotNull ServerPlayer player) {
        Repair.repair(player);
    }
}
