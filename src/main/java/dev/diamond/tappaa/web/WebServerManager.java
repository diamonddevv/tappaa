package dev.diamond.tappaa.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.duel.notification.*;
import dev.diamond.tappaa.web.api.TappaaApiHandler;
import dev.diamond.tappaa.web.api.methods.*;
import dev.diamond.tappaa.web.sse.ChatSseEvent;
import dev.diamond.tappaa.web.sse.SSEHandler;
import dev.diamond.tappaa.web.sse.SSEvent;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.ApiStatus;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Handle running a webserver that serves data to do with the server and duels.
 * This is marked as experimental for the time being and will probably remain so for a while.
 * It is not enabled within normal builds of the mod, and can't be turned on (yet). It's only available
 * in development environments.
 * <br>
 * The main purpose is to host a leaderboard on a webpage. For fun :)
 * It also serves a rudimentary API for the mod, but the mod doesnt give a fuck about who or what is accessing that or when.
 * <br>
 * Dear kind contributors: if you know what you are doing better here, this is a big part of the code that can be
 * improved. I really like this idea, but im not a web developer, and i dont know really what im doing. I'm really
 * grasping at my fucking computer science qualification from school.
 * <br>
 * <br>
 * The webpage sources are located in <code>resources/web</code>. Honestly, it sucks.
 * I want to learn a proper web framework. This is my excuse. I'll redo it in, like, vue, or something.
 *
 * @see TappaaUtil#enableWebServer()
 */
@ApiStatus.Experimental
public class WebServerManager {

    public static WebServerManager INSTANCE;

    private final int port;
    private final MinecraftServer server;
    private HttpServer web;
    private SSEHandler sseHandler;

    protected WebServerManager(int port, MinecraftServer server) {
        this.port = port;

        this.server = server;
        this.web = null;
        this.sseHandler = null;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public static void onMcServerStarting(MinecraftServer server) {
        if (TappaaUtil.enableWebServer()) {
            INSTANCE = new WebServerManager(Tappaa.WEB_CONFIG.port, server);
            INSTANCE.open();
        }
    }

    public static void onMcServerStopping(MinecraftServer server) {
        if (WebServerManager.INSTANCE != null) {
            INSTANCE.close();
        }
    }

    public static void registerApiMethods() {
        MethodRegistry.registerMethod(Tappaa.MOD_ID, "players/online", new FetchOnlinePlayers());
        MethodRegistry.registerMethod(Tappaa.MOD_ID, "players/group", new FetchGroupPlayers());
        MethodRegistry.registerMethod(Tappaa.MOD_ID, "players/game", new FetchGamePlayers());

        MethodRegistry.registerMethod(Tappaa.MOD_ID, "server/groups", new FetchActiveGroups());
        MethodRegistry.registerMethod(Tappaa.MOD_ID, "server/games", new FetchActiveGroups());

        MethodRegistry.registerMethod(Tappaa.MOD_ID, "info/player", new FetchOnlinePlayerInfo());
        MethodRegistry.registerMethod(Tappaa.MOD_ID, "info/team", new FetchTeamInfo());

        MethodRegistry.registerMethod(Tappaa.MOD_ID, "stats/game", new FetchDuelStats());

        // duel notification SSE
        DuelNotificationUtil.register(Tappaa.id("player_died"), PlayerDiedNotification.MAP_CODEC);
        DuelNotificationUtil.register(Tappaa.id("player_used_totem"), PlayerUsedTotemNotification.MAP_CODEC);
        DuelNotificationUtil.register(Tappaa.id("player_eliminated"), PlayerEliminatedNotification.MAP_CODEC);
        DuelNotificationUtil.register(Tappaa.id("team_eliminated"), TeamEliminatedNotification.MAP_CODEC);

        // chat sse test
        //ServerMessageEvents.CHAT_MESSAGE.register(ChatSseEvent::onChat);
    }


    public void open() {
        try {
            InetSocketAddress addr = new InetSocketAddress(port);
            this.web = HttpServer.create(addr, 0);
            this.sseHandler = new SSEHandler();

            this.web.createContext("/", new PageHandler("web"));
            this.web.createContext("/api", new TappaaApiHandler());
            this.web.createContext("/sse", this.sseHandler);

            this.web.setExecutor(Executors.newCachedThreadPool()); // multithreading baby

            Tappaa.LOGGER.info("started webserver on http://{}:{}", addr.getHostName(), addr.getPort());
            this.web.start();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        this.web.stop(0);
        this.sseHandler.close();
    }

    public <T> void sendEvent(SSEvent<T> event, T ctx) {
        this.sseHandler.writeEvent(event, ctx);
    }


    public static String getPublicIpOfServer() {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create("https://api.ipify.org/").toURL().openConnection();
            conn.setRequestMethod("GET");

            byte[] bytes;
            try (InputStream stream = conn.getInputStream()) {
                bytes = stream.readAllBytes();
            }

            conn.disconnect();

            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Tappaa.LOGGER.error("failed to find public ip address of server", e);
        }
        return null;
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
                    return;
                }
                resource = in.readAllBytes();
            } catch (Exception e) {
                Tappaa.LOGGER.error("error in webserver", e);
                return;
            }

            exchange.getResponseHeaders().add("Content-Type", mimeContentType);
            exchange.sendResponseHeaders(200, resource.length);
            try (OutputStream stream = exchange.getResponseBody()) {
                stream.write(resource);
            }
        }

        public static String getContentTypeHeaderBullshit(String path) {
            if (path.endsWith(".html"))     return "text/html";
            if (path.endsWith(".css"))      return "text/css";
            if (path.endsWith(".txt"))      return "text/plain";
            if (path.endsWith(".js"))       return "application/javascript";
            if (path.endsWith(".json"))     return "application/json";
            if (path.endsWith(".png"))      return "image/png";
            if (path.endsWith(".jpg"))      return "image/jpeg";
            if (path.endsWith(".jpeg"))     return "image/jpeg";
            if (path.endsWith(".svg"))      return "image/svg+xml";
            if (path.endsWith(".ico"))      return "image/x-icon";

            return "application/octet-stream";
        }
    }

}
