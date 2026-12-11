package dev.diamond.tappaa.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class TappaaServerConfig {

    @Comment("If true, the mod will load as if it were in a development environment.\nThis will enable certain devlopment features FOR ALL PLAYERS, which is not reccommended. like, at all.")
    public boolean pretendItsADevEnvironment = false;

    @Comment("If true, players without operator status can't create or modify kits.")
    public boolean allowNonOpsToMakeKits = true;


    @Comment("Features relating to groups.")
    public Groups groups = new Groups();


    @ConfigSerializable
    public static class Groups {

        @Comment("If false, /group will not exist.")
        public boolean enabled = true;

        @Comment("If false, players can only create groups if they have operator status.")
        public boolean nonOpsCanCreateGroups = true;

        @Comment("Enable/disable allowTeams.")
        public boolean allowTeams = true;

        @Comment("Allow friendly fire in teams.")
        public boolean teamFriendlyFire = false;
    }
}
