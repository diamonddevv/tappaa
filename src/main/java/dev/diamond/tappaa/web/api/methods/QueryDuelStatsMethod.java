package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonObject;
import dev.diamond.tappaa.duel.DuelStats;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;

import java.util.Map;
import java.util.UUID;

public class QueryDuelStatsMethod implements ApiMethod {
    @Override
    public String getMethodPath() {
        return "game/duel/query_stats";
    }

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        params.put("player", ApiParamTypes.UUID);
    }

    @Override
    public JsonObject invoke(JsonObject root, Map<String, Object> params) throws TappaaApiException {

        DuelStats.PlayerDuelStats stats = DuelStats.getDuelStats(WebServerManager.INSTANCE.getServer())
                .getPlayerStatsOrCreate(getField(params, "player", UUID.class));


        root.addProperty("kills", stats.kills);
        root.addProperty("deaths", stats.deaths);
        root.addProperty("totem_pops", stats.totemPops);
        root.addProperty("wins", stats.wins);
        root.addProperty("games_played", stats.duelsPlayed);

        return root;
    }
}
