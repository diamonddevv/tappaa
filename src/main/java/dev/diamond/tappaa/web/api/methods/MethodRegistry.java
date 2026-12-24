package dev.diamond.tappaa.web.api.methods;

import java.util.HashMap;

public class MethodRegistry {

    // todo: document methods *groan*

    public static final MethodRegistry INSTANCE = new MethodRegistry();

    private final HashMap<String, ApiMethod> methods;

    protected MethodRegistry() {
        this.methods = new HashMap<>();
    }

    public HashMap<String, ApiMethod> getMethods() {
        return methods;
    }

    /**
     * Register an API method. The path to resolve a request to takes the following form: <br><br>
     * <code>/api/{modid}/{path}</code>
     * <br><br>
     * The reasoning behind this is so that other mods that extend tappaa could register API methods if they want,
     * but the inclusion of the modid is to try and avoid conflicts. also, to identify who made a specific api method.
     *
     * @param modid The identifier of your mod. Probably some constant <code>MOD_ID</code> in your main entrypoint class.
     * @param path The path at which the method is found.
     * @param method An <code>ApiMethod</code> object to register to this endpoint.
     * @see ApiMethod
     */
    public static void registerMethod(String modid, String path, ApiMethod method) {
        INSTANCE.methods.put(modid + "/" + path, method);
    }

}
