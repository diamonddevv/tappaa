package dev.diamond.tappaa.command.arg;

import net.minecraft.resources.Identifier;

public interface NarrowingIdSuggestionProvider extends NarrowingSuggestionProvider<Identifier> {
    @Override
    default boolean check(String whatTheyAlreadyTyped, String stringifiedSuggestion) {
        String asDefaultId = Identifier.parse(whatTheyAlreadyTyped).toString();
        return stringifiedSuggestion.startsWith(whatTheyAlreadyTyped) || stringifiedSuggestion.startsWith(asDefaultId);
    }
}
