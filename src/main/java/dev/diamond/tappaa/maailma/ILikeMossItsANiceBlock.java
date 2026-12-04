package dev.diamond.tappaa.maailma;

import dev.diamond.tappaa.TappaaUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import xyz.nucleoid.fantasy.Fantasy;
import xyz.nucleoid.fantasy.RuntimeLevelConfig;
import xyz.nucleoid.fantasy.RuntimeLevelHandle;
import xyz.nucleoid.fantasy.util.VoidChunkGenerator;

import java.util.List;
import java.util.Optional;

public class ILikeMossItsANiceBlock {

    /**
    mmmmm moss
     */
    public static void computahMakeMeAVeryMossyWorld(MinecraftServer server, ServerPlayer player) {
        Fantasy fantasyApi = Fantasy.get(server);

        Holder<Biome> biome = server.registryAccess()
                .lookupOrThrow(Registries.BIOME)
                .getOrThrow(Biomes.PLAINS);

        FlatLevelGeneratorSettings settings = new FlatLevelGeneratorSettings(
                Optional.empty(), biome, List.of()
        );
        settings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.MOSS_BLOCK));
        settings.updateLayers();

        FlatLevelSource flatSource = new FlatLevelSource(settings);

        RuntimeLevelConfig levelConfig = new RuntimeLevelConfig()
                .setDifficulty(Difficulty.NORMAL)
                .setGenerator(flatSource)
                .setGameRule(GameRules.ADVANCE_TIME, false)
                .setGameRule(GameRules.ADVANCE_WEATHER, false)
                .setGameRule(GameRules.SPAWN_MOBS, false)
                .setFlat(true)
                .setSeed(0L);

        RuntimeLevelHandle handle = fantasyApi.openTemporaryLevel(levelConfig);

        TappaaUtil.teleportPlayer(player, handle.asLevel(), new Vec3(0, 1, 0));

    }


    public static void heyJimmyGimmeAWorldWithNothin(MinecraftServer server, ServerPlayer player) {
        Fantasy fantasyApi = Fantasy.get(server);


        RuntimeLevelConfig levelConfig = new RuntimeLevelConfig()
                .setDifficulty(Difficulty.NORMAL)
                .setGenerator(new VoidChunkGenerator(server))
                .setGameRule(GameRules.ADVANCE_TIME, false)
                .setGameRule(GameRules.ADVANCE_WEATHER, false)
                .setGameRule(GameRules.SPAWN_MOBS, false)
                .setFlat(true)
                .setSeed(0L);

        RuntimeLevelHandle handle = fantasyApi.openTemporaryLevel(levelConfig);
        TappaaUtil.teleportPlayer(player, handle.asLevel(), new Vec3(0, 0, 0));

    }

    // my death was.. greatly exagerrated
    public static void worldWithLiterallyOnlyAHouse(MinecraftServer server, ServerPlayer player) {
        Fantasy fantasyApi = Fantasy.get(server);

        Identifier house = Identifier.tryParse("village/plains/houses/plains_small_house_1");

        RuntimeLevelConfig levelConfig = new RuntimeLevelConfig()
                .setDifficulty(Difficulty.NORMAL)
                .setGenerator(new VoidChunkGenerator(server))
                .setGameRule(GameRules.ADVANCE_TIME, false)
                .setGameRule(GameRules.ADVANCE_WEATHER, false)
                .setGameRule(GameRules.SPAWN_MOBS, false)
                .setFlat(true)
                .setSeed(0L);

        RuntimeLevelHandle handle = fantasyApi.openTemporaryLevel(levelConfig);
        ServerLevel level = handle.asLevel();


        StructureTemplate template = server.getStructureTemplateManager()
                .get(house)
                .orElseThrow();

        // this sucks balls i hate it, ill fix it and make it nicer when i come to doing this properly
        BlockPos origin = new BlockPos(0, 0, 0);
        ChunkPos min = ChunkPos.containing(origin);
        ChunkPos max = ChunkPos.containing(origin.offset(template.getSize()));
        for (int cx = min.x(); cx <= max.x(); cx++) {
            for (int cz = min.z(); cz <= max.z(); cz++) {
                level.getChunk(cx, cz);
            }
        }

        template.placeInWorld(level, origin, origin, new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);

        TappaaUtil.teleportPlayer(player, handle.asLevel(), new Vec3(0, 1, 0));

    }

}
