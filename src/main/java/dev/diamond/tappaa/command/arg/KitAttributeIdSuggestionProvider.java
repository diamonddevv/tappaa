package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.kit.SavedKits;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class KitAttributeIdSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        if (kit.isPresent()) {
            for (Identifier attributeId : kit.get().getAttributes().keySet()) {
                builder.suggest(attributeId.toString());
            }
        }

        return builder.buildFuture();
    }
}
