package dev.diamond.tappaa.game;

import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.team.TeamManager;
import dev.diamond.tappaa.player.AbstractPlayerState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public abstract class AbstractGame<S extends AbstractPlayerState> {


    private final UUID uuid;
    private final Group group;
    private final Collection<ServerPlayer> players;
    private final TeamManager teamManager;

    private int pregameTicks;
    private int timerTicks;

    private final HashMap<UUID, S> stateMap;

    public AbstractGame(UUID uuid, Group group) {
        this.uuid = uuid;
        this.group = group;
        this.players = group.getMembers();
        this.teamManager = group.getTeamManager();

        this.pregameTicks = getPregameLengthTicks();
        this.timerTicks = 0;

        this.stateMap = new HashMap<>();

        for (ServerPlayer player : players) {
            S s = getNewStateForPlayer(player);
            this.stateMap.put(player.getUUID(), s);
        }
    }

    public UUID getGameUuid() {
        return this.uuid;
    }

    public MinecraftServer getServer() {
        return this.group.getServer();
    }

    public S getState(ServerPlayer player) {
        return this.stateMap.get(player.getUUID());
    }

    public void tick() {
        if (this.pregameTicks > 0) {
            this.pregameTicks--;
        } else {
            this.timerTicks++;
        }

        tickGame();
    }

    public abstract S getNewStateForPlayer(ServerPlayer player);

    public abstract int getPregameLengthTicks();
    public abstract void onPregameStarts();
    public abstract void onPregameEnds();

    public abstract void onStart();
    public abstract void onEnd();

    public abstract void onPlayerDies(ServerPlayer player, @Nullable ServerPlayer killer);
    public abstract void onPlayerRespawns(ServerPlayer player);

    public abstract void tickGame();

}
