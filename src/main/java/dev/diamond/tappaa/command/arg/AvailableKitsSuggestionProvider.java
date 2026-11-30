package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.diamond.tappaa.serial.SavedKits;
import net.minecraft.commands.CommandSourceStack;

import java.util.concurrent.CompletableFuture;

public class AvailableKitsSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

    private final boolean excludeImmutable;

    public AvailableKitsSuggestionProvider(boolean excludeImmutable) {
        this.excludeImmutable = excludeImmutable;
    }

    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        SavedKits.getSavedKits(ctx.getSource().getServer()).getMap().forEach((id, kit) -> {
            if (!excludeImmutable || kit.isMutable()) {
                builder.suggest(id.toString());
            }
        });
        return builder.buildFuture();
    }
}
