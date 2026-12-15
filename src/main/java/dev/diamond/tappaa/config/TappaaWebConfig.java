package dev.diamond.tappaa.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class TappaaWebConfig {

    @Comment("Whether the web server should run or not. (This currently does nothing unless you are in a development environment)")
    public boolean webServerEnabled = false;

}
