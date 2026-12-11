package dev.diamond.tappaa.group.team;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public interface TeamManager {
    void addToTeam(ServerPlayer player, GroupTeam team);
    void removeFromTeam(ServerPlayer player);

    GroupTeam getTeam(ServerPlayer player);

    boolean isInAnyTeam(ServerPlayer player);
    boolean isInTeam(ServerPlayer player, GroupTeam team);

    List<ServerPlayer> playersInTeam(GroupTeam team);

}
