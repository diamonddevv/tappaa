package dev.diamond.tappaa.web.sse;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dev.diamond.tappaa.TappaaUtil;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

// not the scottish energy company.
public class SSEHandler implements HttpHandler {

    private final Gson gson;
    private final ConcurrentHashMap.KeySetView<OutputStream, Boolean> clients;

    public SSEHandler() {
        this.gson = new Gson(); // encode events in json, this is nice for javascript to decode :)
        this.clients = ConcurrentHashMap.newKeySet();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (TappaaUtil.devEnvOrDevBuildJar()) {
            // this is a bad idea. which is why we only allow it on dev builds.
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        }
        exchange.getResponseHeaders().set("Content-Type", "text/event-stream");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, 0);

        this.clients.add(exchange.getResponseBody());
    }

    public void close() {
        for (OutputStream client : clients) {
            try {
                client.close();
                this.clients.remove(client);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public <T> void writeEvent(SSEvent<T> event, T ctx) {

        JsonObject obj = new JsonObject();
        JsonElement data = event.getCodec().encodeStart(JsonOps.INSTANCE, ctx).getOrThrow();

        String type = event.getId().toString();
        String s = gson.toJson(data);
        for (OutputStream stream : this.clients) {
            writeTo(stream, type, s);
        }
    }

    private void writeTo(OutputStream stream, String type, String s) {
        try {
            stream.write(("event: " + type + "\ndata: " + s + "\n\n").getBytes(StandardCharsets.UTF_8));
            stream.flush();
        } catch (IOException ioex) {
            // the client disconnected, so just remove it
            this.clients.remove(stream);
        }
    }
}
