package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.diamond.tappaa.duel.DuelStats;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;

import java.util.Map;
import java.util.UUID;

public class DuelStatsMethod implements ApiMethod {
    @Override
    public String getMethodPath() {
        return "game/duel/stats";
    }

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
    }

    @Override
    public JsonObject invoke(JsonObject root, Map<String, Object> params) throws TappaaApiException {

        DuelStats stats = DuelStats.getDuelStats(WebServerManager.INSTANCE.getServer());

        JsonArray arr = new JsonArray();
        for (Map.Entry<UUID, DuelStats.PlayerDuelStats> entry : stats.getMap().entrySet()) {
            JsonObject obj = new JsonObject();

            obj.addProperty("uuid", entry.getKey().toString());
            obj.addProperty("kills", entry.getValue().kills);
            obj.addProperty("deaths", entry.getValue().deaths);
            obj.addProperty("totem_pops", entry.getValue().totemPops);
            obj.addProperty("wins", entry.getValue().wins);
            obj.addProperty("games_played", entry.getValue().duelsPlayed);

            arr.add(obj);
        }

        root.add("stats", arr);

        return root;
    }
}
