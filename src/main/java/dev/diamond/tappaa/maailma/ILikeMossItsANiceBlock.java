package dev.diamond.tappaa.maailma;

import org.jetbrains.annotations.ApiStatus;

@Deprecated
@ApiStatus.Experimental
public class ILikeMossItsANiceBlock {
//
//    /**
//    mmmmm moss
//     */
//    public static void computahMakeMeAVeryMossyWorld(MinecraftServer server, ServerPlayer player) {
//        Fantasy fantasyApi = Fantasy.get(server);
//
//        Holder<Biome> biome = server.registryAccess()
//                .lookupOrThrow(Registries.BIOME)
//                .getOrThrow(Biomes.PLAINS);
//
//        FlatLevelGeneratorSettings settings = new FlatLevelGeneratorSettings(
//                Optional.empty(), biome, List.of()
//        );
//        settings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.MOSS_BLOCK));
//        settings.updateLayers();
//
//        FlatLevelSource flatSource = new FlatLevelSource(settings);
//
//        RuntimeLevelConfig levelConfig = new RuntimeLevelConfig()
//                .setDifficulty(Difficulty.NORMAL)
//                .setGenerator(flatSource)
//                .setGameRule(GameRules.ADVANCE_TIME, false)
//                .setGameRule(GameRules.ADVANCE_WEATHER, false)
//                .setGameRule(GameRules.SPAWN_MOBS, false)
//                .setFlat(true)
//                .setSeed(0L);
//
//        RuntimeLevelHandle handle = fantasyApi.openTemporaryLevel(levelConfig);
//
//        TappaaUtil.teleportPlayer(player, handle.asLevel(), new Vec3(0, 1, 0));
//
//    }
//
//
//    public static void heyJimmyGimmeAWorldWithNothin(MinecraftServer server, ServerPlayer player) {
//        Fantasy fantasyApi = Fantasy.get(server);
//
//
//        RuntimeLevelConfig levelConfig = new RuntimeLevelConfig()
//                .setDifficulty(Difficulty.NORMAL)
//                .setGenerator(new VoidChunkGenerator(server))
//                .setGameRule(GameRules.ADVANCE_TIME, false)
//                .setGameRule(GameRules.ADVANCE_WEATHER, false)
//                .setGameRule(GameRules.SPAWN_MOBS, false)
//                .setFlat(true)
//                .setSeed(0L);
//
//        RuntimeLevelHandle handle = fantasyApi.openTemporaryLevel(levelConfig);
//        TappaaUtil.teleportPlayer(player, handle.asLevel(), new Vec3(0, 0, 0));
//
//    }
//
//    // my death was.. greatly exagerrated
//    public static void worldWithLiterallyOnlyAHouse(MinecraftServer server, ServerPlayer player) {
//        Fantasy fantasyApi = Fantasy.get(server);
//
//        Identifier house = Identifier.tryParse("village/plains/houses/plains_small_house_1");
//
//        RuntimeLevelConfig levelConfig = new RuntimeLevelConfig()
//                .setDifficulty(Difficulty.NORMAL)
//                .setGenerator(new VoidChunkGenerator(server))
//                .setGameRule(GameRules.ADVANCE_TIME, false)
//                .setGameRule(GameRules.ADVANCE_WEATHER, false)
//                .setGameRule(GameRules.SPAWN_MOBS, false)
//                .setFlat(true)
//                .setSeed(0L);
//
//        RuntimeLevelHandle handle = fantasyApi.openTemporaryLevel(levelConfig);
//        ServerLevel level = handle.asLevel();
//
//
//        StructureTemplate template = server.getStructureTemplateManager()
//                .get(house)
//                .orElseThrow();
//
//        BlockPos origin = new BlockPos(0, 0, 0);
//        TappaaUtil.makeSureChunkAtPointAreGenerated(level, origin);
//
//        template.placeInWorld(level, origin, origin, new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);
//
//        TappaaUtil.teleportPlayer(player, handle.asLevel(), new Vec3(0, 1, 0));
//
//    }
}
