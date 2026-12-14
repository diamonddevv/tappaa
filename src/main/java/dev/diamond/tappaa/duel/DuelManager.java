package dev.diamond.tappaa.duel;

import dev.diamond.tappaa.game.GameManager;
import dev.diamond.tappaa.group.Group;
import dev.diamond.tappaa.kit.Kit;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;

public class DuelManager {
    
    public static Optional<Duel> createDuelFromGroup(Group group, Kit kit) {
        if (!group.hasValidActiveGame()) {
            UUID uuid = UUID.randomUUID();
            Duel duel = new Duel(
                    uuid,
                    group,
                    kit
            );
            group.setGameUuid(uuid);
            GameManager.INSTANCE.addGame(uuid, duel);
            duel.start();
            return Optional.of(duel);
        }
        return Optional.empty();
    }

    @Deprecated
    public static Optional<Duel> findDuel(UUID uuid) {
        return GameManager.INSTANCE.findGame(uuid).map(game -> game instanceof Duel duel ? duel : null);
    }

    @Deprecated
    public static Optional<Duel> getDuel(ServerPlayer player) {
        return Duel.getDuelUuid(player).flatMap(DuelManager::findDuel);
    }

    @Deprecated
    public static void removeDuel(Duel duel) {
        GameManager.INSTANCE.removeGame(duel.getGameUuid());
    }


}
