package dev.diamond.tappaa.duel.notification;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

public record TeamEliminatedNotification(Identifier group, int time) implements DuelNotification {

    public static final MapCodec<TeamEliminatedNotification> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("group").forGetter(TeamEliminatedNotification::group),
            Codec.INT.fieldOf("time").forGetter(TeamEliminatedNotification::time)
    ).apply(instance, TeamEliminatedNotification::new));

    @Override
    public MapCodec<? extends DuelNotification> codec() {
        return MAP_CODEC;
    }
}
