package dev.diamond.tappaa.web.api;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.web.api.methods.ApiMethod;
import dev.diamond.tappaa.web.api.methods.MethodRegistrar;
import dev.diamond.tappaa.web.api.param.ApiParamType;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class TappaaApiHandler implements HttpHandler {

    public static final String METHOD_DELIM = "&";
    public static final String PROP_DELIM = "=";

    private final HashMap<String, ApiMethod> methods;

    public TappaaApiHandler() {
        this.methods = new HashMap<>();

        for (ApiMethod method : MethodRegistrar.METHODS) this.addMethod(method);
    }

    private void addMethod(ApiMethod method) {
        this.methods.put(method.getMethodPath(), method);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String apiPart = "/api/";

        byte[] r = null;
        int rCode = 200;

        JsonObject root = new JsonObject();
        boolean success = true;
        ApiMethod method = this.methods.get(path.substring(apiPart.length()));

        if (method == null) {
            rCode = 404;
            root = putError(new TappaaApiException("method not found"));
        } else {

            try {

                String query = exchange.getRequestURI().getRawQuery();
                HashMap<String, Object> fields = new HashMap<>();

                if (query != null) {
                    String[] params = query.split(METHOD_DELIM);

                    Map<String, ApiParamType<?>> fieldTypes = new HashMap<>();
                    method.addFields(fieldTypes);

                    for (String param : params) {
                        int delimAt = param.indexOf(PROP_DELIM);
                        String fieldName = param.substring(0, delimAt);
                        String val = param.substring(delimAt + 1);

                        fieldName = URLDecoder.decode(fieldName, StandardCharsets.UTF_8);
                        val = URLDecoder.decode(val, StandardCharsets.UTF_8);

                        if (fieldTypes.containsKey(fieldName)) {
                            try {
                                fields.put(fieldName, fieldTypes.get(fieldName).decode(val));
                            } catch (Exception e) {
                                throw new TappaaApiException("failed to decode parameter '" + fieldName + "', got " + val);
                            }
                        }
                    }
                }

                root = method.invoke(root, fields);

            } catch (TappaaApiException apiException) {
                root = putError(apiException);
                success = false;
            } catch (Exception e) {
                // shits fucked
                Tappaa.LOGGER.error("api fuckup", e);

                success = false;
                rCode = 500;
                root = putError(new TappaaApiException("internal error"));
            }


        }

        root.addProperty("success", success);
        r = root.toString().getBytes(StandardCharsets.UTF_8);
        if (TappaaUtil.devEnvOrDevBuildJar()) {
            // this is a bad idea. which is why we only allow it on dev builds.
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        }
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(rCode, r.length);
        try (OutputStream stream = exchange.getResponseBody()) {
            stream.write(r);
        }
    }


    public static JsonObject putError(TappaaApiException ex) {
        JsonObject root = new JsonObject();
        root.addProperty("err", ex.getMessage());
        return root;
    }

}
