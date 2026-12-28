package dev.diamond.tappaa.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.command.arg.AvailableKitsSuggestionProvider;
import dev.diamond.tappaa.command.arg.EffectIdSuggestionProvider;
import dev.diamond.tappaa.command.arg.KitAttributeIdSuggestionProvider;
import dev.diamond.tappaa.command.arg.KitValidSlotArgumentProvider;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.kit.KitAttributeModifier;
import dev.diamond.tappaa.kit.SavedKits;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.*;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class KitCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx, Commands.CommandSelection selection) {
        dispatcher.register(
                literal("kit").requires(PermissionPredicates.custom(KitCommand::checkAllowed, false)).then(
                        literal("frominventory").then(
                                KitCommand.kitArgument(true).then(
                                        argument("player", EntityArgument.player()).executes(KitCommand::kitFromPlayer)
                                )
                        )
                ).then(
                        literal("additem").then(
                                KitCommand.kitArgument(true).then(
                                        KitValidSlotArgumentProvider.kitSlotArgument().executes(KitCommand::kitClearSlot).then(
                                                argument("item", ItemArgument.item()).executes(KitCommand::kitSetItem).then(
                                                        argument("count", IntegerArgument.integer(0)).executes(KitCommand::kitSetItem)
                                                )
                                        )
                                )
                        )
                ).then(
                        literal("removeitem").then(
                                KitCommand.kitArgument(true).then(
                                        KitValidSlotArgumentProvider.kitSlotArgument().executes(KitCommand::kitClearSlot)
                                )
                        )
                ).then(
                        literal("create").then(
                                argument("id", IdentifierArgument.id()).executes(KitCommand::kitCreate).then(
                                        KitCommand.kitArgument(false, "template").executes(KitCommand::kitCreateWithTemplate)
                                )
                        )
                ).then(
                        literal("delete").then(
                                KitCommand.kitArgument(true)
                                        .executes(KitCommand::kitDelete)
                        )
                ).then(
                        literal("fromheld").then(
                                KitCommand.kitArgument(true).then(
                                        KitValidSlotArgumentProvider.kitSlotArgument().then(
                                                argument("from", EntityArgument.player()).executes(KitCommand::kitSetItemHeld)
                                        )
                                )
                        )
                ).then(
                        literal("option").then(
                                KitCommand.kitArgument(true).then(
                                        literal("lives").then(
                                                argument("lives", IntegerArgument.integer(1)).executes(KitCommand::modifyLives)
                                        )
                                ).then(
                                        literal("respawn").then(
                                                argument("respawnTicks", IntegerArgument.integer(0)).executes(KitCommand::modifyRespawnTicks)
                                        )
                                ).then(
                                        literal("ownitems").then(
                                                argument("useOwnItems", BooleanArgument.bool()).executes(KitCommand::modifyOwnItemsFlag)
                                        )
                                ).then(
                                        literal("adventure").then(
                                                argument("useAdventureMode", BooleanArgument.bool()).executes(KitCommand::modifyUsesAdventure)
                                        )
                                ).then(
                                        literal("spread").then(
                                                argument("radius", IntegerArgument.integer(0, 256)).executes(KitCommand::modifySpreadRadius)
                                        )
                                ).then(
                                        literal("title").executes(KitCommand::clearTitle).then(
                                                argument("component", ComponentArgument.textComponent()).executes(KitCommand::modifyTitle)
                                        )
                                ).then(
                                        literal("effects").then(
                                                literal("add").then(
                                                        argument("id", StringArgument.word()).then(
                                                                argument("effect", ResourceArgument.resource(Registries.MOB_EFFECT)).then(
                                                                        argument("potency", IntegerArgument.integer(0, 255)).then(
                                                                                argument("duration", IntegerArgument.integer(0))
                                                                                        .executes(src -> KitCommand.modifyEffectsAdd(src, IntegerArgument.getInteger(src, "duration"), false, false)).then(
                                                                                                argument("ambient", BooleanArgument.bool()).then(
                                                                                                        argument("visible", BooleanArgument.bool()).executes(src ->
                                                                                                                KitCommand.modifyEffectsAdd(src, IntegerArgument.getInteger(src, "duration"), BooleanArgument.getBool(src, "ambient"), BooleanArgument.getBool(src, "visible")))
                                                                                                )
                                                                                        )
                                                                        ).then(
                                                                                literal("infinite").executes(src -> KitCommand.modifyEffectsAdd(src, -1, false, false)).then(
                                                                                        argument("ambient", BooleanArgument.bool()).then(
                                                                                                argument("visible", BooleanArgument.bool()).executes(src ->
                                                                                                        KitCommand.modifyEffectsAdd(src, -1, BooleanArgument.getBool(src, "ambient"), BooleanArgument.getBool(src, "visible")))
                                                                                        )
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        ).then(
                                                literal("remove").then(
                                                        argument("id", StringArgument.word())
                                                                .suggests(SuggestionProviders.serverOnly(new EffectIdSuggestionProvider()))
                                                                .executes(KitCommand::modifyEffectsRemove)
                                                )
                                        ).then(
                                                literal("clear").executes(KitCommand::modifyEffectsClear)
                                        )
                                ).then(
                                        literal("attributes").then(
                                                literal("add").then(
                                                        argument("id", IdentifierArgument.id()).then(
                                                                argument("attribute", ResourceArgument.resource(Registries.ATTRIBUTE)).then(
                                                                        argument("value", DoubleArgument.doubleArg()).then(
                                                                                literal("add").executes(c -> KitCommand.modifyAttributesAdd(c, AttributeModifier.Operation.ADD_VALUE))
                                                                        ).then(
                                                                                literal("multiply_base").executes(c -> KitCommand.modifyAttributesAdd(c, AttributeModifier.Operation.ADD_MULTIPLIED_BASE))
                                                                        ).then(
                                                                                literal("multiply_total").executes(c -> KitCommand.modifyAttributesAdd(c, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL))
                                                                        )
                                                                )
                                                        )
                                                )
                                        ).then(
                                                literal("remove").then(
                                                        argument("id", IdentifierArgument.id())
                                                                .suggests(SuggestionProviders.serverOnly(new KitAttributeIdSuggestionProvider()))
                                                                .executes(KitCommand::modifyAttributesRemove)
                                                )
                                        ).then(
                                                literal("clear").executes(KitCommand::modifyAttributesClear)
                                        )
                                )
                        )
                ).then(
                        literal("info").then(
                                KitCommand.kitArgument(false).executes(KitCommand::showKitInfo)
                        )
                )
        );
    }

    private static boolean checkAllowed(PermissionContext pctx) {
        if (Tappaa.SERVER_CONFIG.allowNonOpsToMakeKits) {
            return true;
        } else {
            return pctx.permissionLevel().isEqualOrHigherThan(PermissionLevel.ADMINS);
        }
    }

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> kitArgument(boolean excludeImmutable) {
        return argument("kit", IdentifierArgument.id())
                .suggests(SuggestionProviders.serverOnly(new AvailableKitsSuggestionProvider(excludeImmutable)));
    }

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> kitArgument(boolean excludeImmutable, String name) {
        return argument(name, IdentifierArgument.id())
                .suggests(SuggestionProviders.serverOnly(new AvailableKitsSuggestionProvider(excludeImmutable)));
    }

    public static void assertKitOwner(CommandContext<CommandSourceStack> ctx, Kit kit) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        if (kit.getAuthorUuid().isPresent()) {
            if (src.isPlayer()) {
                if (!src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                    if (kit.getAuthorUuid().get() != src.getPlayer().getUUID()) {
                        CommandFeedback.playBadSound(src);
                        throw CommandFeedback.ERROR_CANT_EDIT_KIT_NO_PERMISSION.create();
                    }
                }
            }
        }
    }

    public static void assertSlotOkay(CommandContext<CommandSourceStack> ctx, int slot) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        if (!Kit.isSlotOkay(slot)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_BAD_SLOT.create();
        }
    }

    public static void assertKitExists(CommandContext<CommandSourceStack> ctx, Optional<Kit> kit) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        if (kit.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_DOESNT_EXIST.create();
        }
    }

    public static void assertKitMutable(CommandContext<CommandSourceStack> ctx, Kit kit) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        if (!kit.isMutable()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_CANT_EDIT_KIT.create();
        }
    }

    public static void assertKitDeletable(CommandContext<CommandSourceStack> ctx, Kit kit) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        if (!kit.isMutable()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_CANT_DELETE_KIT.create();
        }
    }


    private static int kitFromPlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {

        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        kit.get().setStacks(Kit.getPlayerInventoryCopied(target));
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Items in kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(" updated to ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.playerTextComponent(target, ChatFormatting.GOLD))
                .append(Component.literal("'s inventory.").withStyle(ChatFormatting.GREEN))
        );


        return 1;
    }

    private static int kitSetItem(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        int slot = KitValidSlotArgumentProvider.parseAndGetSlot(ctx);
        ItemInput item = ItemArgument.getItem(ctx, "item");

        int count;
        try {
            count = IntegerArgument.getInteger(ctx, "count");
        } catch (IllegalArgumentException _) {
            count = 1;
        }

        ItemStack stack = item.createItemStack(count);


        if (!Kit.isSlotOkay(slot)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_BAD_SLOT.create();
        }

        kit.get().setItem(slot, stack);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Added ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.itemStackComponent(stack)) // item
                .append(Component.literal(" to kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int kitClearSlot(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        int slot = KitValidSlotArgumentProvider.parseAndGetSlot(ctx);


        if (!Kit.isSlotOkay(slot)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_BAD_SLOT.create();
        }

        kit.get().clearItem(slot);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Cleared slot in kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int kitSetItemHeld(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        int slot = KitValidSlotArgumentProvider.parseAndGetSlot(ctx);
        ServerPlayer target = EntityArgument.getPlayer(ctx, "from");

        ItemStack stack = target.getMainHandItem();

        KitCommand.assertSlotOkay(ctx, slot);

        kit.get().setItem(slot, stack);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Added ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.itemStackComponent(stack)) // item
                .append(Component.literal(" to kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int kitCreate(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier id = IdentifierArgument.getId(ctx, "id");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());

        if (kits.idExists(id)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_ALREADY_EXISTS.create();
        }

        Kit template = Kit.emptyKit().copy();
        template.withMutable(true);
        template.withNoTitle();
        if (src.isPlayer()) template.withAuthor(src.getPlayer().getUUID());
        kits.saveKit(id, template, false);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Created new empty kit as ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), id, template))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int kitCreateWithTemplate(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier id = IdentifierArgument.getId(ctx, "id");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());

        if (kits.idExists(id)) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_ALREADY_EXISTS.create();
        }

        Identifier templateId = IdentifierArgument.getId(ctx, "template");
        Optional<Kit> template = kits.getKitFromId(templateId);

        if (template.isEmpty()) {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_DOESNT_EXIST.create();
        }

        Kit newKit = template.get().copy();
        newKit.withMutable(true);
        newKit.withNoTitle();
        if (src.isPlayer()) newKit.withAuthor(src.getPlayer().getUUID());
        kits.saveKit(id, newKit, false);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Created new kit as ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), id, newKit))
                .append(Component.literal(" using template ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), templateId, kits.getKitFromId(templateId).orElseThrow()))
                .append(Component.literal(" .").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int kitDelete(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitDeletable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        boolean success = kits.remove(kitId);

        if (success) {
            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Deleted kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
            );
        } else {
            CommandFeedback.playBadSound(src);
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Failed to delete kit ").withStyle(ChatFormatting.DARK_RED))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(" (this is probably a bug :[ ).").withStyle(ChatFormatting.DARK_RED))
            );
        }


        return 1;
    }


    private static int modifyLives(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        int i = IntegerArgument.getInteger(ctx, "lives");
        kit.get().withLives(i);

        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Set lives of kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(" to ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(String.valueOf(i)).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int modifyRespawnTicks(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        int i = IntegerArgument.getInteger(ctx, "respawnTicks");
        kit.get().withRespawnTicks(i);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Set respawn ticks of kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(" to ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(String.valueOf(i)).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(". (").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(String.format("%.2f", i / 20f)).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(" seconds)").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }


    private static int modifyOwnItemsFlag(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        boolean bl = BooleanArgument.getBool(ctx, "useOwnItems");
        kit.get().withUsesStacks(bl);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Set kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(" to use ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(bl ? "each player's own items." : "kit items.").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int modifyUsesAdventure(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        boolean bl = BooleanArgument.getBool(ctx, "useAdventureMode");
        kit.get().withAdventureMode(bl);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Set kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(" to use ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(bl ? "adventure mode." : "survival mode.").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int modifySpreadRadius(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        int i = IntegerArgument.getInteger(ctx, "radius");
        kit.get().withSpreadDistance(i);
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        if (i > 0) {
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Set spawn spread radius of kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(" to ").withStyle(ChatFormatting.GREEN))
                    .append(Component.literal(String.valueOf(i)).withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" blocks.").withStyle(ChatFormatting.GREEN))
            );
        } else {
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Removed spawn spread radius of kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(" (players will start from their own positions)").withStyle(ChatFormatting.GREEN))
            );
        }

        return 1;
    }

    private static int modifyTitle(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        Component c = ComponentArgument.getResolvedComponent(ctx, "component");
        kit.get().withTitle(c);

        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Set title of kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int clearTitle(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        kit.get().withNoTitle();

        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Cleared title of kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int modifyEffectsAdd(CommandContext<CommandSourceStack> ctx, int duration, boolean ambient, boolean visible) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        String id = StringArgument.getString(ctx, "id");
        Holder.Reference<MobEffect> effect = ResourceArgument.getResource(ctx, "effect", Registries.MOB_EFFECT);
        int potency = IntegerArgument.getInteger(ctx, "potency");

        if (!kit.get().getStatusEffects().containsKey(id)) {
            kit.get().withStatusEffect(id, new MobEffectInstance(effect, duration, potency, ambient, visible));
            kits.saveKit(kitId, kit.get(), true);

            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Added effect to kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
            );
        } else {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_EFFECT_ALREADY_EXISTS.create();
        }

        return 1;
    }

    private static int modifyEffectsRemove(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        String id = StringArgument.getString(ctx, "id");

        if (kit.get().getStatusEffects().containsKey(id)) {
            kit.get().withoutStatusEffect(id);
            kits.saveKit(kitId, kit.get(), true);

            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Removed effect from kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
            );
        } else {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_EFFECT_DOESNT_EXIST.create();
        }

        return 1;
    }

    private static int modifyEffectsClear(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        kit.get().withoutStatusEffects();
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Removed all effects from kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }

    private static int modifyAttributesAdd(CommandContext<CommandSourceStack> ctx, AttributeModifier.Operation operation) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        Identifier id = IdentifierArgument.getId(ctx, "id");
        Holder<Attribute> attribute = ResourceArgument.getAttribute(ctx, "attribute");
        double val = DoubleArgument.getDouble(ctx, "value");

        if (!kit.get().getAttributes().containsKey(id)) {
            kit.get().withAttribute(new KitAttributeModifier(
                    attribute,
                    new AttributeModifier(id, val, operation)
            ));
            kits.saveKit(kitId, kit.get(), true);

            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Added attribute to kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
            );

            return 1;
        } else {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_ATTRIBUTE_ALREADY_EXISTS.create();
        }
    }

    private static int modifyAttributesRemove(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        Identifier id = IdentifierArgument.getId(ctx, "id");

        if (kit.get().getAttributes().containsKey(id)) {

            kit.get().withoutAttribute(id);
            kits.saveKit(kitId, kit.get(), true);

            CommandFeedback.playYaySound(src);
            src.sendSystemMessage(Component.empty()
                    .append(Component.literal("Removed attribute from kit ").withStyle(ChatFormatting.GREEN))
                    .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                    .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
            );
        } else {
            CommandFeedback.playBadSound(src);
            throw CommandFeedback.ERROR_KIT_ATTRIBUTE_DOESNT_EXIST.create();
        }

        return 1;
    }

    private static int modifyAttributesClear(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(ctx.getSource().getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);
        KitCommand.assertKitMutable(ctx, kit.get());
        KitCommand.assertKitOwner(ctx, kit.get());

        kit.get().withoutStatusEffects();
        kits.saveKit(kitId, kit.get(), true);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("Removed all attributes from kit ").withStyle(ChatFormatting.GREEN))
                .append(TappaaUtil.kitComponent(src.getServer(), src.getPlayer(), kitId, kit.get()))
                .append(Component.literal(".").withStyle(ChatFormatting.GREEN))
        );

        return 1;
    }


    private static int showKitInfo(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();

        Identifier kitId = IdentifierArgument.getId(ctx, "kit");
        SavedKits kits = SavedKits.getSavedKits(src.getServer());
        Optional<Kit> kit = kits.getKitFromId(kitId);

        KitCommand.assertKitExists(ctx, kit);

        CommandFeedback.playYaySound(src);
        src.sendSystemMessage(Component.empty()
                .append(Component.literal("[").withStyle(ChatFormatting.GREEN))
                .append(Component.empty().append(
                        kit.get().getTitle().isPresent() ?
                                kit.get().getTitle().get() :
                                Component.literal(kitId.toString())
                ).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal("]").withStyle(ChatFormatting.GREEN)));
        src.sendSystemMessage(TappaaUtil.kitInfoComponent(src.getServer(), src.getPlayer(), kitId, kit.get()));

        return 1;
    }

}
