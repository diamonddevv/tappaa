package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonObject;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;
import net.minecraft.server.MinecraftServer;

import java.util.Map;
import java.util.Optional;

public interface ApiMethod {
    void addFields(Map<String, ApiParamType<?>> params);
    JsonObject invoke(MinecraftServer server, JsonObject root, Map<String, Object> params) throws TappaaApiException;

    default <T> Optional<T> getFieldOptional(Map<String, Object> params, String param, Class<T> clazz) throws TappaaApiException {
        if (!params.containsKey(param)) {
            return Optional.empty();
        }
        return Optional.ofNullable(clazz.cast(params.get(param)));
    }

    default <T> T getField(Map<String, Object> params, String param, Class<T> clazz) throws TappaaApiException {
        return getFieldOptional(params, param, clazz).orElseThrow(() -> new TappaaApiException("required field '" + param + "' was not found"));
    }
}
