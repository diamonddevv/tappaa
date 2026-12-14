package dev.diamond.tappaa.web.api.methods;

import dev.diamond.tappaa.game.AbstractGame;
import dev.diamond.tappaa.game.GameManager;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.web.api.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class GamePlayerMethod implements PlayerPropertyMethod {

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        PlayerPropertyMethod.super.addFields(params);
        params.put("game", ApiParamType.UUID);
    }

    @Override
    public Collection<ServerPlayer> getPlayers(Map<String, Object> params) throws TappaaApiException {
        UUID gameUuid = this.getField(params, "game", UUID.class);
        Optional<AbstractGame<?>> game = GameManager.INSTANCE.findGame(gameUuid);

        if (game.isEmpty()) throw new TappaaApiException("no game was found with specified uuid");

        return game.get().getPlayers();
    }

    @Override
    public String getMethodPath() {
        return "game/players";
    }
}
