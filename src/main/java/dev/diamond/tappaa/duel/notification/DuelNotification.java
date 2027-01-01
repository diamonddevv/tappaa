package dev.diamond.tappaa.duel.notification;

import com.mojang.serialization.MapCodec;

public interface DuelNotification {
    MapCodec<? extends DuelNotification> codec();
}
