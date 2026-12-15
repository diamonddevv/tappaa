package dev.diamond.tappaa.web.api.methods;

public class MethodRegistrar {

    // todo: document methods *groan*

    public static final ApiMethod[] METHODS = {
            new ServerPlayerMethod(),
            new GroupPlayerMethod(),
            new GamePlayerMethod(),
            new FindPlayerNameMethod(),
            new GroupsMethod(),
            new QueryDuelStatsMethod(),
            new DuelStatsMethod(),
    };

}
