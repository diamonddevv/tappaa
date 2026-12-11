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


    }

    public UUID getGameUuid() {
        return this.uuid;
    }

    public MinecraftServer getServer() {
        return this.group.getServer();
    }

    public Collection<ServerPlayer> getPlayers() {
        return this.players;
    }

    public HashMap<UUID, S> getStateMap() {
        return this.stateMap;
    }

    public Group getGroup() {
        return group;
    }

    public TeamManager getTeamManager() {
        return this.teamManager;
    }

    public S getState(ServerPlayer player) {
        return this.stateMap.get(player.getUUID());
    }

    public boolean involvesPlayer(ServerPlayer player) {
        return this.stateMap.containsKey(player.getUUID());
    }

    public boolean isInPregame() {
        return this.pregameTicks > 0;
    }

    public void tick() {
        if (this.isInPregame()) {
            this.pregameTicks--;
            this.tickPregame();

            if (this.pregameTicks <= 0) {
                this.onPregameEnds();
            }
        } else {
            this.timerTicks++;
        }

        tickGame();
    }


    public int getTimerTicks() {
        return this.timerTicks;
    }

    public int getPregameTicks() {
        return this.pregameTicks;
    }


    public abstract S getNewStateForPlayer(ServerPlayer player);
    public abstract int getPregameLengthTicks();
    public abstract void onPregameStarts();
    public abstract void onPregameEnds();

    public abstract void onStart();
    public abstract void onEnd();

    public abstract void onPlayerDies(ServerPlayer player, @Nullable ServerPlayer killer);
    public abstract void onPlayerRespawns(ServerPlayer player);

    public abstract void tickPregame();
    public abstract void tickGame();


    public void assignPlayerStates() {
        for (ServerPlayer player : players) {
            S s = getNewStateForPlayer(player);
            this.stateMap.put(player.getUUID(), s);
        }
    }

}
