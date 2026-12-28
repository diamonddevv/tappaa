package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.diamond.tappaa.kit.SavedKits;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AvailableKitsSuggestionProvider implements NarrowingSuggestionProvider<String> {

    private final boolean excludeImmutable;

    public AvailableKitsSuggestionProvider(boolean excludeImmutable) {
        this.excludeImmutable = excludeImmutable;
    }

    @Override
    public Collection<String> getSuggestable(MinecraftServer server, CommandContext<? extends SuggestionContext> ctx) {
        ArrayList<String> list = new ArrayList<>();
        SavedKits.getSavedKits(server).getMap().forEach((id, kit) -> {
            if (!excludeImmutable || kit.isMutable()) {
                list.add(id.toString());
            }
        });
        return list;
    }
}
