package dev.diamond.tappaa.duel.notification;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record PlayerDiedNotification(UUID playerThatDied, int time, Optional<UUID> killerPlayer) implements DuelNotification {

    public static final MapCodec<PlayerDiedNotification> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("player").forGetter(PlayerDiedNotification::playerThatDied),
            Codec.INT.fieldOf("time").forGetter(PlayerDiedNotification::time),
            UUIDUtil.STRING_CODEC.optionalFieldOf("killer").forGetter(PlayerDiedNotification::killerPlayer)
    ).apply(instance, PlayerDiedNotification::new));

    @Override
    public MapCodec<? extends DuelNotification> codec() {
        return MAP_CODEC;
    }
}
