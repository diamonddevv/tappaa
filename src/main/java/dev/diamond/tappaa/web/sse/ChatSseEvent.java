package dev.diamond.tappaa.web.sse;

import com.mojang.serialization.Codec;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.web.WebServerManager;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class ChatSseEvent implements SSEvent<Component> {

    public static final ChatSseEvent INSTANCE = new ChatSseEvent();

    @Override
    public Identifier getId() {
        return Tappaa.id("chat");
    }

    @Override
    public Codec<Component> getCodec() {
        return ComponentSerialization.CODEC;
    }

    public static void onChat(PlayerChatMessage playerChatMessage, ServerPlayer player, ChatType.Bound bound) {

        WebServerManager.INSTANCE.sendEvent(INSTANCE, playerChatMessage.decoratedContent());
    }
}
