package dev.diamond.tappaa.duel;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;

public class PlayerDuelState {
    private final Duel duel;
    private final ServerPlayer player;

    private final GameType preDuelGamemode;

    private final ServerLevel preDuelLevel;
    private final Vec3 preDuelPosition;

    private final ServerLevel duelLevel;
    private final Vec3 duelSpawn;

    private final HashMap<Integer, ItemStack> preDuelItems;

    private int kills;
    private int deaths;
    private int totemPops;

    private int lastDeathTime;
    private int respawnTimer;
    private boolean awaitingRespawn;
    private int lives;

    public PlayerDuelState(Duel duel, ServerPlayer player, int initialLives, ServerPlayer duelOwner) {
        this.duel = duel;
        this.player = player;

        this.preDuelGamemode = player.gameMode();

        this.preDuelLevel = player.level();
        this.preDuelPosition = player.position();

        this.duelLevel = duel.getKit().getSpreadDistance() == -1 ? preDuelLevel : duelOwner.level();
        this.duelSpawn = duel.getKit().getSpreadDistance() == -1 ? preDuelPosition : findSpawnPoint(duelOwner.level(), duelOwner.position(), duel.getKit().getSpreadDistance());

        this.preDuelItems = Kit.copyPlayerInventory(player);

        this.kills = 0;
        this.deaths = 0;
        this.totemPops = 0;

        this.respawnTimer = 0;
        this.lastDeathTime = 0;
        this.awaitingRespawn = false;
        this.lives = initialLives;
    }

    public void incrementKills() {
        this.kills++;
    }

    public void incrementTotemPops() {
        this.totemPops++;
    }

    public int getKills() {
        return this.kills;
    }

    public int getDeaths() {
        return this.deaths;
    }

    public int getTotemPops() {
        return this.totemPops;
    }

    public void reduceLives() {
        this.lives -= 1;
        this.deaths += 1;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public boolean hasRemainingLives() {
        return this.lives > 0;
    }

    public int remainingLives() {
        return this.lives;
    }

    public void setRespawnTimer(int ticks) {
        this.respawnTimer = ticks;
    }

    public int remainingRespawnTicks() {
        return this.respawnTimer;
    }

    public void decrementRespawnTimer() {
        this.respawnTimer--;
    }

    public int getLastDeathTime() {
        return this.lastDeathTime;
    }

    public void setLastDeathTime(int ticks) {
        this.lastDeathTime = ticks;
    }

    public boolean isAwaitingRespawn() {
        return awaitingRespawn;
    }

    public void setAwaitingRespawn(boolean state) {
        awaitingRespawn = state;
    }

    public GameType getPreDuelGamemode() {
        return preDuelGamemode;
    }

    public Vec3 getPreDuelPosition() {
        return preDuelPosition;
    }

    public Vec3 getDuelSpawnPosition() {
        return duelSpawn;
    }

    public ServerLevel getPreDuelLevel() {
        return preDuelLevel;
    }

    public ServerLevel getDuelLevel() {
        return duelLevel;
    }

    public HashMap<Integer, ItemStack> getPreDuelItems() {
        return preDuelItems;
    }



    private Vec3 findSpawnPoint(ServerLevel level, Vec3 origin, int spreadDistance) {
        // this might not be the most efficient approach..


        for (int i = 0; i < (spreadDistance * spreadDistance); i++) { // check (optimally) 1/pi blocks

            float xOffset = (level.getRandom().nextFloat() * 2 - 1) * spreadDistance;
            float yOffset = (level.getRandom().nextFloat() * 2 - 1) * 12; // check so many blocks up or down
            float zOffset = (level.getRandom().nextFloat() * 2 - 1) * spreadDistance;


            Vec3 candidate = origin.add(xOffset, yOffset, zOffset);
            BlockPos block = new BlockPos((int) candidate.x, (int) candidate.y, (int) candidate.z);

            if (level.getBlockState(block).isSolid()
                    && level.getBlockState(block.above()).isAir()
                    && level.getBlockState(block.above(2)).isAir()) {
                return new Vec3(block.getX() + 0.5f, block.getY() + 1, block.getZ() + 0.5f);
            }

        }
        return origin; // if nowhere is suitable, just use the origin..
    }
}
