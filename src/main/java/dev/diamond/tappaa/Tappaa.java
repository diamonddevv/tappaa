package dev.diamond.tappaa;

import dev.diamond.tappaa.command.TappaaCommands;
import dev.diamond.tappaa.duel.DuelManager;
import dev.diamond.tappaa.group.GroupManager;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Tappaa implements ModInitializer {
	public static final String MOD_ID = "tappaa";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// todo: setup config with configurate
	// todo: support placeholder api

	@Override
	public void onInitialize() {

		TappaaCommands.registerAll();

		GroupManager.registerGroupEvents();
		DuelManager.registerDuelingEvents();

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
				"i split the commands",
				"thanks to the people who helped test!",
				"check the wiki",
				"i am once again breaking the kit format",
				"ILikeMossItsANiceBlock.java",
				"we got a number one victory royale, yeah tappaa we boutta get down",
				"scotland forever",
				"alba gu bràth"
		};

		return lines[Math.toIntExact(l % lines.length)];
	}
}
