package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.kit.Kit;
import net.minecraft.commands.CommandSourceStack;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;

public class KitValidSlotArgumentProvider implements SuggestionProvider<CommandSourceStack> {

    private static final String NAME = "slot";
    private static Map<String, Integer> SLOT_MAP;

    public static RequiredArgumentBuilder<CommandSourceStack, String> kitSlotArgument() {
        return argument(NAME, StringArgumentType.word())
                .suggests(new KitValidSlotArgumentProvider());
    }

    public static int parseAndGetSlot(CommandContext<CommandSourceStack> ctx) {
        String s = StringArgumentType.getString(ctx, NAME);
        return SLOT_MAP.get(s);
    }


    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        SLOT_MAP.keySet().forEach(builder::suggest);
        return builder.buildFuture();
    }


    static {
        HashMap<String, Integer> slotMap = new HashMap<>();

        // hotbar
        for (int i = 0; i < Kit.HOTBAR_SLOTS; i++) {
            slotMap.put("hotbar." + i, i + Kit.HOTBAR_SLOTS_OFFSET);
        }

        // inventory
        for (int i = 0; i < Kit.INVENTORY_SLOTS; i++) {
            slotMap.put("inventory." + i, i + Kit.INVENTORY_SLOTS_OFFSET);
        }

        // other
        slotMap.put("armor.head", Kit.HELMET_SLOT);
        slotMap.put("armor.chest", Kit.CHESTPLATE_SLOT);
        slotMap.put("armor.legs", Kit.LEGGINGS_SLOT);
        slotMap.put("armor.feet", Kit.BOOTS_SLOT);
        slotMap.put("offhand", Kit.OFFHAND_SLOT);

        SLOT_MAP = slotMap;
    }
}
