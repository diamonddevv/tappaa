package dev.diamond.tappaa.kit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.duel.Duel;
import dev.diamond.tappaa.duel.DuelManager;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.*;
import java.util.List;
import java.util.function.Predicate;

public class Kit {

    // todo: try to figure out where the player moves items to in their inventory so that it
    //       stays when the items are regiven
    //       -
    //       the best way might be with some nbt fuckery, store which slot an item WAS in when they were given
    //       then when they die, check what slot it is in now, back reference the old slot to fetch the item and
    //       put it in the new one

    // todo: potentially readd ui to customise kit items, using a hacked-up version of creative mode and the players inventory
    //       alternate option; add sgui as a dependency. almost definetely something i want to use anyway, and im already
    //       using other dependencies. if i can jij it its okie dokie.

    public static final int HELMET_SLOT = 39;
    public static final int CHESTPLATE_SLOT = 38;
    public static final int LEGGINGS_SLOT = 37;
    public static final int BOOTS_SLOT = 36;
    public static final int OFFHAND_SLOT = 40;

    public static final int INVENTORY_SLOTS_OFFSET = 9;
    public static final int HOTBAR_SLOTS_OFFSET = 0;
    public static final int HOTBAR_SLOTS = 9;
    public static final int INVENTORY_SLOTS = 27;

    private static final Codec<Integer> INTEGER_KEY_CODEC = Codec.STRING.comapFlatMap(s -> {
                try {
                    return DataResult.success(Integer.parseInt(s));
                } catch (NumberFormatException e) {
                    return DataResult.error(() -> "tried to decode some key that wasnt an int: " + s);
                }
            },
            String::valueOf
    );

    public static final Codec<Kit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(INTEGER_KEY_CODEC, ItemStack.CODEC).fieldOf("stacks").forGetter(Kit::getMappedItems),
            Codec.INT .fieldOf("lives")             .forGetter(Kit::getLives),
            Codec.INT .fieldOf("respawn_ticks")     .forGetter(Kit::getRespawnTicks),
            Codec.BOOL.fieldOf("uses_stacks")       .forGetter(Kit::getUsesStacks),
            Codec.BOOL.fieldOf("mutable")           .forGetter(Kit::isMutable),
            Codec.BOOL.fieldOf("adventure")         .forGetter(Kit::getUsesAdventure),
            Codec.INT .fieldOf("spread_distance")   .forGetter(Kit::getSpreadDistance),
            Codec.unboundedMap(Codec.STRING, MobEffectInstance.CODEC).fieldOf("status_effects").forGetter(Kit::getStatusEffects),
            Codec.unboundedMap(Identifier.CODEC, KitAttributeModifier.CODEC).fieldOf("attributes").forGetter(Kit::getAttributes),

