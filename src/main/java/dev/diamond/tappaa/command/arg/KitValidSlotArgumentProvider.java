package dev.diamond.tappaa.command.arg;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.diamond.tappaa.kit.Kit;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.MinecraftServer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static net.minecraft.commands.Commands.argument;

public class KitValidSlotArgumentProvider implements NarrowingSuggestionProvider<String> {

    private static final String NAME = "slot";
    private static Map<String, Integer> SLOT_MAP;

    public static RequiredArgumentBuilder<CommandSourceStack, String> kitSlotArgument() {
        return argument(NAME, StringArgument.word())
                .suggests(SuggestionProviders.serverOnly(new KitValidSlotArgumentProvider()));
    }

    public static int parseAndGetSlot(CommandContext<CommandSourceStack> ctx) {
        String s = StringArgumentType.getString(ctx, NAME);
        return SLOT_MAP.get(s);
    }


    @Override
    public Collection<String> getSuggestable(MinecraftServer server, CommandContext<? extends SuggestionContext> ctx) {
        return SLOT_MAP.keySet();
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
