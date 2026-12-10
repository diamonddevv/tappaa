package dev.diamond.tappaa.group.team;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;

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

    public Component getComponent() {
        return Component.empty()
                .append(iconComponent)
                .append(" ")
                .append(Component.empty().append(titleComponent).withColor(color));
    }
}
