package dev.diamond.tappaa.duel;

import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.group.GroupTeam;
import dev.diamond.tappaa.kit.Kit;
import dev.diamond.tappaa.mixin.FireworkRocketEntityAccessor;
import it.unimi.dsi.fastutil.ints.IntList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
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

public class Duel {

    // todo: add teams. im not sure if this should be a rule on the kit..?
    //       okay, so i thought about it. no, they shouldn't be on kits, but they should
    //       require that you be in a group. this already groups together eligible players,
    //       and from there you can create teams for players.
    //       if i can figure out individual glowing, i might add that too. but its not a priority.
    //       otherwise maybe i could send particles at a player to only some others, but that
    //       is likely similar if not more complex code for less effect.

    public static final AttachmentType<UUID> DUEL_ID_ATTACHMENT = AttachmentRegistry.create(
            Tappaa.id("duel_id"),
            builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .copyOnDeath()
    );
    public static final String TAG_DEATH_FIREWORK = Tappaa.id("duel_death_firework").toString();

    public static final int PREGAME_TICKS = 5 * 20;

    private final UUID uuid;
    private final HashMap<UUID, PlayerDuelState> playerStateMap;
    private final Kit kit;
    private final int initialLives;
    private int pregameTimeTicks;
    private final int respawnTicks;
    private final MinecraftServer server;
    private int timerTicks;
    private final Consumer<Duel> onEnd;

    public Duel(UUID uuid, MinecraftServer server, Kit kit, ServerPlayer owner, Collection<ServerPlayer> players, Consumer<Duel> onEnd) {
        this.uuid = uuid;
        this.server = server;
        this.kit = kit;

        this.playerStateMap = new HashMap<>();

        this.initialLives = kit.getLives();
        this.respawnTicks = kit.getRespawnTicks();

        this.pregameTimeTicks = PREGAME_TICKS;
        this.timerTicks = 0;

        this.onEnd = onEnd;

        // create duelstates
        players.forEach(player -> {
            PlayerDuelState state = new PlayerDuelState(this, player, this.initialLives, owner);

            state.getGamemodeTempProp().setTemporary(kit.getUsesAdventure() ? GameType.ADVENTURE : GameType.SURVIVAL);
            state.getItemsTempProp().setTemporary(kit.prepareKitItems(player, this));

            this.playerStateMap.put(player.getUUID(), state);
            setDuelAttachment(player);
        });

        onPregameStarts();
    }

    public UUID getUuid() {
        return uuid;
    }

    public Kit getKit() {
        return kit;
    }

    public Collection<ServerPlayer> getPlayerStateMap() {
        return this.playerStateMap.keySet().stream().map(server.getPlayerList()::getPlayer).toList();
    }

    public boolean involvesPlayer(ServerPlayer player) {
        return playerStateMap.containsKey(player.getUUID());
    }

    public PlayerDuelState getDuelState(ServerPlayer player) {
        return playerStateMap.get(player.getUUID());
    }

    public void setDuelAttachment(ServerPlayer player) {
        player.setAttached(DUEL_ID_ATTACHMENT, uuid);
    }

    public void clearDuelAttachment(ServerPlayer player) {
        Optional<UUID> uuid = getDuelUuid(player);
        if (uuid.isEmpty() || uuid.get() == getUuid()) {
            player.removeAttached(DUEL_ID_ATTACHMENT);
        }
    }

    public static Optional<UUID> getDuelUuid(ServerPlayer player) {
        if (player.hasAttached(DUEL_ID_ATTACHMENT)) {
            return Optional.ofNullable(player.getAttached(DUEL_ID_ATTACHMENT));
        } else {
            return Optional.empty();
        }
    }

    public long countPlayerStates(Predicate<PlayerDuelState> state) {
        return playerStateMap.values().stream().filter(state).count();
    }

    public void withState(ServerPlayer player, Consumer<PlayerDuelState> consumer) {
        consumer.accept(playerStateMap.get(player.getUUID()));
    }

    public void forEachMemberOfDuel(Consumer<ServerPlayer> consumer) {
        getPlayerStateMap().forEach(consumer);
    }

