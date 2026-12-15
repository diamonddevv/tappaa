package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonObject;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;

public class FindPlayerNameMethod implements ApiMethod {
    @Override
    public String getMethodPath() {
        return "server/players/name_from_uuid";
    }

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        params.put("uuid", ApiParamTypes.UUID);
    }

    @Override
    public JsonObject invoke(JsonObject root, Map<String, Object> params) throws TappaaApiException {

        UUID uuid = this.getField(params, "uuid", UUID.class);
        ServerPlayer player = WebServerManager.INSTANCE.getServer().getPlayerList().getPlayer(uuid);

        if (player == null) throw new TappaaApiException("no player with uuid " + uuid + " exists on the server");

        root.addProperty("name", player.getPlainTextName());

        return root;
    }
}
