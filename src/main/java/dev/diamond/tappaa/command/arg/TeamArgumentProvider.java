package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.group.team.GroupTeamResourceReloadListener;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;

public class TeamArgumentProvider implements NarrowingIdSuggestionProvider {

    private static final String NAME = "team";

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> teamArgument() {
        TeamArgumentProvider provider = new TeamArgumentProvider();
        return argument(NAME, IdentifierArgument.id())
                .suggests(SuggestionProviders.serverOnly(provider));
    }

    public static GroupTeam getTeam(CommandContext<CommandSourceStack> ctx) {
        Identifier id = IdentifierArgument.getId(ctx, NAME);
        return GroupTeamResourceReloadListener.TEAMS.getOrDefault(id, null);
    }

    @Override
    public Collection<Identifier> getSuggestable(MinecraftServer server, CommandContext<? extends SuggestionContext> ctx) {
        return GroupTeamResourceReloadListener.TEAMS.keySet();
    }
}
