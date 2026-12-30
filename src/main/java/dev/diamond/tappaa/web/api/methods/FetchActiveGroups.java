package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import net.minecraft.server.MinecraftServer;

import java.util.Map;
import java.util.UUID;

public class FetchActiveGroups implements ApiMethod {

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
    }

    @Override
    public JsonObject invoke(MinecraftServer server, JsonObject root, Map<String, Object> params) throws TappaaApiException {

        JsonArray arr = new JsonArray();

        for (UUID uuid : GroupManager.INSTANCE.getGroupUuids()) {
            arr.add(uuid.toString());
        }

        root.add("uuids", arr);

        return root;
    }
}
