package dev.diamond.tappaa.config;

import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
@ApiStatus.Experimental
public class TappaaDevConfig {

    // these config options are intended for developer use.
    // the config is only ever loaded if the mod is in a development environment.
    // the "pretendItsADevEnvironment" flag in the main server config is ignored for this
    // mainly for my private beta testing server

    @Comment("auto set server motd with mod ver. and discord")
    public boolean autoMotd = false;

    private static String getFynnSillyGoofyMotd() {
        return String.format("tappaa %s test\ndm @diamonddevv on discord for info",
                FabricLoader.getInstance()
                        .getModContainer(Tappaa.MOD_ID)
                        .orElseThrow()
                        .getMetadata()
                        .getVersion()
                        .getFriendlyString()
        );
    }

    public static void onMcServerStarting(MinecraftServer server) {
        if (TappaaUtil.devEnvOrDevBuildJar()) {
            if (Tappaa.DEV_CONFIG.autoMotd) {
                server.setMotd(getFynnSillyGoofyMotd());
            }
        }
    }
}
