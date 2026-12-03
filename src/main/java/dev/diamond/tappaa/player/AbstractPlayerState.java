package dev.diamond.tappaa.player;

import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractPlayerState {

    public final ServerPlayer player;

    public AbstractPlayerState(ServerPlayer player) {
        this.player = player;
    }

    public abstract void revertPropertiesToOriginalState();
}
