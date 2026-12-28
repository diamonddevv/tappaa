package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.IdentifierException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public interface NarrowingSuggestionProvider<T> extends ServerOnlyCustomSuggestion {

    Collection<T> getSuggestable(MinecraftServer server, CommandContext<? extends SuggestionContext> ctx);

    default boolean check(String whatTheyAlreadyTyped, String stringifiedSuggestion) {
        return stringifiedSuggestion.startsWith(whatTheyAlreadyTyped);
    }

    @Override
    default CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> ctx, SuggestionsBuilder builder) {

        for (T id : getSuggestable(server, ctx)) {
            String suggestion = id.toString();

            char[] commandSoFar = ctx.getInput().toCharArray();

            boolean show = false;
            boolean justShowEverything = commandSoFar[commandSoFar.length-1] == ' ';

            String[] sections = ctx.getInput().split(" ");

            try {
                if (!justShowEverything) {
                    String whatTheyAlreadyTyped = sections[sections.length - 1];
                    show = check(whatTheyAlreadyTyped, suggestion);
                }
            } catch (IdentifierException _) {}

            if (justShowEverything || show) {
                builder.suggest(suggestion);
            }
        }

        return builder.buildFuture();
    }
}
