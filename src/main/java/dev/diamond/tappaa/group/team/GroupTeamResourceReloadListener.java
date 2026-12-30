package dev.diamond.tappaa.group.team;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.diamond.tappaa.Tappaa;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class GroupTeamResourceReloadListener implements ResourceManagerReloadListener {

    public static final GroupTeamResourceReloadListener RESOURCE = new GroupTeamResourceReloadListener();

    public static final Identifier ID = Tappaa.id("team");
    public static final String PATH = "tappaa_team";
    public static final String EXTENSION = ".json";

    public static final HashMap<Identifier, GroupTeam> TEAMS = new HashMap<>();

    public static void register() {
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(ID, RESOURCE);
    }

    @Override
    public CompletableFuture<Void> reload(SharedState currentReload, Executor taskExecutor, PreparationBarrier preparationBarrier, Executor reloadExecutor) {
        return ResourceManagerReloadListener.super.reload(currentReload, taskExecutor, preparationBarrier, reloadExecutor);
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        TEAMS.clear();

        Gson gson = new Gson();

        for (Map.Entry<Identifier, Resource> entry : manager.listResources(PATH, id -> true).entrySet()) {

            Identifier loc = entry.getKey();
            Resource resource = entry.getValue();

            String fixedPath = loc.getPath().substring(PATH.length() + 1, loc.getPath().length() - EXTENSION.length());
            Identifier id = Identifier.fromNamespaceAndPath(loc.getNamespace(), fixedPath);

            try {

                JsonElement json = gson.fromJson(resource.openAsReader(), JsonElement.class);
                GroupTeam team = GroupTeam.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();

                team.setIdentifier(id);

                TEAMS.put(id, team);

            } catch (IOException e) {
                Tappaa.LOGGER.error("Failed to read team resource {}: {}", id, e);
            }
        }

    }
}
