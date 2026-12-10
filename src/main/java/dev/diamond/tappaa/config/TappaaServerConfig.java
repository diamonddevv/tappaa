package dev.diamond.tappaa.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class TappaaServerConfig {

    @Comment("If true, the mod will load as if it were in a development environment.\nThis will enable certain devlopment features FOR ALL PLAYERS, which is not reccommended. like, at all.")
    public boolean pretendItsADevEnvironment = false;

    @Comment("If true, players are allowed to create groups. If false, the command is simply never registered.")
    public boolean enableGroups = true;

    @Comment("If true, players without operator status can't create or modify kits.")
    public boolean allowNonOpsToMakeKits = true;
}
