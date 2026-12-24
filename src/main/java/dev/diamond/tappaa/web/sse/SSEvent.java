package dev.diamond.tappaa.web.sse;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;

public interface SSEvent<T> {

    Identifier getId();
    Codec<T> getCodec();
}
