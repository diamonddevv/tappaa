package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

public interface PlayerPropertyMethod extends ApiMethod {

    enum Property {
        NAME(p -> new JsonPrimitive(p.getPlainTextName())),
        UUID(p -> new JsonPrimitive(p.getUUID().toString()));

        private final Function<ServerPlayer, JsonElement> get;
        Property(Function<ServerPlayer, JsonElement> get) {
            this.get = get;
        }
    }

    ApiParamType<Property> PROPERTY_TYPE = Property::valueOf;

    @Override
    default void addFields(Map<String, ApiParamType<?>> params) {
        params.put("property", PROPERTY_TYPE);
    }

    @Override
    default JsonObject invoke(MinecraftServer server, JsonObject root, Map<String, Object> params) throws TappaaApiException {

        JsonArray arr = new JsonArray();
        Property prop = getFieldOptional(params, "property", Property.class).orElse(Property.UUID);

        for (ServerPlayer player : getPlayers(server, params)) {
            arr.add(prop.get.apply(player));
        }

        root.add("players", arr);
        return root;
    }

    Collection<ServerPlayer> getPlayers(MinecraftServer server, Map<String, Object> params) throws TappaaApiException;

}
