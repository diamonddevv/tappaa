package dev.diamond.tappaa.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class TappaaWebConfig {

    @Comment("Whether the web server should run or not.")
    public boolean webServerEnabled = false;

    @Comment("The port for the web server to run on.")
    public int port = 8080;
}
