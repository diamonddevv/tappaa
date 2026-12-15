package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;

import java.util.Map;
import java.util.UUID;

public class GroupsMethod implements ApiMethod {
    @Override
    public String getMethodPath() {
        return "groups";
    }

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
    }

    @Override
    public JsonObject invoke(JsonObject root, Map<String, Object> params) throws TappaaApiException {

        JsonArray arr = new JsonArray();

        for (UUID uuid : GroupManager.INSTANCE.getGroupUuids()) {
            arr.add(uuid.toString());
        }

        root.add("uuids", arr);

        return root;
    }
}
