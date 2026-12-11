package dev.diamond.tappaa.group.team;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class TeamManagerImpl implements TeamManager {

    private final MinecraftServer server;
    private final HashMap<UUID, GroupTeam> map;

    public TeamManagerImpl(MinecraftServer server) {
        this.server = server;
        this.map = new HashMap<>();
    }

    @Override
    public void addToTeam(ServerPlayer player, GroupTeam team) {
        this.map.put(player.getUUID(), team);
    }

    @Override
    public void removeFromTeam(ServerPlayer player) {
        this.map.remove(player.getUUID());
    }

    @Override
    public GroupTeam getTeam(ServerPlayer player) {
        return this.map.getOrDefault(player.getUUID(), null);
    }

    @Override
    public boolean isInAnyTeam(ServerPlayer player) {
        return getTeam(player) != null;
    }

    @Override
    public boolean isInTeam(ServerPlayer player, GroupTeam team) {
        return getTeam(player) == team;
    }

    @Override
    public List<ServerPlayer> playersInTeam(GroupTeam team) {
        return this.map.keySet().stream().map(this.server.getPlayerList()::getPlayer).filter(
                player -> {
                    if (player == null) return false;
                    return getTeam(player) == team;
                }
        ).toList();
    }

}
