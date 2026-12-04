package dev.diamond.tappaa.player;

import dev.diamond.tappaa.TappaaUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class PlayerProperties {

    public static final PlayerProperty<Location> LOCATION = new PlayerProperty<>() {
        @Override
        public Location get(ServerPlayer player) {
            return new Location(player.level(), player.position());
        }

        @Override
        public void apply(ServerPlayer player, Location property) {
            TappaaUtil.teleportPlayer(player, property.level(), property.pos());
        }
    };

    public static final PlayerProperty<GameType> GAMEMODE = new PlayerProperty<>() {
        @Override
        public GameType get(ServerPlayer player) {
            return player.gameMode();
        }

        @Override
        public void apply(ServerPlayer player, GameType property) {
            player.setGameMode(property);
        }
    };

}
