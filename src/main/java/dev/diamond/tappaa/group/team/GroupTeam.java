package dev.diamond.tappaa.group.team;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.group.Group;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public record GroupTeam(Component titleComponent, TextColor color, Component iconComponent) {

    // todo: add individual glowing so players can see who is on their team.
    //       otherwise maybe i could send particles at a player to only some others, but that
    //       is likely similar if not more complex code for less effect.

    public static final Codec<GroupTeam> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ComponentSerialization.CODEC.fieldOf("title").forGetter(GroupTeam::titleComponent),
            TextColor.CODEC.fieldOf("text_color").forGetter(GroupTeam::color),
            ComponentSerialization.CODEC.fieldOf("icon").forGetter(GroupTeam::iconComponent)
    ).apply(instance, GroupTeam::new));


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
}
