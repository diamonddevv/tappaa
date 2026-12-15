package dev.diamond.tappaa.web.api.methods;

import dev.diamond.tappaa.web.WebServerManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Map;

public class ServerPlayerMethod implements PlayerPropertyMethod {

    @Override
    public Collection<ServerPlayer> getPlayers(Map<String, Object> params) {
        return WebServerManager.INSTANCE.getServer().getPlayerList().getPlayers();
    }

    @Override
    public String getMethodPath() {
        return "server/players";
    }
}
