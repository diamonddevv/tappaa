package dev.diamond.tappaa.player;

import dev.diamond.tappaa.TappaaUtil;
import dev.diamond.tappaa.kit.Kit;
import net.minecraft.core.BlockPos;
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
            TappaaUtil.makeSureChunkAtPointAreGenerated(property.level(), new BlockPos((int) property.pos().x, (int) property.pos().y, (int) property.pos().z));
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

    public static final PlayerProperty<HashMap<Integer, ItemStack>> INVENTORY_CONTENTS = new PlayerProperty<>() {
        @Override
        public HashMap<Integer, ItemStack> get(ServerPlayer player) {
            return Kit.getPlayerInventoryCopied(player);
        }

        @Override
        public void apply(ServerPlayer player, HashMap<Integer, ItemStack> property) {
            Kit.clearPlayerInventory(player, false);
            Kit.setPlayerInventory(player, property);
        }
    };

}
