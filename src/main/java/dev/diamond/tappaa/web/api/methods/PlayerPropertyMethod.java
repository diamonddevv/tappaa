package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.api.ApiMethod;
import dev.diamond.tappaa.web.api.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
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

    ApiParamType<Property> PROPERTY_TYPE = new ApiParamType<Property>() {
        @Override
        public String encode(Property property) {
            return property.name();
        }

        @Override
        public Property decode(String s) {
            return Property.valueOf(s);
        }
    };

    @Override
    default void addFields(Map<String, ApiParamType<?>> params) {
        params.put("property", PROPERTY_TYPE);
    }

    @Override
    default JsonObject invoke(JsonObject root, Map<String, Object> params) throws TappaaApiException {

        JsonArray arr = new JsonArray();
        Property prop = getField(params, "property", Property.class);

        for (ServerPlayer player : getPlayers(params)) {
            arr.add(prop.get.apply(player));
        }

        root.add("players", arr);
        return root;
    }

    Collection<ServerPlayer> getPlayers(Map<String, Object> params) throws TappaaApiException;

}
