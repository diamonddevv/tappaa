package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.diamond.tappaa.duel.DuelStats;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;
import net.minecraft.server.MinecraftServer;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class FetchDuelStats implements ApiMethod {

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        params.put("player", ApiParamTypes.UUID); // optional
    }

    @Override
    public JsonObject invoke(MinecraftServer server, JsonObject root, Map<String, Object> params) throws TappaaApiException {

        Optional<UUID> uuid = getFieldOptional(params, "player", UUID.class);

        DuelStats stats = DuelStats.getDuelStats(WebServerManager.INSTANCE.getServer());

        JsonArray arr = new JsonArray();
        for (Map.Entry<UUID, DuelStats.PlayerDuelStats> entry : stats.getMap().entrySet()) {
            if (uuid.isPresent()) {
                if (uuid.get() != entry.getKey()) {
                    continue;
                }
            }

            JsonObject obj = new JsonObject();

            obj.addProperty("uuid", entry.getKey().toString());
            obj.addProperty("kills", entry.getValue().kills);
            obj.addProperty("deaths", entry.getValue().deaths);
            obj.addProperty("totem_pops", entry.getValue().totemPops);
            obj.addProperty("wins", entry.getValue().wins);
            obj.addProperty("games_played", entry.getValue().duelsPlayed);

            arr.add(obj);

            if (uuid.isPresent()) {
                // at this point, we can guarantee the uuid is the same what we're looking for
                assert uuid.get() == entry.getKey();
                break;
            }
        }

        root.add("stats", arr);

        return root;
    }
}
