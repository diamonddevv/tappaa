package dev.diamond.tappaa.web.api.methods;

import com.google.gson.JsonObject;
import dev.diamond.tappaa.web.api.param.ApiParamType;
import dev.diamond.tappaa.web.api.TappaaApiException;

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
