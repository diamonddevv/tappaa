package dev.diamond.tappaa.game.test;

import dev.diamond.tappaa.game.AbstractGame;
import dev.diamond.tappaa.game.GameType;
import dev.diamond.tappaa.group.Group;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class TestGameImpl extends AbstractGame<TestGamePlayerStateImpl> {

    public static final GameType<TestGameImpl> TEST = new GameType<>();

    public TestGameImpl(UUID uuid, Group group) {
        super(uuid, group);
    }

    @Override
    public TestGamePlayerStateImpl getNewStateForPlayer(ServerPlayer player) {
        return new TestGamePlayerStateImpl(player);
    }

    @Override
    public int getPregameLengthTicks() {
        return 0;
    }

    @Override
    public void onPregameStarts() {

    }

    @Override
    public void onPregameEnds() {

    }

    @Override
    public void onStart() {

    }

    @Override
    public void onEnd() {

    }

    @Override
    public void onPlayerDies(ServerPlayer player, @Nullable ServerPlayer killer) {

    }

    @Override
    public void onPlayerRespawns(ServerPlayer player) {

    }

    @Override
    public void tickPregame() {

    }

    @Override
    public void tickGame() {

    }
}
