package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.diamond.tappaa.group.GroupTeam;
import net.minecraft.commands.CommandSourceStack;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;

public class TeamSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

    private static final String NAME = "team";

    public static RequiredArgumentBuilder<CommandSourceStack, String> teamArgument() {
        return argument(NAME, StringArgumentType.word())
                .suggests(new TeamSuggestionProvider());
    }

    public static GroupTeam getTeam(CommandContext<CommandSourceStack> ctx) {
        String s = StringArgumentType.getString(ctx, NAME);
        return GroupTeam.MAP.getOrDefault(s, null);
    }

    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        for (GroupTeam groupTeam : GroupTeam.values()) {
            builder.suggest(groupTeam.getId());
        }
        return builder.buildFuture();
    }
}
