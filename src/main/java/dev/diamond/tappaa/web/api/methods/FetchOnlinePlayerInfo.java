package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.game.AbstractGame;
import dev.diamond.tappaa.game.GameManager;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.web.api.TappaaApiException;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.param.ApiParamTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public class FetchOnlinePlayerInfo implements ApiMethod {

    public enum FetchablePlayerProperty {
        UUID_THE_GROUND_IS_MADE_OF_GROUND("uuid", player -> new JsonPrimitive(player.getUUID().toString())), // not sure why you'd use this specifically, because uuids are they key for the fetch, but here it is anyway
        NAME("name", player -> new JsonPrimitive(player.getPlainTextName())),
        GROUP("group", player -> GroupManager.INSTANCE.getGroup(player)
                .map(Group::getGroupUuid)
                .map(UUID::toString)
                .map(JsonPrimitive::new)
                .map(e -> (JsonElement) e) // literally just ragebaiting the typechecker idk why optionals are like this
                .orElse(JsonNull.INSTANCE)
        ),
        GAME("game", player -> GameManager.INSTANCE.getGame(player)
                .map(AbstractGame::getGameUuid)
                .map(UUID::toString)
                .map(JsonPrimitive::new)
                .map(e -> (JsonElement) e)
                .orElse(JsonNull.INSTANCE)
        ),
        TEAM("team", player -> GroupManager.INSTANCE.getGroup(player)
                .map(Group::getTeamManager)
                .map(teamManager ->  teamManager.getTeam(player))
                .map(GroupTeam::getIdentifier)
                .map(Identifier::toString)
                .map(JsonPrimitive::new)
                .map(e -> (JsonElement) e)
                .orElse(JsonNull.INSTANCE)
        )
        ;

        public static final ApiParamType<FetchablePlayerProperty> PARAM_TYPE = FetchablePlayerProperty::valueOf;

        private final String key;
        private final Function<ServerPlayer, JsonElement> toJson;

        FetchablePlayerProperty(String key, Function<ServerPlayer, JsonElement> toJson) {
            this.key = key;
            this.toJson = toJson;
        }

        }

    @Override
    public void addFields(Map<String, ApiParamType<?>> params) {
        params.put("uuid", ApiParamTypes.UUID);
        params.put("prop", FetchablePlayerProperty.PARAM_TYPE);
    }

    @Override
    public JsonObject invoke(MinecraftServer server, JsonObject root, Map<String, Object> params) throws TappaaApiException {
        UUID uuid = getField(params, "uuid", UUID.class);
        Optional<FetchablePlayerProperty> property = getFieldOptional(params, "prop", FetchablePlayerProperty.class);

        try {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (property.isPresent()) {
                root.add(property.get().key, property.get().toJson.apply(player));
            } else {
                for (FetchablePlayerProperty prop : FetchablePlayerProperty.values()) {
                    root.add(prop.key, prop.toJson.apply(player));
                }
            }

        } catch (NullPointerException npe) {
            throw new TappaaApiException("the player could not be found (they are probably not online");
        }

        return root;
    }
}
