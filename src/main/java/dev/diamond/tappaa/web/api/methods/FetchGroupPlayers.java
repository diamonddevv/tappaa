package dev.diamond.tappaa.web.api.methods;

import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class FetchGroupPlayers implements PlayerPropertyMethod {

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        PlayerPropertyMethod.super.addFields(params);
        params.put("group", ApiParamTypes.UUID);
    }

    @Override
    public Collection<ServerPlayer> getPlayers(MinecraftServer server, Map<String, Object> params) throws TappaaApiException {
        UUID groupUuid = this.getField(params, "group", UUID.class);
        Optional<Group> group = GroupManager.INSTANCE.findGroup(groupUuid);

        if (group.isEmpty()) throw new TappaaApiException("no group was found with specified uuid");

        return group.get().getMembers();
    }
}
