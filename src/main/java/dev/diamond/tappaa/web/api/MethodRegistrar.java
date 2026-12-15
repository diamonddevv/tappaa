package dev.diamond.tappaa.web.api;

import dev.diamond.tappaa.web.api.methods.FindPlayerNameMethod;
import dev.diamond.tappaa.web.api.methods.GamePlayerMethod;
import dev.diamond.tappaa.web.api.methods.GroupPlayerMethod;
import dev.diamond.tappaa.web.api.methods.ServerPlayerMethod;

public class MethodRegistrar {

    // todo: document methods *groan*

    public static final ApiMethod[] METHODS = {
            new ServerPlayerMethod(),
            new GroupPlayerMethod(),
            new GamePlayerMethod(),
            new FindPlayerNameMethod()
    };

}
