package dev.diamond.tappaa.duel.notification;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

public class DuelNotificationUtil {
    public static BiMap<Identifier, MapCodec<? extends DuelNotification>> REGISTRY = HashBiMap.create();

    public static final Codec<MapCodec<? extends DuelNotification>> TYPE_CODEC = Identifier.CODEC.comapFlatMap(
            type -> {
                MapCodec<? extends DuelNotification> codec = REGISTRY.get(type);
                return codec != null
                        ? DataResult.success(codec)
                        : DataResult.error(() -> "unknown duel notification type: " + type, codec);
            },
            codec -> REGISTRY.inverse().get(codec)
    );

    public static Codec<DuelNotification> CODEC = TYPE_CODEC.dispatch("type", DuelNotification::codec, Function.identity());

    public static void register(Identifier id, MapCodec<? extends DuelNotification> mapCodec) {
        REGISTRY.put(id, mapCodec);
    }
}
