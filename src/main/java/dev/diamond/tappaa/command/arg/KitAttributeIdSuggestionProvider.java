package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.context.CommandContext;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.kit.SavedKits;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class KitAttributeIdSuggestionProvider implements NarrowingIdSuggestionProvider {

    @Override
    public Collection<Identifier> getSuggestable(MinecraftServer server, CommandContext<? extends SuggestionContext> ctx) {

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(server);
        Optional<Kit> kit = kits.getKitFromId(kitId);

        if (kit.isPresent()) {
            return kit.get().getAttributes().keySet();
        }

        return List.of();
    }
}
