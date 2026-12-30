package dev.diamond.tappaa.web.api.param;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.diamond.tappaa.Tappaa;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public class ApiParamTypes {

    public static final ApiParamType<String> STRING = s -> s;
    public static final ApiParamType<Integer> INT = Integer::valueOf;
    public static final ApiParamType<Boolean> BOOL = Boolean::valueOf;
    public static final ApiParamType<UUID> UUID = java.util.UUID::fromString;
    public static final ApiParamType<Identifier> IDENTIFIER = Identifier::parse;



    public static <T> ApiParamType<T> ofCodec(Codec<T> codec) {
        return s -> codec.parse(JsonOps.INSTANCE, new Gson().fromJson(s, JsonElement.class)).resultOrPartial(Tappaa.LOGGER::error).orElseThrow();
    }
}
