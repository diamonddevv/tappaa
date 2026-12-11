package dev.diamond.tappaa.game;

import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.team.TeamManager;
import dev.diamond.tappaa.player.AbstractPlayerState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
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
                this.onStart();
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


    /**
     * Creates a new Player State object for the specified player.
     *
     * @param player Player to create state for
     * @return New, populated state for the specified player.
     */
    public abstract S getNewStateForPlayer(ServerPlayer player);

    /**
     * @return The number of ticks that the pregame phase lasts.
     */
    public abstract int getPregameLengthTicks();

    /**
     * @return Whether players can use block entities while part of this game.
     */
    public abstract boolean canUseBlockEntities();

    /**
     * Runs when the pregame phases starts.
     */
    public abstract void onPregameStarts();

    /**
     * Runs when the pregame phase ends.
     */
    public abstract void onPregameEnds();

    /**
     * Runs when the pregame phase ends, after <code>onPregameEnds</code>.
     * @see onPregameEnds
     */
    public abstract void onStart();

    /**
     * Runs when the game ends, including when it ends early.
     */
    public abstract void onEnd();

    /**
     * Runs when a player that is part of the game dies.
     * @param player player that died
     * @param killer player that killed them. If not null, then the player is part of the same game.
     */
    public abstract void onPlayerDies(ServerPlayer player, @Nullable ServerPlayer killer);

    /**
     * Runs when a player kills another.
     * @param player player that did the killing.
     */
    public abstract void onKilledPlayer(ServerPlayer player);

    /**
     * Runs when a player is saved by a totem (or any item that saves from death)
     * @param player the player who was saved
     * @param attacker the player that killed them (or in other words, caused them to use their totem)
     */
    public abstract void onPlayerUsesTotem(ServerPlayer player, ServerPlayer attacker);

    /**
     * Runs every tick in the pregame phase.
     */
    public abstract void tickPregame();

    /**
     * Runs every tick in the non-pregame phase.
     */
    public abstract void tickGame();

    /**
     * Runs when a player leaves the server
     * @param player Player who left.
     */
    public abstract void onPlayerLeavesServer(ServerPlayer player);


    public void assignPlayerStates() {
        for (ServerPlayer player : players) {
            S s = getNewStateForPlayer(player);
            this.stateMap.put(player.getUUID(), s);
        }
    }

    public void start() {
        this.assignPlayerStates();
        this.onPregameStarts();
    }

}
