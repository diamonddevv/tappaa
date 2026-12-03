package dev.diamond.tappaa.player;

import dev.diamond.tappaa.duel.Duel;
import dev.diamond.tappaa.duel.Kit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.util.HashMap;
import java.util.Map;

public class PlayerProperties {

    public static final PlayerProperty<Location> LOCATION = new PlayerProperty<>() {
        @Override
        public Location get(ServerPlayer player) {
            return new Location(player.level(), player.position());
        }

        @Override
        public void apply(ServerPlayer player, Location property) {
            Duel.teleport(player, property.level(), property.pos());
        }
    };

    public static final PlayerProperty<Map<Integer, ItemStack>> INVENTORY = new PlayerProperty<>() {

        @Override
        public Map<Integer, ItemStack> get(ServerPlayer player) {
            return Kit.getPlayerInventoryCopied(player);
        }

        @Override
        public void apply(ServerPlayer player, Map<Integer, ItemStack> property) {
            Kit.setPlayerInventory(player, new HashMap<>(property), true);
        }

        @Override
        public void applyReversion(ServerPlayer player, Map<Integer, ItemStack> property) {
            Kit.setPlayerInventory(player, new HashMap<>(property), false);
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
