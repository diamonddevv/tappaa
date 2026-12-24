package dev.diamond.tappaa;

import dev.diamond.tappaa.command.TappaaCommands;
import dev.diamond.tappaa.config.ConfigManager;
import dev.diamond.tappaa.config.TappaaDevConfig;
import dev.diamond.tappaa.config.TappaaServerConfig;
import dev.diamond.tappaa.config.TappaaWebConfig;
import dev.diamond.tappaa.game.GameManager;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.team.GroupTeamResourceReloadListener;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.sse.ChatSseEvent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Tappaa implements ModInitializer {
	public static final String MOD_ID = "tappaa";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// todo: support placeholder api

	public static TappaaServerConfig SERVER_CONFIG;
	public static TappaaDevConfig DEV_CONFIG;
	public static TappaaWebConfig WEB_CONFIG;

	@Override
	public void onInitialize() {

		// load the config
		SERVER_CONFIG = ConfigManager.loadConfig("tappaa/server.conf", TappaaServerConfig.class);

		if (TappaaUtil.devEnvOrDevBuildJar()) {
			DEV_CONFIG = ConfigManager.loadConfig("tappaa/dev.conf", TappaaDevConfig.class);
			WEB_CONFIG = ConfigManager.loadConfig("tappaa/web_server.conf", TappaaWebConfig.class);
		}

		TappaaCommands.registerAll();

		GroupManager.registerGroupEvents();
		GroupTeamResourceReloadListener.register();

		GameManager.registerGameEvents();

		WebServerManager.registerApiMethods();
		ServerLifecycleEvents.SERVER_STARTING.register(WebServerManager::onMcServerStarting);
		ServerLifecycleEvents.SERVER_STOPPING.register(WebServerManager::onMcServerStopping);

		ServerMessageEvents.CHAT_MESSAGE.register(ChatSseEvent::onChat);

		ServerLifecycleEvents.SERVER_STARTING.register(TappaaDevConfig::onMcServerStarting);

        LOGGER.info("{} (done loading tappaa)", pickThingToSayOnLoad(System.currentTimeMillis()));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}


	private static String pickThingToSayOnLoad(long l) {
		String[] lines = {
				"its finnish",
				"what",
				"bing bong",
				"yes",
				"no",
				"ask again later",
				"are you proud of me",
				"anteeksi missä kirjasto on",
				"this is an entirely serious mod",
				"from the mind that brought you similarly mediocre mods",
				"im not even a compsci student",
				"java",
				"theres gotta be at least one useful comment in here",
				"<3",
				"hi if you're reading this",
				"im not liable",
				"this is not legal advice",
				"do your homework",
				"stop downloading simple trims its not even good",
				"fynn",
				"silly",
				"goofy",
				"i split the commands",
				"thanks to the people who helped test!",
				"check the wiki",
				"i am once again breaking the kit format",
				"ILikeMossItsANiceBlock.java",
				"we got a number one victory royale, yeah tappaa we boutta get down",
				"scotland forever",
				"alba gu bràth",
				"web server",
				"https://diamonddevv.github.io/tappaa/",
		};

		return lines[Math.toIntExact(l % lines.length)];
	}
}
