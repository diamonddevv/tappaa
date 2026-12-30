package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.group.team.GroupTeamResourceReloadListener;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

public class FetchTeamInfo implements ApiMethod {
    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        params.put("id", ApiParamTypes.IDENTIFIER);
    }

    @Override
    public JsonObject invoke(MinecraftServer server, JsonObject root, Map<String, Object> params) throws TappaaApiException {
        Identifier id = getField(params, "id", Identifier.class);

        try {
            GroupTeam team = GroupTeamResourceReloadListener.TEAMS.get(id);

            JsonElement data = GroupTeam.CODEC.encodeStart(JsonOps.INSTANCE, team).getOrThrow();
            root.add("team", data);
        } catch (NullPointerException ex) {
            throw new TappaaApiException("team '%s' does not exist".formatted(id.toString()));
        }

        return root;
    }
}
