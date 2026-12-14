package dev.diamond.tappaa.web.api;

import com.google.gson.JsonObject;

import java.util.Map;

public interface ApiMethod {
    String getMethodPath();
    void addFields(Map<String, ApiParamType<?>> params);
    JsonObject invoke(JsonObject root, Map<String, Object> params) throws TappaaApiException;

    default <T> T getField(Map<String, Object> params, String param, Class<T> clazz) throws TappaaApiException {
        if (!params.containsKey(param)) throw new TappaaApiException("required field '" + param + "' was not found");
        return clazz.cast(params.get(param));
    }
}
