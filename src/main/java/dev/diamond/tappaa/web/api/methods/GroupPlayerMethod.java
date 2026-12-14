package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.web.api.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class GroupPlayerMethod implements PlayerPropertyMethod {
    @Override
    public String getMethodPath() {
        return "group/players";
    }

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        PlayerPropertyMethod.super.addFields(params);
        params.put("group", ApiParamType.UUID);
    }

    @Override
    public Collection<ServerPlayer> getPlayers(Map<String, Object> params) throws TappaaApiException {
        UUID groupUuid = this.getField(params, "group", UUID.class);
        Optional<Group> group = GroupManager.INSTANCE.findGroup(groupUuid);

        if (group.isEmpty()) throw new TappaaApiException("no group was found with specified uuid");

        return group.get().getMembers();
    }
}
