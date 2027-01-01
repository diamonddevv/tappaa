package dev.diamond.tappaa.duel;

import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.duel.notification.DuelNotifications;
import dev.diamond.tappaa.game.AbstractGame;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.QuickDuelGroup;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.mixin.FireworkRocketEntityAccessor;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.GameType;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Duel extends AbstractGame<PlayerDuelState> {
    public static final String TAG_DEATH_FIREWORK = Tappaa.id("duel_death_firework").toString();

    private final Kit kit;

    public Duel(UUID uuid, Group group, Kit kit) {
        super(uuid, group);

        this.kit = kit;
    }

    public Kit getKit() {
        return kit;
    }

    @Override
    public PlayerDuelState getNewStateForPlayer(ServerPlayer player) {
        PlayerDuelState state = new PlayerDuelState(this, player, this.getTeamManager(), this.getKit().getLives(), this.getGroup().getOwner());

        state.getGamemodeTempProp().setTemporary(kit.getUsesAdventure() ? GameType.ADVENTURE : GameType.SURVIVAL);
        state.getItemsTempProp().setTemporary(kit.prepareKitItems(player, this));

        return state;
    }

    @Override
    public int getPregameLengthTicks() {
        return 5 * 20;
    }

    @Override
    public boolean canUseBlockEntities() {
        return false;
    }


    public static Optional<UUID> getDuelUuid(ServerPlayer player) {
        Optional<Group> group = GroupManager.INSTANCE.getGroup(player);
        if (group.isPresent()) {
            if (group.get().hasValidActiveGame()) {
                return Optional.ofNullable(group.get().getGameUuid());
            }
        }
        return Optional.empty();
    }

    public long countPlayerStates(Predicate<PlayerDuelState> state) {
        return this.getStateMap().values().stream().filter(state).count();
    }

    public void withState(ServerPlayer player, Consumer<PlayerDuelState> consumer) {
        consumer.accept(getState(player));
    }

    public void forEachMemberOfDuel(Consumer<ServerPlayer> consumer) {
        getPlayers().forEach(consumer);
    }

    public List<PlayerDuelState> matches(Predicate<PlayerDuelState> statePredicate) {
        return this.getStateMap().values().stream().filter(statePredicate).toList();
    }

    public void checkDuelCanEnd() {
        long playersAlive = countPlayerStates(PlayerDuelState::hasRemainingLives);
        if (playersAlive == 1) {
            endDuel(false);
            return;
        }

        if (allInTeamAndSameTeamFromStates(matches(PlayerDuelState::hasRemainingLives))) {
            endDuel(false);
            return;
        }
    }

    public void endDuel(boolean endedEarly) {

        ArrayList<DuelResult<?>> results = computeDuelResults();
        Component leaderboardMessage = resolveFinalLeaderboardComponent(results,5);


        MutableComponent duelEndedMessage = Component.empty()
                .append("Duel ended. ").withStyle(ChatFormatting.YELLOW);

        String timestamp = TappaaUtil.ticksToMinsSecs(this.getTimerTicks());
        duelEndedMessage.append(
                Component.literal("[" + timestamp + "]\n").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );


        if (!endedEarly) {

            Optional<DuelResult<?>> winner = results.stream().min(new DuelResultComparator(this));

            if (winner.isPresent()) {

                if (winner.get().source instanceof PlayerDuelState state) {

                    DuelStats.PlayerDuelStats winnerStats = DuelStats.getDuelStats(this.getServer()).getPlayerStatsOrCreate(state.player);
                    winnerStats.wins += 1;
                    DuelStats.getDuelStats(this.getServer()).putPlayerStats(state.player, winnerStats);

                } else if (winner.get().source instanceof GroupTeam team) {

                    for (ServerPlayer player : getPlayers()) {
                        if (this.getTeamManager().isInTeam(player, team)) {
                            DuelStats.PlayerDuelStats winnerStats = DuelStats.getDuelStats(this.getServer()).getPlayerStatsOrCreate(player);
                            winnerStats.wins += 1;
                            DuelStats.getDuelStats(this.getServer()).putPlayerStats(player, winnerStats);
                        }
                    }

                }
            }
        }


        forEachMemberOfDuel(player -> {

            withState(player, state -> {
                DuelStats.PlayerDuelStats stats = DuelStats.getDuelStats(this.getServer()).getPlayerStatsOrCreate(player);
                stats.duelsPlayed += 1;
                stats.kills += state.getKills();
                stats.deaths += state.getDeaths();
                stats.totemPops += state.getTotemPops();
                DuelStats.getDuelStats(this.getServer()).putPlayerStats(player, stats);
            });

            player.sendSystemMessage(duelEndedMessage);
            player.sendSystemMessage(leaderboardMessage);
            restorePlayerToPreDuel(player);
        });

        if (this.getGroup() instanceof QuickDuelGroup quickDuelGroup) {
            GroupManager.INSTANCE.disbandGroup(quickDuelGroup, true);
        }

        DuelManager.removeDuel(this);
    }

    public void eliminatePlayer(ServerPlayer player) {
        if (this.involvesPlayer(player)) {

            DuelNotifications.onPlayerEliminated(player, this.getTimerTicks());

            withState(player, state -> {
                state.setLives(0);
                state.setRespawnTimer(this.getKit().getRespawnTicks());
                state.setAwaitingRespawn(false);
                restorePlayerToPreDuel(player);

                if (state.getTeam() != null && getTeamManager().playersInTeam(state.getTeam()).stream().noneMatch(p -> getState(p).hasRemainingLives())) {
                    DuelNotifications.onTeamEliminated(state.getTeam(), this.getTimerTicks());
                }
            });

            checkDuelCanEnd();
        }
    }

    public void restorePlayerToPreDuel(ServerPlayer player) {
        withState(player, state -> {
            state.getGamemodeTempProp().revert();

            resetHealthAndHunger(player);
            player.removeAllEffects();

            kit.removeKitAttributes(player);

            // we're putting the player back to what they had before the duel,
            // so we need to make sure we give them everything they got during the duel

            List<ItemStack> stacks = Kit.getCopyOfItems(player, true);
            state.getItemsTempProp().revert();
            stacks.forEach(player.getInventory()::add);


            state.getLocationTempProp().revert();
        });
    }

    public void onPregameStarts() {
        forEachMemberOfDuel(player -> withState(player, state -> {
            state.getGamemodeTempProp().applyTemporary();

            player.removeAllEffects();
            resetHealthAndHunger(player);
            kit.applyKitEffectsToPlayer(player);

            fixPlayerItemsForDueling(player);

            player.sendSystemMessage(Component.literal("Starting duel!").withStyle(ChatFormatting.YELLOW));

        }));
    }

    public void onPregameEnds() {
        forEachMemberOfDuel(player -> withState(player, state -> {
            resetHealthAndHunger(player);
            state.getLocationTempProp().applyTemporary();
        }));
    }

    @Override
    public void onStart() {

    }

    @Override
    public void onEnd() {
        endDuel(true);
    }

    @Override
    public void onPlayerDies(ServerPlayer player, @Nullable ServerPlayer killer) {
        TappaaUtil.playSoundToPlayer(player, SoundEvents.WARDEN_ATTACK_IMPACT, 1, 0.8f);

        MutableComponent deathMessage = Component.empty();

        deathMessage.append(Component.literal("[" + TappaaUtil.ticksToMinsSecs(this.getTimerTicks()) + "] ").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));

        deathMessage.append(TappaaUtil.playerTextComponent(player, ChatFormatting.GOLD));
        if (killer == null) {
            deathMessage.append(Component.literal(" died").withStyle(ChatFormatting.YELLOW));
        } else {
            deathMessage.append(Component.literal(" was killed by ").withStyle(ChatFormatting.YELLOW)).append(TappaaUtil.playerTextComponent(killer, ChatFormatting.GOLD));
        }

        forEachMemberOfDuel(member -> {
            if (member != player) {
                TappaaUtil.playSoundToPlayer(member, SoundEvents.NOTE_BLOCK_COW_BELL.value(), 1, 0.1f);
            }
            member.sendSystemMessage(deathMessage);
        });

        Duel.spawnKillFirework(player);

        // output
        player.setGameMode(GameType.SPECTATOR);
        resetHealthAndHunger(player); // this needs to happen WHEN we die, not after, or the "you died!" screen still shows
        withState(player, state -> {
            state.reduceLives();
            player.sendSystemMessage(Component.literal("Died in [" + TappaaUtil.ticksToMinsSecs(this.getTimerTicks() - state.getLastDeathTime()) + "] | Lives remaining: " + state.remainingLives()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            state.setRespawnTimer(this.getKit().getRespawnTicks());
            if (state.hasRemainingLives()) {
                state.setAwaitingRespawn(true);
            }
            state.setLastDeathTime(this.getTimerTicks());
        });

        // notification
        DuelNotifications.onPlayerDies(player, this.getTimerTicks(), Optional.ofNullable(killer));

        checkDuelCanEnd();
    }

    public void tickPregame() {
        forEachMemberOfDuel(player -> {
            if (this.getPregameTicks() % 20 == 0) {
                TappaaUtil.playSoundToPlayer(player, SoundEvents.NOTE_BLOCK_BIT.value(), 1f, this.getPregameTicks() <= 0 ? 1f : 0.5f);
            }
            TappaaUtil.setPlayerActionbarText(
                    player,
                    Component.literal(
                            String.format("Starting in: %.1f seconds", this.getPregameTicks() / 20f)
                    )
            );
        });
    }

    @Override
    public void tickGame() {

    }

    @Override
    public void onPlayerLeavesServer(ServerPlayer player) {
        this.forEachMemberOfDuel(member -> {
            member.sendSystemMessage(
                    Component.empty()
                            .append(TappaaUtil.playerTextComponent(player, ChatFormatting.GOLD, ChatFormatting.ITALIC))
                            .append(Component.literal(" was automatically eliminated from the duel.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC))
            );
        });
        this.eliminatePlayer(player);
    }

    public void onRespawn(ServerPlayer player) {
        withState(player, state -> {
            state.getGamemodeTempProp().applyTemporary();

            player.removeAllEffects();
            kit.removeKitAttributes(player);

            state.getLocationTempProp().applyTemporary();
            kit.applyKitEffectsToPlayer(player);

            fixPlayerItemsForDueling(player);

            state.setAwaitingRespawn(false);
        });
    }

    public void fixPlayerItemsForDueling(ServerPlayer player) {
        withState(player, state -> {

            // the kit ignores empty slots now, so we dont
            // need to give back the items the player gained during the duel

            // clear player of kit items
            Kit.clearPlayerInventory(player, true);

            // apply temporary property, giving back fresh set of kit items
            state.getItemsTempProp().applyTemporary();

        });
    }

    public void resetHealthAndHunger(ServerPlayer player) {
        player.setHealth(20.0f);
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(5);
    }

    public void onKilledPlayer(ServerPlayer killer) {
        withState(killer, PlayerDuelState::incrementKills);
    }

    @Override
    public void onPlayerUsesTotem(ServerPlayer player, ServerPlayer attacker) {
        this.getState(player).incrementTotemPops();
        DuelNotifications.onPlayerUsesTotem(player, this.getTimerTicks());
    }

    public boolean allInTeamAndSameTeamFromStates(List<PlayerDuelState> states) {
        Optional<GroupTeam> target = states.stream().findFirst().map(PlayerDuelState::getTeam);
        return states.stream().allMatch(state -> target.isPresent() && state.getTeam() == target.get());
    }

    public static void spawnKillFirework(ServerPlayer player) {
        List<FireworkExplosion> explosions = new ArrayList<>();
        explosions.add(new FireworkExplosion(FireworkExplosion.Shape.BURST, IntList.of(
                0x800606,
                0xab0909,
                0x9f1212
        ), IntList.of(
                0x540808,
                0xacacac,
                0x000000
        ), true, false));


        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET, 1);
        stack.set(DataComponents.FIREWORKS, new Fireworks(0, explosions));

        FireworkRocketEntity firework = new FireworkRocketEntity(
                player.level(),
                player.getX(), player.getY(), player.getZ(),
                stack
        );
        firework.addTag(TAG_DEATH_FIREWORK); // so we can differentiate this from other fireworks and apply some custom behavior in mixins.
        ((FireworkRocketEntityAccessor) firework).tappaa$setFireworkLifetime(0);
        Projectile.spawnProjectile(firework, player.level(), stack);

    }

    private ArrayList<DuelResult<?>> computeDuelResults() {
        ArrayList<DuelResult<PlayerDuelState>> individualResults = new ArrayList<>();
        HashMap<GroupTeam, DuelResult<GroupTeam>> teamResults = new HashMap<>();

        for (PlayerDuelState state : this.getStateMap().values()) {
            if (this.getTeamManager().isInAnyTeam(state.player)) {
                GroupTeam team = state.getTeam();
                assert team != null;
                DuelResult<GroupTeam> result = teamResults.getOrDefault(team, new DuelResult<>(0, 0, 0, team.getComponent(this.getTeamManager()), team));
                DuelResult<GroupTeam> merged = result.merge(DuelResult.fromDuelStateForTeam(state, this));
                if (merged != null) teamResults.put(team, merged);
            } else {
                individualResults.add(DuelResult.fromDuelState(state));
            }
        }

        ArrayList<DuelResult<?>> collapsedResults = new ArrayList<>();
        collapsedResults.addAll(individualResults);
        collapsedResults.addAll(teamResults.values());
        return collapsedResults;
    }

    private Component resolveFinalLeaderboardComponent(ArrayList<DuelResult<?>> results, int resultsToDisplay) {

        List<DuelResult<?>> sortedTeams = results.stream().sorted(new DuelResultComparator(this)).toList();

        MutableComponent component = Component.empty();

        component.append("\n");

        for (int i = 0; i < resultsToDisplay; i++) {
            if (i >= results.size()) break;

            DuelResult<?> result = sortedTeams.get(i);

            component.append(Component.literal((i + 1) + ") ").withStyle(ChatFormatting.YELLOW));
            component.append(result.nameComponent());
            component.append(Component.literal(": ").withStyle(ChatFormatting.YELLOW));
            component.append(getArbitraryStatsDisplayComponent(result.kills, result.deaths, result.totemPops));
            component.append(Component.literal("\n"));

        }

        return component;
    }

    public MutableComponent getArbitraryStatsDisplayComponent(int kills, int deaths, int totemPops) {
        MutableComponent component = Component.empty();

        Component seperator = Component.literal(" | ").withStyle(ChatFormatting.YELLOW);

        MutableComponent killsComponent = Component.empty();
        killsComponent.append(Component.literal(String.valueOf(kills)).withStyle(ChatFormatting.AQUA));
        killsComponent.append(Component.literal(" ⚔").withStyle(ChatFormatting.YELLOW));
        killsComponent.withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(
                Component.literal("Killed other players " + kills + " times")
        )));
        component.append(killsComponent);


        component.append(seperator);

        MutableComponent deathsComponent = Component.empty();
        deathsComponent.append(Component.literal(String.valueOf(deaths)).withStyle(ChatFormatting.AQUA));
        deathsComponent.append(Component.literal(" ☠").withStyle(ChatFormatting.YELLOW));
        deathsComponent.withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(
                Component.literal("Died " + deaths + " times")
        )));
        component.append(deathsComponent);

        component.append(seperator);

        MutableComponent totemPopsComponent = Component.empty();
        totemPopsComponent.append(Component.literal(String.valueOf(totemPops)).withStyle(ChatFormatting.AQUA));
        totemPopsComponent.append(Component.literal(" ").withStyle(ChatFormatting.YELLOW));
        totemPopsComponent.append(Component.object(new AtlasSprite(
                Identifier.fromNamespaceAndPath("minecraft", "items"),
                Identifier.fromNamespaceAndPath("minecraft", "item/totem_of_undying"))
        ));
        totemPopsComponent.withStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(
                Component.literal("Popped other players totems " + totemPops + " times")
        )));
        component.append(totemPopsComponent);

        return component;
    }

    public Component getStatsDisplayComponent(ServerPlayer player, boolean showLives, boolean showTeam) {

        int kills = getState(player).getKills();
        int deaths = getState(player).getDeaths();
        int totemPops = getState(player).getTotemPops();

        Component seperator = Component.literal(" | ").withStyle(ChatFormatting.YELLOW);
        MutableComponent component = getArbitraryStatsDisplayComponent(kills, deaths, totemPops);

        if (showLives) {
            int lives = getState(player).remainingLives();
            component.append(seperator);
            component.append(Component.literal(String.valueOf(lives)).withStyle(ChatFormatting.AQUA));
            component.append(Component.literal(" ❤").withStyle(ChatFormatting.YELLOW));
        }

        if (showTeam) {
            if (this.getTeamManager().isInAnyTeam(player)) {
                GroupTeam team = this.getTeamManager().getTeam(player);
                component.append(seperator);
                component.append(team.getIconComponent());
                component.append(" ");
                for (PlayerDuelState p : matches(s ->
                        this.getTeamManager().isInTeam(s.player, team) &&
                                s.hasRemainingLives()
                )) {
                    component.append(TappaaUtil.playerHeadTextComponent(p.player));
                }
            }
        }

        return component;
    }


    // todo: extract results system to superclass
    private record DuelResultComparator(Duel duel) implements Comparator<DuelResult<?>> {

        @Override
        public int compare(DuelResult<?> results1, DuelResult<?> results2) {

            return DuelResultComparator.compareRaw(
                    results1.kills, results2.kills,
                    results1.deaths, results2.deaths,
                    results1.totemPops, results2.totemPops
            );
        }

        private static int compareRaw(
                int kills1, int kills2,
                int deaths1, int deaths2,
                int totemPops1, int totemPops2
        ) {

            float kdr1 = (kills1 + deaths1) != 0 ? ((float) kills1 / (kills1 + deaths1)) : 0f;
            float kdr2 = (kills2 + deaths2) != 0 ? ((float) kills2 / (kills2 + deaths2)) : 0f;


            int kdrComp = Float.compare(kdr2, kdr1);
            if (kdrComp != 0) return kdrComp;

            return Integer.compare(totemPops2, totemPops1);
        }
    }


    private record DuelResult<T>(int kills, int deaths, int totemPops, Component nameComponent, T source) {
        public DuelResult<T> merge(DuelResult<T> other) {
            if (source != other.source) return null;
            return new DuelResult<>(this.kills + other.kills, this.deaths + other.deaths, this.totemPops + other.totemPops, nameComponent, source);
        }

        public static DuelResult<PlayerDuelState> fromDuelState(PlayerDuelState state) {
            return new DuelResult<>(state.getKills(), state.getDeaths(), state.getTotemPops(), TappaaUtil.playerTextComponent(state.player, ChatFormatting.GOLD), state);
        }

        public static DuelResult<GroupTeam> fromDuelStateForTeam(PlayerDuelState state, Duel duel) {
            assert state.getTeam() != null;
            return new DuelResult<>(state.getKills(), state.getDeaths(), state.getTotemPops(), state.getTeam().getComponent(duel.getTeamManager()), state.getTeam());
        }
    }
}
