package dev.diamond.tappaa.game.test;

import dev.diamond.tappaa.player.AbstractPlayerState;
import net.minecraft.server.level.ServerPlayer;

public class TestGamePlayerStateImpl extends AbstractPlayerState {
    public TestGamePlayerStateImpl(ServerPlayer player) {
        super(player);
    }
}
