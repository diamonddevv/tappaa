package dev.diamond.tappaa.duel.notification;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public record PlayerEliminatedNotification(UUID player, int time) implements DuelNotification {

    public static final MapCodec<PlayerEliminatedNotification> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("player").forGetter(PlayerEliminatedNotification::player),
            Codec.INT.fieldOf("time").forGetter(PlayerEliminatedNotification::time)
    ).apply(instance, PlayerEliminatedNotification::new));

    @Override
    public MapCodec<? extends DuelNotification> codec() {
        return MAP_CODEC;
    }
}