            UUIDUtil.CODEC.optionalFieldOf("author").forGetter(Kit::getAuthorUuid),
            ComponentSerialization.CODEC.optionalFieldOf("title").forGetter(Kit::getTitle)
    ).apply(instance, Kit::decodec));

    public static final int DEFAULT_KIT_LIVES = 3;

    public static final int DEFAULT_KIT_RESPAWN_TICKS = 5 * 20;

    private static final String IS_OF_KIT_CUSTOM_DATA_TAG = Tappaa.id("is_of_kit").toString();
    private static final String KIT_SLOT_CUSTOM_DATA_TAG = Tappaa.id("kit_slot").toString();

    private static final Identifier DEFAULT_KIT_ID = Tappaa.id("default");
    public static Predicate<ItemStack> IS_PART_OF_KIT = stack -> {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.copyTag().contains(IS_OF_KIT_CUSTOM_DATA_TAG);
    };

    private static final Identifier DEFAULT_NO_STACK_KIT_ID = Tappaa.id("no_kit"); // ironically, no kit is a kit

    public HashMap<Integer, ItemStack> items;
    private int lives;

    private int respawnTicks;
    private boolean usesStacks;
    private boolean mutable;
    private boolean usesAdventureMode;
    private int spreadDistance;
    private HashMap<String, MobEffectInstance> effects;
    private HashMap<Identifier, KitAttributeModifier> attributes;
    private Optional<UUID> authorUuid;
    private Optional<Component> title;

    public Kit() {
        this.items = new HashMap<>();

        this.lives = DEFAULT_KIT_LIVES;
        this.respawnTicks = DEFAULT_KIT_RESPAWN_TICKS;
        this.usesStacks = true;
        this.mutable = false;
        this.usesAdventureMode = false;
        this.spreadDistance = 0;
        this.authorUuid = Optional.empty();
        this.title = Optional.empty();
        this.effects = new HashMap<>();
        this.attributes = new HashMap<>();
    }

    private static Kit decodec(Map<Integer, ItemStack> stacks, int lives, int respawnTicks, boolean usesStacks, boolean overwriteable, boolean adventure, int spreadDistance, Map<String, MobEffectInstance> effects, Map<Identifier, KitAttributeModifier> attributes, Optional<UUID> authorUuid, Optional<Component> title) {
        Kit kit = new Kit();

        kit.items = new HashMap<>(stacks);
        kit.lives = lives;
        kit.respawnTicks = respawnTicks;
        kit.usesStacks = usesStacks;
        kit.mutable = overwriteable;
        kit.usesAdventureMode = adventure;
        kit.spreadDistance = spreadDistance;
        kit.effects = new HashMap<>(effects);
        kit.attributes = new HashMap<>(attributes);
        kit.authorUuid = authorUuid;
        kit.title = title;

        return kit;
    }

    public static List<ItemStack> getCopyOfItems(ServerPlayer player, boolean excludeKitTagged) {
        List<ItemStack> items = new ArrayList<>();

        for (ItemStack item : player.getInventory()) {
            if (excludeKitTagged && IS_PART_OF_KIT.test(item)) {
                continue;
            }

            items.add(item.copy());
        }

        return items;
    }

    public static void saveDefaultKits(MinecraftServer minecraftServer) {
        SavedKits kits = SavedKits.getSavedKits(minecraftServer);

        kits.saveKit(DEFAULT_KIT_ID, defaultKit(), true);
        kits.saveKit(DEFAULT_NO_STACK_KIT_ID, defaultNoStackKit(), true);
    }

    public HashMap<Integer, ItemStack> prepareKitItems(ServerPlayer player, Duel duel) {
        HashMap<Integer, ItemStack> stacks = new HashMap<>();

        HashMap<Integer, ItemStack> source;
        if (this.getUsesStacks()) {
            source = this.items;
        } else {
            source = getPlayerInventoryCopied(player);
        }

        for (int slot : source.keySet()) {
            if (source.containsKey(slot)) {
                if (source.get(slot) != ItemStack.EMPTY) {
                    stacks.put(slot, Kit.copiedWithModifiedDuelNbt(
                            source.getOrDefault(slot, ItemStack.EMPTY), duel, slot
                    ));
                }
            }
        }

        return stacks;

    }

    public static Optional<UUID> getDuelUuidOfStack(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);

        return data.copyTag().getIntArray(IS_OF_KIT_CUSTOM_DATA_TAG)
                .map(UUIDUtil::uuidFromIntArray);

    }

    public static HashMap<Integer, ItemStack> getPlayerInventoryCopied(ServerPlayer player) {
        HashMap<Integer, ItemStack> stacks = new HashMap<>();

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            stacks.put(i, player.getInventory().getItem(i).copy());
        }

        return stacks;
    }

    public static void setPlayerInventory(ServerPlayer player, HashMap<Integer, ItemStack> stacks) {
        for (int slot : stacks.keySet()) {
            ItemStack stack = stacks.get(slot).copy();
            player.getInventory().setItem(slot, stack);
        }
    }

    public static void clearPlayerInventory(ServerPlayer player, boolean kitTaggedOnly) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!kitTaggedOnly || IS_PART_OF_KIT.test(stack)) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
    }


    public Kit withLives(int lives) {
        this.lives = lives;
        return this;
    }

    public Kit withRespawnTicks(int respawnTicks) {
        this.respawnTicks = respawnTicks;
        return this;
    }

    public Kit withUsesStacks(boolean usesStacks) {
        this.usesStacks = usesStacks;
        return this;
    }

    public Kit withMutable(boolean mutable) {
        this.mutable = mutable;
        return this;
    }

    public Kit withAdventureMode(boolean adventure) {
        this.usesAdventureMode = adventure;
        return this;
    }

    public Kit withSpreadDistance(int spreadDistance) {
        this.spreadDistance = spreadDistance;
        return this;
    }

    public Kit withStatusEffect(String id, MobEffectInstance mobEffectInstance) {
        this.effects.put(id, mobEffectInstance);
        return this;
    }

    public Kit withoutStatusEffect(String id) {
        this.effects.remove(id);
        return this;
    }

    public Kit withoutStatusEffects() {
        this.effects = new HashMap<>();
        return this;
    }

    public Kit withAttribute(KitAttributeModifier attribute) {
        this.attributes.put(attribute.modifier().id(), attribute);
        return this;
    }

    public Kit withoutAttribute(Identifier id) {
        this.attributes.remove(id);
        return this;
    }

    public Kit withoutAttributes() {
        this.attributes = new HashMap<>();
        return this;
    }

    public Kit withAuthor(UUID uuid) {
        this.authorUuid = Optional.of(uuid);
        return this;
    }

    public Kit withNoAuthor() {
        this.authorUuid = Optional.empty();
        return this;
    }

    public Kit withTitle(Component title) {
        this.title = Optional.of(title);
        return this;
    }

    public Kit withNoTitle() {
        this.title = Optional.empty();
        return this;
    }

    public Kit withHelmet(ItemStack stack) {
        setItem(HELMET_SLOT, stack);
        return this;
    }

    public Kit withChestplate(ItemStack stack) {
        setItem(CHESTPLATE_SLOT, stack);
        return this;
    }

    public Kit withLeggings(ItemStack stack) {
        setItem(LEGGINGS_SLOT, stack);
        return this;
    }

    public Kit withBoots(ItemStack stack) {
        setItem(BOOTS_SLOT, stack);
        return this;
    }

    public Kit withOffhand(ItemStack stack) {
        setItem(OFFHAND_SLOT, stack);
        return this;
    }

    public Kit withHotbar(ItemStack stack, int hotbarSlot) {
        if (hotbarSlot >= 0 && hotbarSlot < HOTBAR_SLOTS) {
            setItem(HOTBAR_SLOTS_OFFSET + hotbarSlot, stack);
        }
        return this;
    }

    public Kit withInventory(ItemStack stack, int inventorySlot) {
        if (inventorySlot >= 0 && inventorySlot < INVENTORY_SLOTS) {
            setItem(INVENTORY_SLOTS_OFFSET + inventorySlot, stack);
        }
        return this;
    }


    public void setStacks(HashMap<Integer, ItemStack> stacks) {
        HashMap<Integer, ItemStack> emptyRemoved = new HashMap<>();
        for (Map.Entry<Integer, ItemStack> entry : stacks.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                emptyRemoved.put(entry.getKey(), entry.getValue());
            }
        }
        this.items = emptyRemoved;
    }

    public void setItem(int slot, ItemStack stack) {
        this.items.put(slot, stack);
    }

    public ItemStack getItem(int slot) {
        return this.items.getOrDefault(slot, ItemStack.EMPTY);
    }

    public void clearItem(int slot) {
        this.items.remove(slot);
    }


    private static ItemStack copiedWithModifiedDuelNbt(ItemStack stack, Duel duel, int intendedSlot) {
        ItemStack newStack = stack.copy();
        CustomData.update(DataComponents.CUSTOM_DATA, newStack, nbt -> {
            nbt.putIntArray(IS_OF_KIT_CUSTOM_DATA_TAG, UUIDUtil.uuidToIntArray(duel.getGameUuid()));
            nbt.putInt(KIT_SLOT_CUSTOM_DATA_TAG, intendedSlot);
        });
        return newStack;
    }


    private Map<Integer, ItemStack> getMappedItems() {
        return items;
    }

    public int getLives() {
        return lives;
    }

    public int getRespawnTicks() {
        return respawnTicks;
    }

    public boolean getUsesStacks() {
        return usesStacks;
    }

    public boolean isMutable() {
        return mutable;
    }

    public boolean getUsesAdventure() {
        return usesAdventureMode;
    }

    public int getSpreadDistance() {
        return spreadDistance;
    }

    public Map<String, MobEffectInstance> getStatusEffects() {
        return effects;
    }

    public HashMap<Identifier, KitAttributeModifier> getAttributes() {
        return attributes;
    }

    public Optional<UUID> getAuthorUuid() {
        return authorUuid;
    }

    public Optional<Component> getTitle() {
        return title;
    }


    public void applyKitEffectsToPlayer(ServerPlayer player) {
        for (MobEffectInstance effect : this.effects.values()) {
            player.addEffect(effect);
        }

        for (KitAttributeModifier attr : this.attributes.values()) {
            AttributeInstance inst = player.getAttribute(attr.attribute());
            if (inst != null) {
                inst.addOrReplacePermanentModifier(attr.modifier());
            }
        }
    }

    public void removeKitAttributes(ServerPlayer player) {
        for (KitAttributeModifier attr : this.attributes.values()) {
            AttributeInstance inst = player.getAttribute(attr.attribute());
            if (inst != null) {
                inst.removeModifier(attr.modifier().id());
            }
        }
    }

    public Kit copy() {
        Kit kit = new Kit();

        kit.items = new HashMap<>(this.items);
        kit.lives = this.lives;
        kit.respawnTicks = this.respawnTicks;
        kit.usesStacks = this.usesStacks;
        kit.mutable = this.mutable;
        kit.usesAdventureMode = this.usesAdventureMode;
        kit.spreadDistance = this.spreadDistance;
        kit.effects = new HashMap<>(this.effects);
        kit.authorUuid = this.authorUuid;
        kit.title = this.title;

        return kit;
    }

    public static boolean isSlotOkay(int slot) {
        return slot >= 0 && slot <= OFFHAND_SLOT;
    }

    private static ItemStack stack(Item item) {
        return new ItemStack(item);
    }
    private static ItemStack stack(Item item, int count) {
        return new ItemStack(item, count);
    }
    private static ItemStack stack(Item item, DataComponentPatch patch) {
        return new ItemStack(BuiltInRegistries.ITEM.wrapAsHolder(item), 1, patch);
    }
    private static ItemStack stack(Item item, int count, DataComponentPatch patch) {
        return new ItemStack(BuiltInRegistries.ITEM.wrapAsHolder(item), count, patch);
    }

    public static Kit defaultKit() {

        DataComponentPatch unbreakable = DataComponentPatch.builder()
                .set(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .build();

        return new Kit()
                .withLives(3)
                .withRespawnTicks(5 * 20)
                .withUsesStacks(true)
                .withAdventureMode(true)
                .withSpreadDistance(0)
                .withoutStatusEffects()
                .withoutAttributes()

                .withMutable(false)
                .withTitle(Component.translatableWithFallback("kit.tappaa.default", "Default"))
                .withNoAuthor()

                .withHelmet     (stack(Items.IRON_HELMET,       unbreakable))
                .withChestplate (stack(Items.IRON_CHESTPLATE,   unbreakable))
                .withLeggings   (stack(Items.IRON_LEGGINGS,     unbreakable))
                .withBoots      (stack(Items.IRON_BOOTS,        unbreakable))

                .withOffhand    (stack(Items.SHIELD,            unbreakable))

                .withHotbar     (stack(Items.DIAMOND_SWORD,     unbreakable), 0)
                .withHotbar     (stack(Items.DIAMOND_AXE,       unbreakable), 1)
                .withHotbar     (stack(Items.BOW,               unbreakable), 2)
                .withHotbar     (stack(Items.GOLDEN_APPLE,          3), 3)
                .withHotbar     (stack(Items.COOKED_BEEF,          64), 4)

                .withInventory  (stack(Items.ARROW, 64),             0);
    }

    public static Kit emptyKit() {
        return new Kit()
                .withLives(3)
                .withRespawnTicks(5 * 20)
                .withUsesStacks(true)
                .withAdventureMode(false)
                .withSpreadDistance(0)
                .withoutStatusEffects()
                .withoutAttributes()

                .withMutable(false)
                .withNoTitle()
                .withNoAuthor();
    }

    public static Kit defaultNoStackKit() {
        return new Kit()
                .withLives(3)
                .withRespawnTicks(5 * 20)
                .withUsesStacks(false)
                .withAdventureMode(false)
                .withSpreadDistance(0)
                .withoutStatusEffects()
                .withoutAttributes()

                .withMutable(false)
                .withTitle(Component.translatableWithFallback("kit.tappaa.default_own_items", "Default Own Items"))
                .withNoAuthor();
    }
}
