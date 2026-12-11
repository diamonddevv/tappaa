package dev.diamond.tappaa.game;

import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.duel.Duel;
import dev.diamond.tappaa.duel.DuelManager;
import dev.diamond.tappaa.duel.PlayerDuelState;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.kit.Kit;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.BlockEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameManager {

    private final ConcurrentHashMap<UUID, AbstractGame<?>> games;
    protected GameManager() {
        this.games = new ConcurrentHashMap<>();
    }

    public static final GameManager INSTANCE = new GameManager();


    public Optional<AbstractGame<?>> getGame(ServerPlayer player) {
        return GroupManager.INSTANCE.getGroup(player).map(Group::getGameUuid).flatMap(this::findGame);
    }

    public Optional<AbstractGame<?>> findGame(UUID uuid) {
        return Optional.ofNullable(this.games.get(uuid));
    }

    public void addGame(UUID uuid, AbstractGame<?> game) {
        this.games.put(uuid, game);
    }

    public void removeGame(UUID uuid) {
        this.games.remove(uuid);
    }


    public static void registerGameEvents() {
        ServerLifecycleEvents.SERVER_STARTED.register(GameManager::serverStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(GameManager::serverStopping);
        ServerTickEvents.START_SERVER_TICK.register(GameManager::serverTick);

        ServerPlayerEvents.LEAVE.register(GameManager::playerLeavesServer);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(GameManager::canEntityTakeDamage);
        ServerLivingEntityEvents.ALLOW_DEATH.register(GameManager::allowEntityDeath);

        BlockEvents.USE_ITEM_ON.register((_, blockState, _, _, player, _, _) -> useBlock(blockState, player));
        BlockEvents.USE_WITHOUT_ITEM.register((blockState, _, _, player, _) -> useBlock(blockState, player));
    }

    private static void serverStarted(MinecraftServer minecraftServer) {
        // immediately add the default kits
        Kit.saveDefaultKits(minecraftServer);
    }

    private static void serverStopping(MinecraftServer minecraftServer) {

        for (AbstractGame<?> game : GameManager.INSTANCE.games.values()) {
            game.onEnd();
        }

    }

    private static void serverTick(MinecraftServer server) {
        for (AbstractGame<?> game : GameManager.INSTANCE.games.values()) {
            game.tick();
        }
    }

    public static boolean allowEntityDeath(LivingEntity livingEntity, DamageSource damageSource, float damageAmount) {

        if (livingEntity instanceof ServerPlayer player) {
            Optional<AbstractGame<?>> game = GameManager.INSTANCE.getGame(player);

            if (game.isPresent()) {

                Entity killerEntity = damageSource.getEntity();
                ServerPlayer killer = null;

                if (player.isHolding(item -> item.has(DataComponents.DEATH_PROTECTION))) {
                    if (killerEntity instanceof ServerPlayer killerPlayer && game.get().involvesPlayer(killerPlayer)) {
                        game.get().onPlayerUsesTotem(player, killerPlayer);
                    }
                    return true;
                }


                if (killerEntity instanceof ServerPlayer killerPlayer && game.get().involvesPlayer(killerPlayer)) {
                    // do something with the player that killed them
                    killer = killerPlayer;
                    game.get().onKilledPlayer(killerPlayer);
                }

                game.get().onPlayerDies(player, killer);

                return false;
            }
        }
        return true;
    }

    public static void playerLeavesServer(ServerPlayer player) {
        Optional<AbstractGame<?>> game = GameManager.INSTANCE.getGame(player);
        game.ifPresent(abstractGame -> abstractGame.onPlayerLeavesServer(player));
    }


    private static @Nullable InteractionResult useBlock(BlockState blockState, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Optional<AbstractGame<?>> game = GameManager.INSTANCE.getGame(serverPlayer);
            if (game.isPresent()) {
                if (game.get().canUseBlockEntities()) return null;

                if (blockState.getBlock() instanceof BaseEntityBlock) {
                    return InteractionResult.FAIL;
                }
            }
        }
        return null;
    }

    public static boolean canEntityTakeDamage(LivingEntity livingEntity, DamageSource damageSource, float damage) {
        if (livingEntity instanceof ServerPlayer player) {
            Optional<AbstractGame<?>> game = GameManager.INSTANCE.getGame(player);
            if (game.isPresent()) {

                if (game.get().isInPregame()) return false;

                Entity aggressor = damageSource.getEntity();

                if (aggressor instanceof ServerPlayer playerAggressor) {

                    if (aggressor == player) return true;

                    GroupTeam aggressorTeam = game.get().getTeamManager().getTeam(playerAggressor);
                    GroupTeam victimTeam = game.get().getTeamManager().getTeam(player);

                    if (aggressorTeam != null && victimTeam != null) {
                        if (aggressorTeam == victimTeam && !Tappaa.SERVER_CONFIG.groups.teamFriendlyFire) {
                            return false;
                        }
                    }
                }

                return !(aggressor instanceof ServerPlayer aggressorPlayer) || game.get().involvesPlayer(aggressorPlayer);
            }
        }
        return true;
    }
}
