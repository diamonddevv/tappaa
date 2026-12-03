package dev.diamond.tappaa.player;

import net.minecraft.server.level.ServerPlayer;

public interface PlayerProperty<T> {
    T get(ServerPlayer player);
    void apply(ServerPlayer player, T property);
    default void applyReversion(ServerPlayer player, T property) {
        apply(player, property);
    }
}
