package dev.diamond.tappaa.config;

import dev.diamond.tappaa.Tappaa;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;

import java.nio.file.Path;

public class ConfigManager {


    public static <T> T loadConfig(String path, Class<T> clazz) {
        try {
            Path filepath = FabricLoader.getInstance().getConfigDir().resolve(path);


            HoconConfigurationLoader loader = HoconConfigurationLoader.builder()
                    .path(filepath)
                    .indent(4)
                    .prettyPrinting(true)

                    .build();

            // if we ever want to make edits at runtime, we need to expose this somehow
            CommentedConfigurationNode node = loader.load();

            T config = node.get(clazz);

            Tappaa.LOGGER.info("successfully loaded config {}", path);

            // save it so that a config that doesnt exist gets created
            node.set(clazz, config);
            loader.save(node);


            return config;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read config", e);
        }
    }

}
