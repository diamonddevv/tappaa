package dev.diamond.tappaa.duel.notification;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record PlayerUsedTotemNotification(UUID player, int time) implements DuelNotification {

    public static final MapCodec<PlayerUsedTotemNotification> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("player").forGetter(PlayerUsedTotemNotification::player),
            Codec.INT.fieldOf("time").forGetter(PlayerUsedTotemNotification::time)
    ).apply(instance, PlayerUsedTotemNotification::new));

    @Override
    public MapCodec<? extends DuelNotification> codec() {
        return MAP_CODEC;
    }
}
