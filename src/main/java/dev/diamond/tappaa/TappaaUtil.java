package dev.diamond.tappaa;

import com.mojang.authlib.GameProfile;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.kit.KitAttributeModifier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class TappaaUtil {

    public static void playSoundToPlayer(ServerPlayer target, SoundEvent sound, float volume, float pitch) {
        target.connection.send(new ClientboundSoundPacket(
                Holder.direct(sound),
                SoundSource.MASTER,
                target.getX(), target.getY(), target.getZ(),
                volume, pitch, target.getRandom().nextLong()
        ));
    }

    public static void setPlayerActionbarText(ServerPlayer target, Component component) {
        target.connection.send(new ClientboundSetActionBarTextPacket(component));
    }

    public static MutableComponent offlinePlayerComponent(MinecraftServer server, UUID uuid, ChatFormatting... formats) {
        Optional<GameProfile> profile = server.services().profileResolver().fetchById(uuid);

        ResolvableProfile resolvedProfile = profile.map(ResolvableProfile::createResolved)
                .orElseGet(() -> ResolvableProfile.createUnresolved(uuid));

        return (Component.empty()
                .append(Component.object(new PlayerSprite(resolvedProfile, true)))
                .append(Component.literal(" "))
                .append(Component.literal(resolvedProfile.partialProfile().name()).withStyle(formats))
        ).withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(EntityTypes.PLAYER, uuid, Component.literal(resolvedProfile.partialProfile().name())))));
    }

    public static Component playerHeadTextComponent(ServerPlayer player) {
        return Component.object(new PlayerSprite(player.getProfile(), true));
    }

    public static MutableComponent playerTextComponent(ServerPlayer player, boolean ignoreTeam, ChatFormatting... formats) {
        ResolvableProfile profile = player.getProfile();

        MutableComponent component = Component.empty();
        MutableComponent playerNameComponent = Component.literal(profile.partialProfile().name()).withStyle(formats);

        if (!ignoreTeam) {
            Optional<GroupTeam> team = GroupManager.INSTANCE.getGroup(player).map(group -> group.getTeamManager().getTeam(player));

            if (team.isPresent()) {
                playerNameComponent = Component.empty();
                playerNameComponent.append(Component.literal(profile.partialProfile().name()).withColor(team.get().getTextColor()));
                playerNameComponent.append(" ");
                playerNameComponent.append(team.get().getIconComponent());
            }
        }

        component.append(Component.object(new PlayerSprite(profile, true)));
        component.append(" ");
        component.append(playerNameComponent);


        component.withStyle(Style.EMPTY.withHoverEvent(
                new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(EntityTypes.PLAYER, player.getUUID(), player.getName()))
        ));

        return component;
    }

    public static MutableComponent playerTextComponent(ServerPlayer player, ChatFormatting... formats) {
        return playerTextComponent(player, false, formats);
    }

    public static MutableComponent itemStackComponent(ItemStack stack) {
        return (Component.empty()
                .append(stack.getDisplayName())
        ).withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplate.fromStack(stack))));
    }

    public static MutableComponent kitComponent(MinecraftServer server, @Nullable ServerPlayer target, Identifier kitId, Kit kit) {
        return (Component.empty()
                .append(Component.literal("[").withStyle(ChatFormatting.GREEN))
                .append(
                        Component.empty()
                                .append(
                                        kit.getTitle().isPresent() ?
                                                kit.getTitle().get() :
                                                Component.literal(kitId.toString())
                                ).withStyle(ChatFormatting.YELLOW)
                )
                .append(Component.literal("]").withStyle(ChatFormatting.GREEN))
        ).withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(kitInfoComponent(server, target, kitId, kit))));
    }

    public static MutableComponent kitInfoComponent(MinecraftServer server, ServerPlayer target, Identifier kitId, Kit kit) {
        MutableComponent component = Component.empty();

        if (kit.getAuthorUuid().isPresent()) {
            component.append("Author: ");
            component.append(offlinePlayerComponent(server, kit.getAuthorUuid().get()));
            component.append("\n");
        }

        if (kit.getTitle().isPresent()) {
            component.append("Identifier: ");
            component.append(kitId.toString());
            component.append("\n");
        }

        component.append("Lives: " + kit.getLives() + "\n");
        component.append("Uses Kit Items: " + (kit.getUsesStacks() ? "yes" : "no") + "\n");
        component.append("Respawn time: " + (String.format("%.1f", kit.getRespawnTicks() / 20f)) + " seconds\n");
        component.append("Gamemode: " + (kit.getUsesAdventure() ? "Adventure" : "Survival") + "\n");

        if (kit.getSpreadDistance() > 0)
            component.append("Random spawn distance from duel origin: " + kit.getSpreadDistance() + " blocks\n");

        if (!kit.getStatusEffects().isEmpty() && target != null) {
            component.append("Effects:");
            for (MobEffectInstance effect : kit.getStatusEffects().values()) {
                component.append("\n  ");
                component.append(Component.translatable(
                        "potion.withDuration",
                        PotionContents.getPotionDescription(effect.getEffect(), effect.getAmplifier()),
                        MobEffectUtil.formatDuration(effect, 1, target.level().tickRateManager().tickrate())
                ).withStyle(effect.getEffect().value().getCategory().getTooltipFormatting()));
            }
            component.append("\n");
        }

        if (!kit.getAttributes().isEmpty() && target != null) {
            component.append("Attribute Modifiers:");
            for (KitAttributeModifier mod : kit.getAttributes().values()) {
                component.append("\n  ");

                MutableComponent attrComponent = Component.empty();
                new ItemAttributeModifiers.Display.Default().apply(attrComponent::append, target, mod.attribute(), mod.modifier());
                component.append(attrComponent);
            }
            component.append("\n");
        }

        if (kit.getUsesStacks()) {
            component.append("Items:");
            if (!kit.items.isEmpty()) {
                for (ItemStack stack : kit.items.values()) {
                    component.append("\n  ");
                    component.append(itemStackComponent(stack));
                    component.append(" x ");
                    component.append(String.valueOf(stack.count()));
                }
            } else {
                component.append(" none");
            }
        }

        return component;
    }

    public static String ticksToMinsSecs(int ticks) {
        int seconds = (int) Math.floor(ticks / 20f);

        int secondsLeft = seconds % 60;
        int minutes = seconds / 60;

        String MM = ((minutes     < 10) ? "0" : "") + minutes;
        String SS = ((secondsLeft < 10) ? "0" : "") + secondsLeft;

        return MM + ":" + SS;
    }

    public static void teleportPlayer(ServerPlayer player, ServerLevel level, Vec3 pos) {
        player.teleportTo(
                level,
                pos.x, pos.y, pos.z,
                Relative.union(Relative.DELTA, Relative.ROTATION),
                player.getYRot(),
                player.getXRot(),
                true
        );
    }

    public static void makeSureChunkAtPointAreGenerated(ServerLevel level, BlockPos point) {
        ChunkPos chunk = ChunkPos.containing(point);
        level.getChunk(chunk.x(), chunk.z()); // if we get the chunk, it generates
    }



    public static boolean devEnvOrDevBuildJar() {
        return FabricLoader.getInstance().isDevelopmentEnvironment() ||
                Boolean.parseBoolean(FabricLoader.getInstance()
                        .getModContainer(Tappaa.MOD_ID)
                        .orElseThrow()
                        .getMetadata()
                        .getCustomValue("tappaa_secret_dev_features_enabled")
                        .getAsString());
    }

    public static boolean devEnvOrConfigOption() {
        return devEnvOrDevBuildJar() || Tappaa.SERVER_CONFIG.pretendItsADevEnvironment;
    }

    public static boolean enableWebServer() {
        return devEnvOrDevBuildJar() && Tappaa.WEB_CONFIG.webServerEnabled;
    }

}
