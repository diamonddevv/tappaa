package dev.diamond.tappaa.group;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

import java.util.HashMap;

public enum GroupTeam {

    RED("red", "Red Team", ChatFormatting.RED, Identifier.withDefaultNamespace("item/red_dye")),
    ORANGE("orange", "Orange Team", ChatFormatting.GOLD, Identifier.withDefaultNamespace("item/orange_dye")),
    YELLOW("yellow", "Yellow Team", ChatFormatting.YELLOW, Identifier.withDefaultNamespace("item/yellow_dye")),
    GREEN("green", "Green Team", ChatFormatting.GREEN, Identifier.withDefaultNamespace("item/lime_dye")),
    BLUE("blue", "Blue Team", ChatFormatting.BLUE, Identifier.withDefaultNamespace("item/blue_dye")),
    PURPLE("purple", "Purple Team", ChatFormatting.DARK_PURPLE, Identifier.withDefaultNamespace("item/purple_dye")),
    WHITE("white", "White Team", ChatFormatting.WHITE, Identifier.withDefaultNamespace("item/white_dye")),
    GRAY("gray", "Gray Team", ChatFormatting.GRAY, Identifier.withDefaultNamespace("item/gray_dye"));

    public static final HashMap<String, GroupTeam> MAP = new HashMap<>();

    private final String id;
    private final String title;
    private final ChatFormatting formatting;
    private final MutableComponent prefixComponent;

    GroupTeam(String id, String title, ChatFormatting formatting, Identifier atlasTextureId) {
        this.id = id;
        this.title = title;
        this.formatting = formatting;
        this.prefixComponent = Component.object(new AtlasSprite(
                Identifier.withDefaultNamespace("items"),
                atlasTextureId
        ));
    }

    public String getId() {
        return id;
    }

    public ChatFormatting getFormatting() {
        return formatting;
    }

    public MutableComponent getIconComponent() {
        return prefixComponent;
    }

    public Component getComponent() {
        return Component.empty()
                .append(prefixComponent)
                .append(" ")
                .append(Component.translatableWithFallback("team.tappaa." + id, title, prefixComponent).withStyle(getFormatting()));
    }

    static {
        MAP.put(GroupTeam.RED.getId(), GroupTeam.RED);
        MAP.put(GroupTeam.ORANGE.getId(), GroupTeam.ORANGE);
        MAP.put(GroupTeam.YELLOW.getId(), GroupTeam.YELLOW);
        MAP.put(GroupTeam.GREEN.getId(), GroupTeam.GREEN);
        MAP.put(GroupTeam.BLUE.getId(), GroupTeam.BLUE);
        MAP.put(GroupTeam.PURPLE.getId(), GroupTeam.PURPLE);
        MAP.put(GroupTeam.WHITE.getId(), GroupTeam.WHITE);
        MAP.put(GroupTeam.GRAY.getId(), GroupTeam.GRAY);
    }
}
