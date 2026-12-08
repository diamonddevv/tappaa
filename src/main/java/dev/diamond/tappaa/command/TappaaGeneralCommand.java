package dev.diamond.tappaa.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.command.arg.TeamSuggestionProvider;
import dev.diamond.tappaa.duel.*;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.QuickDuelGroup;
import dev.diamond.tappaa.group.GroupTeam;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.maailma.ILikeMossItsANiceBlock;
import dev.diamond.tappaa.kit.SavedKits;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.Optional;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;


public class TappaaGeneralCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx, Commands.CommandSelection selection) {

        dispatcher.register(
                literal("tappaa").executes(TappaaGeneralCommand::version).then(
                        literal("help").executes(TappaaGeneralCommand::getHelp)
                ).then(
                        literal("dev").requires(src -> FabricLoaderImpl.INSTANCE.isDevelopmentEnvironment() || src.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))).then(
                                literal("forcegroup").then(
                                        argument("players", EntityArgument.players()).executes(TappaaGeneralCommand::devForceCreateGroup)
                                )
                        ).then(
                                literal("uuid").then(
                                        argument("player", EntityArgument.player()).then(
                                                literal("group").executes(TappaaGeneralCommand::devGetGroupUuid)
                                        ).then(
                                                literal("duel").executes(TappaaGeneralCommand::devGetDuelUuid)
                                        )
                                )
                        ).then(
                                literal("forceinvite").then(
                                        argument("players", EntityArgument.players()).executes(TappaaGeneralCommand::devForceInvite)
                                )
                        ).then(
                                literal("forceteam").then(
                                        argument("player", EntityArgument.player()).then(
                                                TeamSuggestionProvider.teamArgument().executes(TappaaGeneralCommand::devForceTeam)
                                        ).executes(TappaaGeneralCommand::devForceTeam)
                                )
                        ).then(
                                literal("forceduel").then(
                                        argument("player", EntityArgument.player()).then(
                                                KitCommand.kitArgument(false).executes(TappaaGeneralCommand::devForceDuelDirect)
                                        )
                                )
                        ).then(
                                literal("mmmmmossssss").executes(TappaaGeneralCommand::devTestWorldTp)
                        ).then(
                                literal("nothing").executes(TappaaGeneralCommand::devTestVoidWorld)
                        ).then(
                                literal("kitinspect").then(
                                        KitCommand.kitArgument(false).executes(TappaaGeneralCommand::devInspectKit)
                                )
                        )
                )
        );
    }

    private static int getHelp(CommandContext<CommandSourceStack> ctx) {
        try {
            ctx.getSource().sendSystemMessage(Component.empty()
                    .append(Component.literal("tappaa docs: "))
                    .append(Component.literal("[click]").withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE, ChatFormatting.YELLOW)
                            .withStyle(Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(new URI("https://diamonddevv.github.io/tappaa/")))))
            );
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

        return 1;
    }

    private static int version(CommandContext<CommandSourceStack> ctx) {

        ModContainer mod = FabricLoaderImpl.INSTANCE.getModContainer(Tappaa.MOD_ID).orElseThrow();

        ctx.getSource().sendSystemMessage(Component.empty()
                .append(Component.literal("Server is running: ").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC))
                .append(Component.literal("tappaa").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append(" ")
                .append(Component.empty()
                        .append("v")
                        .append(Component.literal(mod.getMetadata().getVersion().getFriendlyString()))
                        .append(FabricLoaderImpl.INSTANCE.isDevelopmentEnvironment() ? "-indev" : "")
                ).withStyle(ChatFormatting.AQUA)
        );

        return 1;
    }

    private static int devForceCreateGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        if (GroupManager.INSTANCE.getGroup(src).isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_ALREADY_IN_GROUP.create();
        }

        Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "players");

        // remove from groups, disband if theyre the owner (ill make an owner-swap thing later)
        for (ServerPlayer player : players) {
            if (player == src) {
                continue;
            }

            Optional<Group> group = GroupManager.INSTANCE.getGroup(player);
            if (group.isPresent()) {
                if (group.get().getOwner() == player) {
                    GroupManager.INSTANCE.disbandGroup(group.get(), false);
                } else {
                    group.get().removeFromGroup(player);

                    player.sendSystemMessage(CommandFeedback.target_KickedFromGroup(group.get()));
                    CommandFeedback.playBadSound(player);

                    group.get().broadcastMessage(CommandFeedback.broadcast_KickedFromGroup(player), true);
                    group.get().forEachMember(CommandFeedback::playBadSound, true);
                }
            }
        }

        Group newGroup = GroupManager.INSTANCE.createGroup(src);

        players.forEach(player -> {
            newGroup.addToGroup(player);
            CommandFeedback.playYaySound(player);
            player.sendSystemMessage(Component.empty()
                    .append(Component.literal("You have been forcefully added to ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.playerTextComponent(src, ChatFormatting.GOLD))
                    .append(Component.literal("'s group.").withStyle(ChatFormatting.GREEN))

            );
        });

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.literal("Succesfully force-created group.").withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int devForceInvite(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_IN_GROUP.create();
        }

        Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "players");

        for (ServerPlayer player : players) {
            if (player == src) {
                continue;
            }

            GroupManager.INSTANCE.getGroup(player).ifPresent(playerGroup -> {
                if (playerGroup.getOwner() == player) {
                    GroupManager.INSTANCE.disbandGroup(group.get(), false);
                } else {
                    playerGroup.removeFromGroup(player);

                    player.sendSystemMessage(CommandFeedback.target_KickedFromGroup(group.get()));
                    CommandFeedback.playBadSound(player);

                    playerGroup.broadcastMessage(CommandFeedback.broadcast_KickedFromGroup(player), true);
                    playerGroup.forEachMember(CommandFeedback::playBadSound, true);

                }
            });
        }

        players.forEach(player -> {
            group.get().addToGroup(player);
            CommandFeedback.playYaySound(player);
            player.sendSystemMessage(Component.empty()
                    .append(Component.literal("You have been forcefully added to ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.playerTextComponent(src, ChatFormatting.GOLD))
                    .append(Component.literal("'s group.").withStyle(ChatFormatting.GREEN))

            );
        });

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.literal("Succesfully force-invited player(s).").withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int devForceDuelDirect(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);

        Optional<Duel> duel = DuelManager.INSTANCE.getDuel(src);
        if (duel.isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_ALREADY_IN_DUEL.create();
        }

        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        Optional<Group> targetGroup = GroupManager.INSTANCE.getGroup(target);
        if (targetGroup.isPresent()) {
            if (!(group.isPresent() && targetGroup.equals(group))) {
                CommandFeedback.playBadSound(src);
                throw CommandFeedback.ERROR_OTHER_IN_GROUP.create();
            }
        }

        Optional<Duel> targetDuel = DuelManager.INSTANCE.getDuel(target);
        if (targetDuel.isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_IN_DUEL.create();
        }

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        Optional<Kit> kit = SavedKits.getSavedKits(ctx.getSource().getServer()).getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);


        target.sendSystemMessage(Component.empty()
                .append(Component.literal("You are forcefully dueling ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.playerTextComponent(src, ChatFormatting.GOLD))
        );

        if (group.isEmpty()) {
            QuickDuelGroup duelGroup = GroupManager.INSTANCE.createQuickDuelGroup(src, kit.get());
            duelGroup.addToGroup(target);
            DuelManager.INSTANCE.createDuelFromGroup(duelGroup, kit.get(), true);
        } else {
            if (target != src) group.get().addToGroup(target);
            DuelManager.INSTANCE.createDuelFromGroup(group.get(), kit.get(), false);
        }

        return 1;
    }

    private static int devForceTeam(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();


        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        Optional<Group> targetGroup = GroupManager.INSTANCE.getGroup(target);
        if (targetGroup.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_NOT_IN_GROUP.create();
        }

        Optional<Duel> targetDuel = DuelManager.INSTANCE.getDuel(target);
        if (targetDuel.isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_IN_DUEL.create();
        }

        GroupTeam groupTeam;
        try {
            groupTeam = TeamSuggestionProvider.getTeam(ctx);
        } catch (Exception _) {
            groupTeam = null;
        }

        CommandFeedback.playYaySound(src);
        if (groupTeam != null) {
            targetGroup.get().addToTeam(groupTeam, target);

            target.sendSystemMessage(Component.empty()
                    .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                    .append(Component.literal(" is now in ").withStyle(ChatFormatting.GREEN))
                    .append(groupTeam.getComponent())
            );
        } else {
            targetGroup.get().removeFromTeam(target);

            target.sendSystemMessage(Component.empty()
                    .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                    .append(Component.literal(" is now in no team.").withStyle(ChatFormatting.GREEN))
            );
        }

        return 1;
    }

    private static int devGetGroupUuid(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        Optional<Group> group = GroupManager.INSTANCE.getGroup(target);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_NOT_IN_GROUP.create();
        }

        src.sendSystemMessage(Component.empty()
                .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                .append(Component.literal(" is a part of ").withStyle(ChatFormatting.WHITE))
                .append(TappaaUtil.playerTextComponent(group.get().getOwner(), ChatFormatting.BOLD, ChatFormatting.UNDERLINE, ChatFormatting.GOLD))
                .append(Component.literal("'s group").withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE, ChatFormatting.GOLD))
                .append(Component.literal(" with UUID ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("[").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(group.get().getGroupUuid().toString())
                        .withStyle(ChatFormatting.AQUA)
                        .withStyle(Style.EMPTY.withClickEvent(new ClickEvent.CopyToClipboard(group.get().getGroupUuid().toString())))
                        .withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click"))))
                )
                .append(Component.literal("]").withStyle(ChatFormatting.GREEN))
        );
        return 1;
    }

    private static int devGetDuelUuid(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");


        Optional<Duel> duel = DuelManager.INSTANCE.getDuel(target);
        if (duel.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_NOT_IN_DUEL.create();
        }

        src.sendSystemMessage(Component.empty()
                .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                .append(Component.literal(" is a part of a duel with UUID: ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("[").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(duel.get().getUuid().toString())
                        .withStyle(ChatFormatting.AQUA)
                        .withStyle(Style.EMPTY.withClickEvent(new ClickEvent.CopyToClipboard(duel.get().getUuid().toString())))
                )
                .append(Component.literal("]").withStyle(ChatFormatting.GREEN))
        );
        return 1;
    }


    private static int devTestWorldTp(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        try {
            ILikeMossItsANiceBlock.computahMakeMeAVeryMossyWorld(ctx.getSource().getServer(), ctx.getSource().getPlayerOrException());
        } catch (Exception e) {
            Tappaa.LOGGER.error("FUCK", e);
        }
        return 1;
    }

    private static int devTestVoidWorld(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        try {
            ILikeMossItsANiceBlock.heyJimmyGimmeAWorldWithNothin(ctx.getSource().getServer(), ctx.getSource().getPlayerOrException());
        } catch (Exception e) {
            Tappaa.LOGGER.error("FUCK", e);
        }
        return 1;
    }

    private static int devInspectKit(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(src.getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);

        throw CommandFeedback.ERROR_FUCK_YOU.create();
    }
}