    public List<PlayerDuelState> matches(Predicate<PlayerDuelState> statePredicate) {
        return playerStateMap.values().stream().filter(statePredicate).toList();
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

    public boolean isInPregame() {
        return this.pregameTimeTicks > 0;
    }

    public void tick() {
        this.timerTicks++;

        if (this.isInPregame()) {
            this.pregameTimeTicks--;

            tickPregame();

            if (pregameTimeTicks <= 0) {
                onPregameEnds();
            }
        }
    }

    public void endDuel(boolean endedEarly) {

        GroupTeam groupTeam = matches(PlayerDuelState::hasRemainingLives).getFirst().getTeam();
        boolean teamVictory = groupTeam != null;

        Component leaderboardMessage;
        if (teamVictory) {
            leaderboardMessage = resolveFinalLeaderboardComponentTeams(3);
        } else {
            leaderboardMessage = resolveFinalLeaderboardComponent(3);
        }


        MutableComponent duelEndedMessage = Component.empty()
                .append("Duel ended. ").withStyle(ChatFormatting.YELLOW);

        String timestamp = TappaaUtil.ticksToMinsSecs(this.timerTicks);
        duelEndedMessage.append(
                Component.literal("[" + timestamp + "]\n").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );


        if (!endedEarly) {
            Optional<ServerPlayer> winner = getPlayerStateMap().stream().min(new DuelLeaderboardComparator(this));
            if (winner.isPresent()) {
                DuelStats.PlayerDuelStats winnerStats = DuelStats.getDuelStats(server).getPlayerStatsOrCreate(winner.get());
                winnerStats.wins += 1;
                DuelStats.getDuelStats(server).putPlayerStats(winner.get(), winnerStats);
            }
        }


        forEachMemberOfDuel(player -> {

            withState(player, state -> {
                DuelStats.PlayerDuelStats stats = DuelStats.getDuelStats(server).getPlayerStatsOrCreate(player);
                stats.duelsPlayed += 1;
                stats.kills += state.getKills();
                stats.deaths += state.getDeaths();
                stats.totemPops += state.getTotemPops();
                DuelStats.getDuelStats(server).putPlayerStats(player, stats);
            });

            clearDuelAttachment(player);
            player.sendSystemMessage(duelEndedMessage);
            player.sendSystemMessage(leaderboardMessage);
            restorePlayerToPreDuel(player);
        });

        this.onEnd.accept(this);

        DuelManager.INSTANCE.removeDuel(this);
    }

    public void eliminatePlayer(ServerPlayer player) {
        if (this.involvesPlayer(player)) {
            Duel.spawnKillFirework(player);
            withState(player, state -> {
                state.setLives(0);
                state.setRespawnTimer(this.respawnTicks);
                state.setAwaitingRespawn(false);
                restorePlayerToPreDuel(player);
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
        this.pregameTimeTicks = PREGAME_TICKS;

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

    public void tickPregame() {
        forEachMemberOfDuel(player -> {
            if (this.pregameTimeTicks % 20 == 0) {
                TappaaUtil.playSoundToPlayer(player, SoundEvents.NOTE_BLOCK_BIT.value(), 1f, pregameTimeTicks <= 0 ? 1f : 0.5f);
            }
            TappaaUtil.setPlayerActionbarText(
                    player,
                    Component.literal(
                            String.format("Starting in: %.1f seconds", this.pregameTimeTicks / 20f)
                    )
            );
        });
    }

    public void onPlayerDied(ServerPlayer player, @Nullable ServerPlayer killer) {
        TappaaUtil.playSoundToPlayer(player, SoundEvents.WARDEN_ATTACK_IMPACT, 1, 0.8f);

        MutableComponent deathMessage = Component.empty();

        deathMessage.append(Component.literal("[" + TappaaUtil.ticksToMinsSecs(this.timerTicks) + "] ").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));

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
            player.sendSystemMessage(Component.literal("Died in [" + TappaaUtil.ticksToMinsSecs(this.timerTicks - state.getLastDeathTime()) + "] | Lives remaining: " + state.remainingLives()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            state.setRespawnTimer(this.respawnTicks);
            if (state.hasRemainingLives()) {
                state.setAwaitingRespawn(true);
            }
            state.setLastDeathTime(this.timerTicks);
        });

        checkDuelCanEnd();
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

    public boolean allInTeamAndSameTeamFromStates(List<PlayerDuelState> states) {
        Optional<GroupTeam> target = states.stream().findFirst().map(PlayerDuelState::getTeam);
        return states.stream().allMatch(state -> {
            GroupTeam groupTeam = state.getTeam();
            return target.isPresent() && groupTeam == target.get();
        });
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

    public Component resolveFinalLeaderboardComponent(int results) {
        List<ServerPlayer> players = getPlayerStateMap().stream().sorted(new DuelLeaderboardComparator(this)).toList();

        MutableComponent component = Component.empty();

        component.append("\n");

        for (int i = 0; i < results; i++) {
            if (i >= players.size()) break;

            ServerPlayer player = players.get(i);

            component.append(Component.literal((i + 1) + ") ").withStyle(ChatFormatting.YELLOW));
            component.append(TappaaUtil.playerTextComponent(player, ChatFormatting.GOLD));
            component.append(Component.literal(": ").withStyle(ChatFormatting.YELLOW));
            component.append(getStatsDisplayComponent(player, false, false));
            component.append(Component.literal("\n"));

        }

        return component;
    }

    public Component resolveFinalLeaderboardComponentTeams(int results) {

        ArrayList<GroupTeam> teams = new ArrayList<>();

        for (PlayerDuelState state : playerStateMap.values()) {
            if (state.getTeam() != null && !teams.contains(state.getTeam())) {
                teams.add(state.getTeam());
            }
        }

        List<GroupTeam> sortedTeams = teams.stream().sorted(new DuelTeamLeaderboardComparator(this)).toList();

        MutableComponent component = Component.empty();

        component.append("\n");

        for (int i = 0; i < results; i++) {
            if (i >= sortedTeams.size()) break;

            GroupTeam team = sortedTeams.get(i);

            int totalKills = 0;
            int totalDeaths = 0;
            int totalTotemPops = 0;

            for (PlayerDuelState state : playerStateMap.values()) {
                if (state.getTeam() != null && state.getTeam() == team) {
                    totalKills += state.getKills();
                    totalDeaths += state.getDeaths();
                    totalTotemPops += state.getTotemPops();
                }
            }

            component.append(Component.literal((i + 1) + ") ").withStyle(ChatFormatting.YELLOW));
            component.append(team.getComponent());
            component.append(Component.literal(": ").withStyle(ChatFormatting.YELLOW));
            component.append(getArbitraryStatsDisplayComponent(totalKills, totalDeaths, totalTotemPops));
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

        int kills = getDuelState(player).getKills();
        int deaths = getDuelState(player).getDeaths();
        int totemPops = getDuelState(player).getTotemPops();

        Component seperator = Component.literal(" | ").withStyle(ChatFormatting.YELLOW);
        MutableComponent component = getArbitraryStatsDisplayComponent(kills, deaths, totemPops);

        if (showLives) {
            int lives = getDuelState(player).remainingLives();
            component.append(seperator);
            component.append(Component.literal(String.valueOf(lives)).withStyle(ChatFormatting.AQUA));
            component.append(Component.literal(" ❤").withStyle(ChatFormatting.YELLOW));
        }

        if (showTeam) {
            PlayerDuelState state = getDuelState(player);
            if (state.getTeam() != null) {
                component.append(seperator);
                component.append(state.getTeam().getIconComponent());
            }
        }

        return component;
    }


    private record DuelLeaderboardComparator(Duel duel) implements Comparator<ServerPlayer> {

        @Override
        public int compare(ServerPlayer player1, ServerPlayer player2) {

            PlayerDuelState duelState1 = duel.getDuelState(player1);
            PlayerDuelState duelState2 = duel.getDuelState(player2);

            return compareRaw(
                    duelState1.getKills(), duelState2.getKills(),
                    duelState1.getDeaths(), duelState2.getDeaths(),
                    duelState1.getTotemPops(), duelState2.getTotemPops()
            );
        }

        private static int compareRaw(
                int kills1, int kills2,
                int deaths1, int deaths2,
                int totemPops1, int totemPops2
        ) {
            float kdr1 = (kills1 + deaths1) != 0 ? (float) (kills1 / (kills1 + deaths1)) : 0;
            float kdr2 = (kills2 + deaths2) != 0 ? (float) (kills2 / (kills2 + deaths2)) : 0;

            if (kdr1 == kdr2) { // if kdr is equal, compare totem pops

                if (totemPops1 == totemPops2) return 0;
                return totemPops1 > totemPops2 ? -1 : 1; // sort reverse order - more totems is better (we count how many this player has popped other players')
            }
            return kdr1 > kdr2 ? -1 : 1; // sort reverse order - higher kdr is better
        }
    }


    private record DuelTeamLeaderboardComparator(Duel duel) implements Comparator<GroupTeam> {

        @Override
        public int compare(GroupTeam team1, GroupTeam team2) {

            int kills1 = 0;
            int deaths1 = 0;
            int totemPops1 = 0;
            int kills2 = 0;
            int deaths2 = 0;
            int totemPops2 = 0;


            for (PlayerDuelState state : duel.playerStateMap.values()) {
                if (state.getTeam() != null) {
                    if (state.getTeam() == team1) {
                        kills1 += state.getKills();
                        deaths1 += state.getDeaths();
                        totemPops1 += state.getTotemPops();
                    }

                    if (state.getTeam() == team2) {
                        kills2 += state.getKills();
                        deaths2 += state.getDeaths();
                        totemPops2 += state.getTotemPops();
                    }
                }
            }

            return DuelLeaderboardComparator.compareRaw(
                    kills1, kills2,
                    deaths1, deaths2,
                    totemPops1, totemPops2
            );
        }
    }
}
