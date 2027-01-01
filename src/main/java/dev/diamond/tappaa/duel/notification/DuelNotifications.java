package dev.diamond.tappaa.duel.notification;

import com.mojang.serialization.Codec;
import dev.diamond.tappaa.Tappaa;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.web.WebServerManager;
import dev.diamond.tappaa.web.sse.SSEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class DuelNotifications implements SSEvent<DuelNotification> {

    private static final DuelNotifications INSTANCE = new DuelNotifications();

    @Override
    public Identifier getId() {
        return Tappaa.id("duel_notification");
    }

    @Override
    public Codec<DuelNotification> getCodec() {
        return DuelNotificationUtil.CODEC;
    }

    public static void onPlayerDies(ServerPlayer playerThatDied, int ticks, Optional<ServerPlayer> killer) {
        PlayerDiedNotification notif = new PlayerDiedNotification(playerThatDied.getUUID(), ticks, killer.map(ServerPlayer::getUUID));
        WebServerManager.INSTANCE.sendEvent(INSTANCE, notif);
    }

    public static void onPlayerUsesTotem(ServerPlayer player, int ticks) {
        PlayerUsedTotemNotification notif = new PlayerUsedTotemNotification(player.getUUID(), ticks);
        WebServerManager.INSTANCE.sendEvent(INSTANCE, notif);
    }

    public static void onPlayerEliminated(ServerPlayer player, int ticks) {
        PlayerEliminatedNotification notif = new PlayerEliminatedNotification(player.getUUID(), ticks);
        WebServerManager.INSTANCE.sendEvent(INSTANCE, notif);
    }

    public static void onTeamEliminated(GroupTeam team, int ticks) {
        TeamEliminatedNotification notif = new TeamEliminatedNotification(team.getIdentifier(), ticks);
        WebServerManager.INSTANCE.sendEvent(INSTANCE, notif);
    }
}
