package com.tyzsskills.impl.server.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.tyzsskills.Settings;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;

public class MainCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("skills")
                .then(XpCommand.xp().requires(src -> Commands.hasPermission(Settings.Server.DATA_CHANGES_PERM.get())))
                .then(LevelCommand.level().requires(src -> Commands.hasPermission(check(Settings.Server.DATA_CHANGES_PERM.get()))))
                .then(SpCommand.sp().requires(src -> Commands.hasPermission(Settings.Server.DATA_CHANGES_PERM.get())))
                .then(SkillCommand.skill().requires(src -> Commands.hasPermission(Settings.Server.DATA_CHANGES_PERM.get())))
                .then(ReloadCommand.reload())
                .then(ResetCommand.reset().requires(src -> Commands.hasPermission(Settings.Server.RESET_PERM.get())))
                .then(PeekCommand.peek().requires(src -> Commands.hasPermission(Settings.Server.PEEK_PERM.get())))
                .then(DebugCommands.debug());
    }

    private static boolean check(PermissionLevel level){
        return new PermissionCheck.Require(new Permission.HasCommandLevel(level));
    }
}
