package com.tyzsskills.impl.server.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.TyzsSkillsAPI;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

public class ResetCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> reset(){
        return Commands.literal("reset")
                .then(Commands.literal("all")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    var players = EntityArgument.getPlayers(ctx, "targets");
                                    for(var player : players) TyzsSkillsAPI.mod().resetPlayer(player);
                                    return players.size();
                                })))
                .then(Commands.literal("skills")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    var players = EntityArgument.getPlayers(ctx, "targets");
                                    for(var player : players) TyzsSkillsAPI.mod().resetPlayer(player, Enums.ResetType.SKILLS);
                                    return players.size();
                                })))
                .then(Commands.literal("spells")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    var players = EntityArgument.getPlayers(ctx, "targets");
                                    for(var player : players) TyzsSkillsAPI.mod().resetPlayer(player, Enums.ResetType.SPELLS);
                                    return players.size();
                                })))
                .then(Commands.literal("metadata")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    var players = EntityArgument.getPlayers(ctx, "targets");
                                    for(var player : players) TyzsSkillsAPI.mod().resetPlayer(player, Enums.ResetType.METADATA);
                                    return players.size();
                                })))
                .then(Commands.literal("limits")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    var players = EntityArgument.getPlayers(ctx, "targets");
                                    for(var player : players) TyzsSkillsAPI.mod().resetPlayer(player, Enums.ResetType.QUOTAS);
                                    return players.size();
                                })))
                .then(Commands.literal("stats")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    var players = EntityArgument.getPlayers(ctx, "targets");
                                    for(var player : players) TyzsSkillsAPI.mod().resetPlayer(player, Enums.ResetType.STATS);
                                    return players.size();
                                })));
    }
}
