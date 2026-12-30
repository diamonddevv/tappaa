package dev.diamond.tappaa.web.api.methods;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Map;

public class FetchOnlinePlayers implements PlayerPropertyMethod {

    @Override
    public Collection<ServerPlayer> getPlayers(MinecraftServer server, Map<String, Object> params) {
        return server.getPlayerList().getPlayers();
    }

}
