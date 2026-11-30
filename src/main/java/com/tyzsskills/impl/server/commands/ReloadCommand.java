package com.tyzsskills.impl.server.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.tyzsskills.Settings;
import com.tyzsskills.api.TyzsSkillsAPI;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class ReloadCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> reload(){
        return Commands.literal("reload")
                .then(Commands.literal("server")
                        .requires(src -> src.hasPermission(Settings.Server.RELOAD_PERM.get().level()))
                        .executes(ctx -> {
                            TyzsSkillsAPI.mod().reloadServer(ctx.getSource().getServer());
                            return 1;
                        }))
                .then(Commands.literal("client")
                        .executes(ctx -> {
                            var player = ctx.getSource().getPlayer();
                            if (player == null) return 0;
                            TyzsSkillsAPI.mod().reloadClient(player);
                            return 1;
                        }));

    }
}
