package dev.diamond.tappaa.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.command.arg.TeamArgumentProvider;
import dev.diamond.tappaa.duel.Duel;
import dev.diamond.tappaa.duel.DuelManager;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.QuickDuelGroup;
import dev.diamond.tappaa.group.team.GroupTeam;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class GroupCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx, Commands.CommandSelection selection) {
        dispatcher.register(
                literal("group").then(
                        literal("create").requires(PermissionPredicates.custom(GroupCommand::createGroupRequirement, false)).executes(GroupCommand::createGroup)
                ).then(
                        literal("disband").executes(GroupCommand::disbandGroup)
                ).then(
                        literal("invite").then(
                                argument("players", EntityArgument.players()).executes(GroupCommand::inviteToGroup)
                        )
                ).then(
                        literal("leave").executes(GroupCommand::leaveGroup)
                ).then(
                        literal("list").executes(GroupCommand::listGroup)
                ).then(
                        literal("accept").then(
                                argument("uuid", UuidArgument.uuid()).executes(GroupCommand::acceptInvite)
                        )
                ).then(
                        literal("decline").then(
                                argument("uuid", UuidArgument.uuid()).executes(GroupCommand::declineInvite)
                        )
                ).then(
                        literal("kick").then(
                                argument("player", EntityArgument.player()).executes(GroupCommand::kickMemberFromGroup)
                        )
                ).then(
                        literal("team").requires(PermissionPredicates.custom(GroupCommand::managePlayerTeamRequirement, false)).then(
                                argument("player", EntityArgument.player()).then(
                                        TeamArgumentProvider.teamArgument().executes(GroupCommand::managePlayerTeam)
                                ).executes(GroupCommand::managePlayerTeam)
                        )
                )
        );
    }



    private static boolean createGroupRequirement(PermissionContext pctx) {
        if (Tappaa.SERVER_CONFIG.groups.nonOpsCanCreateGroups) {
            return true;
        } else {
            return pctx.permissionLevel().isEqualOrHigherThan(PermissionLevel.ADMINS);
        }
    }

    private static int createGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        if (GroupManager.INSTANCE.getGroup(src).isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_ALREADY_IN_GROUP.create();
        }

        GroupManager.INSTANCE.createGroup(src);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.literal("Successfully created group.").withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int disbandGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_IN_GROUP.create();
        }

        if (group.get().getOwner() != src) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_GROUP_OWNER.create();
        }

        GroupManager.INSTANCE.disbandGroup(group.get(), false); // this sends feedback to the person running the command too
        return 1;
    }

    private static int inviteToGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_IN_GROUP.create();
        }

        if (group.get().getOwner() != src) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_GROUP_OWNER.create();
        }

        if (group.get() instanceof QuickDuelGroup) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_CANT_INVITE_NOW.create();
        }

        List<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "players").stream().toList();

        if (targets.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_ENOUGH_TARGETS_FOR_INVITE.create();
        }

        boolean onlyOne = targets.size() == 1;

        int failures = 0;
        for (ServerPlayer target : targets) {
            if (src == target) {
                failures += 1;
                if (onlyOne) {
                    CommandFeedback.playBadSound(src);
                    throw CommandFeedback.ERROR_CANT_INVITE_SELF.create();
                }
                continue;
            }

            if (group.get().hasMember(target)) {
                failures += 1;
                if (onlyOne) {
                    CommandFeedback.playBadSound(src);
                    throw CommandFeedback.ERROR_PLAYER_ALREADY_IN_GROUP.create();
                }
                continue;
            }

            if (DuelManager.getDuel(target).isPresent()) {
                failures += 1;
                if (onlyOne) {
                    CommandFeedback.playBadSound(src);
                    throw CommandFeedback.ERROR_CANT_INVITE_NOW.create();
                }
                continue;
            }

            group.get().invite(target);
            target.sendSystemMessage(CommandFeedback.target_InvitedToGroupRequest(group.get(), target, false, ctx.getSource().getServer(), null, null));


            group.get().broadcastMessage(CommandFeedback.broadcast_InvitedToGroup(group.get(), target), false);
        }

        if (failures == targets.size()) {
            CommandFeedback.playBadSound(src);
            src.sendSystemMessage(Component.literal("Failed to send all requests.").withStyle(ChatFormatting.DARK_RED));
        } else if (targets.size() == 1) {
            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(CommandFeedback.source_InvitedToGroup(targets.getFirst()));
        } else {
            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(Component.literal("Sent " + (targets.size() - failures) + " requests.").withStyle(ChatFormatting.GREEN));
        }

        return 1;
    }

    private static int leaveGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_IN_GROUP.create();
        }

        if (group.get().getOwner() == src) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_GROUP_OWNER_CANT_LEAVE.create();
        }

        group.get().removeFromGroup(src);
        src.sendSystemMessage(Component.literal("Left group.").withStyle(ChatFormatting.YELLOW));
        group.get().broadcastMessage(CommandFeedback.broadcast_LeftGroup(group.get(), src), true);

        return 1;
    }

    private static int listGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_IN_GROUP.create();
        }

        src.sendSystemMessage(Component.empty()
                .append(TappaaUtil.playerTextComponent(group.get().getOwner(), true, ChatFormatting.BOLD, ChatFormatting.UNDERLINE, ChatFormatting.GOLD))
                .append(Component.literal("'s group:").withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE, ChatFormatting.GOLD)))
        ;
        for (ServerPlayer player : group.get().getMembers()) {
            src.sendSystemMessage(TappaaUtil.playerTextComponent(player));
        }
        for (ServerPlayer player : group.get().getRequestedMembers()) {
            src.sendSystemMessage(TappaaUtil.playerTextComponent(player, ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        return 1;
    }

    private static int acceptInvite(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        if (GroupManager.INSTANCE.getGroup(src).isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_ALREADY_IN_GROUP.create();
        }

        UUID uuid = UuidArgument.getUuid(ctx, "uuid");
        Optional<Group> group = GroupManager.INSTANCE.findGroup(uuid);

        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_GROUP_DOESNT_EXIST.create();
        }

        if (!group.get().isPlayerInvited(src)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_INVITED.create();
        }

        src.sendSystemMessage(CommandFeedback.source_JoinedGroup(group.get()));
        CommandFeedback.playYaySound(src);

        group.get().broadcastMessage(CommandFeedback.broadcast_JoinedGroup(group.get(), src), true);
        group.get().forEachMember(CommandFeedback::playYaySound, true);

        group.get().addToGroup(src);
        group.get().rescindInvite(src);

        return 1;
    }

    private static int declineInvite(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        UUID uuid = UuidArgument.getUuid(ctx, "uuid");
        Optional<Group> group = GroupManager.INSTANCE.findGroup(uuid);

        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_GROUP_DOESNT_EXIST.create();
        }

        if (!group.get().isPlayerInvited(src)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_INVITED.create();
        }

        src.sendSystemMessage(CommandFeedback.source_DeclinedInvite(group.get()));
        CommandFeedback.playBadSound(src);

        Component msg = CommandFeedback.broadcast_DeclinedInvite(group.get(), src);
        group.get().forEachMember(member -> {
            member.sendSystemMessage(msg);
            CommandFeedback.playBadSound(member);
        }, true);

        group.get().rescindInvite(src);

        return 1;
    }

    private static int kickMemberFromGroup(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();

        Optional<Group> group = GroupManager.INSTANCE.getGroup(src);
        if (group.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_IN_GROUP.create();
        }

        if (group.get().getOwner() != src) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_NOT_GROUP_OWNER.create();
        }

        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        if (!group.get().hasMember(target)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_CANT_KICK_NON_MEMBER.create();
        }

        if (src == target) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_CANT_KICK_SELF.create();
        }

        group.get().removeFromGroup(target);

        target.sendSystemMessage(CommandFeedback.target_KickedFromGroup(group.get()));
        CommandFeedback.playBadSound(target);

        group.get().broadcastMessage(CommandFeedback.broadcast_KickedFromGroup(target), true);
        group.get().forEachMember(CommandFeedback::playBadSound, true);

        return 1;
    }

    private static boolean managePlayerTeamRequirement(PermissionContext pctx) {
        return Tappaa.SERVER_CONFIG.groups.allowTeams;
    }

    private static int managePlayerTeam(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer src = ctx.getSource().getPlayerOrException();


        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        Optional<Group> targetGroup = GroupManager.INSTANCE.getGroup(target);
        if (targetGroup.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_NOT_IN_GROUP.create();
        }

        if (!targetGroup.get().areTeamsAllowed()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_TEAMS_NOT_ALLOWED.create();
        }

        Optional<Duel> targetDuel = DuelManager.getDuel(target);
        if (targetDuel.isPresent()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_OTHER_IN_DUEL.create();
        }

        GroupTeam groupTeam;
        try {
            groupTeam = TeamArgumentProvider.getTeam(ctx);
        } catch (Exception _) {
            groupTeam = null;
        }

        CommandFeedback.playYaySound(src);
        if (groupTeam != null) {
            targetGroup.get().getTeamManager().addToTeam(target, groupTeam);

            targetGroup.get().forEachMember(CommandFeedback::playYaySound, true);
            targetGroup.get().broadcastMessage(Component.empty()
                    .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                    .append(Component.literal(" is now in ").withStyle(ChatFormatting.GREEN))
                    .append(groupTeam.getComponent(targetGroup.get().getTeamManager())),
                    true
            );
        } else {
            targetGroup.get().getTeamManager().removeFromTeam(target);

            targetGroup.get().forEachMember(CommandFeedback::playYaySound, true);
            targetGroup.get().broadcastMessage(Component.empty()
                            .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                            .append(Component.literal(" is no longer in any team.").withStyle(ChatFormatting.GREEN)),
                    true
            );
        }

        return 1;
    }

}
