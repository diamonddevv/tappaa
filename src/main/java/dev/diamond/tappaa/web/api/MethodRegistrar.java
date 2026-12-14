package dev.diamond.tappaa.web.api;

import dev.diamond.tappaa.web.api.methods.GamePlayerMethod;
import dev.diamond.tappaa.web.api.methods.GroupPlayerMethod;
import dev.diamond.tappaa.web.api.methods.PlayerMethod;

public class MethodRegistrar {

    // todo: document methods *groan*

    public static final ApiMethod[] METHODS = {
            new PlayerMethod(),
            new GroupPlayerMethod(),
            new GamePlayerMethod()
    };

}
