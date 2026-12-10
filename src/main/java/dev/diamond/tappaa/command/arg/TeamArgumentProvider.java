package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.group.team.GroupTeamResourceReloadListener;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;

import java.util.Collection;

import static net.minecraft.commands.Commands.argument;

public class TeamArgumentProvider implements NarrowingIdSuggestionProvider {

    private static final String NAME = "team";

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> teamArgument() {
        TeamArgumentProvider provider = new TeamArgumentProvider();
        return argument(NAME, IdentifierArgument.id())
                .suggests(provider);
    }

    public static GroupTeam getTeam(CommandContext<CommandSourceStack> ctx) {
        Identifier id = IdentifierArgument.getId(ctx, NAME);
        return GroupTeamResourceReloadListener.TEAMS.getOrDefault(id, null);
    }

    @Override
    public Collection<Identifier> getSuggestable(CommandContext<CommandSourceStack> ctx) {
        return GroupTeamResourceReloadListener.TEAMS.keySet();
    }

}
