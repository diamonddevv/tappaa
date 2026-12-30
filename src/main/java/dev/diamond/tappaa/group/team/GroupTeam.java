package dev.diamond.tappaa.group.team;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.diamond.tappaa.TappaaUtil;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class GroupTeam {

    // the id is just for back referencing i guess

    // todo: add individual glowing so players can see who is on their team.
    //       otherwise maybe i could send particles at a player to only some others, but that
    //       is likely similar if not more complex code for less effect.

    public static final Codec<GroupTeam> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ComponentSerialization.CODEC.fieldOf("title").forGetter(GroupTeam::getTitleComponent),
            TextColor.CODEC.fieldOf("text_color").forGetter(GroupTeam::getTextColor),
            ComponentSerialization.CODEC.fieldOf("icon").forGetter(GroupTeam::getIconComponentRaw),
            Codec.STRING.optionalFieldOf("web_icon").forGetter(GroupTeam::getWebIconIdString)
    ).apply(instance, GroupTeam::new));

    private @Nullable Identifier identifier;
    private final Component titleComponent;
    private final TextColor color;
    private final Component iconComponent;
    private final Optional<String> webIconId;

    public GroupTeam(Component titleComponent, TextColor color, Component iconComponent, Optional<String> webIconId) {
        this.identifier = null;

        this.titleComponent = titleComponent;
        this.color = color;
        this.iconComponent = iconComponent;
        this.webIconId = webIconId;
    }


    public MutableComponent getIconComponent() {
        return Component.empty().append(iconComponent);
    }

    public Component getComponent(TeamManager teamManager) {

        MutableComponent hoverText = Component.empty();
        boolean bl = false;
        for (ServerPlayer player : teamManager.playersInTeam(this)) {
            if (bl) {
                hoverText.append("\n");
            } else {
                bl = true;
            }
            hoverText.append(TappaaUtil.playerTextComponent(player, true));
        }


        HoverEvent.ShowText hover = new HoverEvent.ShowText(hoverText);

        return Component.empty()
                .append(iconComponent)
                .append(" ")
                .append(Component.empty().append(titleComponent).withColor(color).withStyle(Style.EMPTY.withHoverEvent(hover)));
    }

    public @Nullable Identifier getIdentifier() {
        return identifier;
    }

    public void setIdentifier(Identifier identifier) {
        this.identifier = identifier;
    }

    public Component getTitleComponent() {
        return titleComponent;
    }
    public TextColor getTextColor() {
        return color;
    }
    private Component getIconComponentRaw() {
        return iconComponent;
    }
    private Optional<String> getWebIconIdString() {
        return webIconId;
    }

    @Override
    public String toString() {
        return ("GroupTeam{id=%s}[" +
                "name=%s," +
                "text_color=%s," +
                "web_icon=%s" +
                "]").formatted(getIdentifier().toString(), getTitleComponent().toString(), getTextColor().formatValue(), getWebIconIdString().orElse("EMPTY"));
    }
}
