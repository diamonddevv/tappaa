package dev.diamond.tappaa.web;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

@ApiStatus.Experimental
public class WebServerManager {

    public static WebServerManager INSTANCE;
    public static final int PORT = 8080;

    private final int port;
    private final MinecraftServer server;
    private HttpServer web;

    protected WebServerManager(int port, MinecraftServer server) {
        this.port = port;

        this.server = server;
        this.web = null;
    }


    public static void onMcServerStarting(MinecraftServer server) {
        if (TappaaUtil.enableWebServer()) {
            INSTANCE = new WebServerManager(PORT, server);
            INSTANCE.open();
        }
    }

    public static void onMcServerStopping(MinecraftServer server) {
        if (WebServerManager.INSTANCE != null) {
            INSTANCE.close();
        }
    }


    public void open() {
        try {
            InetSocketAddress addr = new InetSocketAddress(port);
            this.web = HttpServer.create(addr, 0);

            this.web.createContext("/", new PageHandler("web"));
            this.web.createContext("/api", new TappaaApiHandler());


            this.web.setExecutor(null);

            Tappaa.LOGGER.info("started webserver on http://{}:{}", addr.getHostName(), addr.getPort());
            this.web.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        this.web.stop(0);
    }

    public static class PageHandler implements HttpHandler {

        private final String directory;

        public PageHandler(String directory) {
            this.directory = directory;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {


            String path = exchange.getRequestURI().getPath();

            if (path.equals("/")) path = "/index.html";
            if (path.contains("..")) {
                exchange.sendResponseHeaders(400, -1);
                return;
            }

            String mimeContentType = getContentTypeHeaderBullshit(path);
            byte[] resource;
            String resourcePath = "/" + this.directory + path;
            try (InputStream in = Tappaa.class.getResourceAsStream(resourcePath)) {
                if (in == null) {
                    throw new FileNotFoundException("resource was not found ('" + resourcePath + "'?)");
                }
                resource = in.readAllBytes();
            } catch (Exception e) {
                Tappaa.LOGGER.error("error in webserver", e);
                return;
            }


            exchange.sendResponseHeaders(200, resource.length);
            exchange.getResponseHeaders().add("Content-Type", mimeContentType);
            try (OutputStream stream = exchange.getResponseBody()) {
                stream.write(resource);
            }
        }

        public static String getContentTypeHeaderBullshit(String path) {
            if (path.endsWith(".html"))     return "text/html";
            if (path.endsWith(".css"))      return "text/css";
            if (path.endsWith(".txt"))      return "text/plain";
            if (path.endsWith(".js"))       return "application/javascript";
            if (path.endsWith(".png"))      return "image/png";

            return "application/octet-stream";
        }
    }

    public static class TappaaApiHandler implements HttpHandler {


        public TappaaApiHandler() {
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String apiPart = "/api/";

            byte[] r = null;
            if (path.startsWith(apiPart + "player-uuids")) r = getPlayerProp(p -> p.getUUID().toString().replace("-", ""));
            if (path.startsWith(apiPart + "player-names")) r = getPlayerProp(Player::getPlainTextName);

            if (r != null) {
                exchange.sendResponseHeaders(200, r.length);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                try (OutputStream stream = exchange.getResponseBody()) {
                    stream.write(r);
                }
            }
        }

        public byte[] getPlayerProp(Function<ServerPlayer, String> f) {
            JsonObject json = new JsonObject();
            JsonArray arr = new JsonArray();

            for (ServerPlayer player : WebServerManager.INSTANCE.server.getPlayerList().getPlayers()) {
                arr.add(f.apply(player));
            }

            json.add("data", arr);

            return json.toString().getBytes(StandardCharsets.UTF_8);
        }
    }
}
