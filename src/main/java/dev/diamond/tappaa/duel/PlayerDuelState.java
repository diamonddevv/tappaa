package dev.diamond.tappaa.duel;

import dev.diamond.tappaa.group.GroupManager;
import dev.diamond.tappaa.group.team.GroupTeam;
import dev.diamond.tappaa.group.team.TeamManager;
import dev.diamond.tappaa.player.AbstractPlayerState;
import dev.diamond.tappaa.player.Location;
import dev.diamond.tappaa.player.PlayerProperties;
import dev.diamond.tappaa.player.TemporaryPlayerProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public class PlayerDuelState extends AbstractPlayerState {
    private final Duel duel;

    private final TemporaryPlayerProperty<GameType> gamemodeTempProp;
    private final TemporaryPlayerProperty<Location> locationTempProp;
    private final TemporaryPlayerProperty<HashMap<Integer, ItemStack>> itemsTempProp;


    private int kills;
    private int deaths;
    private int totemPops;

    private GroupTeam groupTeam;
    private int lastDeathTime;
    private int respawnTimer;
    private boolean awaitingRespawn;
    private int lives;

    public PlayerDuelState(Duel duel, ServerPlayer player, TeamManager teamManager, int initialLives, ServerPlayer duelOwner) {
        super(player);

        this.duel = duel;

        this.gamemodeTempProp = new TemporaryPlayerProperty<>(PlayerProperties.GAMEMODE, player, null);
        this.locationTempProp = new TemporaryPlayerProperty<>(PlayerProperties.LOCATION, player, original -> new Location(
                duel.getKit().getSpreadDistance() <= 0 ? original.level() : duelOwner.level(),
                duel.getKit().getSpreadDistance() <= 0 ? original.pos() : findSpawnPoint(duelOwner.level(), duelOwner.position(), duel.getKit().getSpreadDistance())
        ));
        this.itemsTempProp = new TemporaryPlayerProperty<>(PlayerProperties.INVENTORY_CONTENTS, player, null);


        this.kills = 0;
        this.deaths = 0;
        this.totemPops = 0;

        this.groupTeam = teamManager.getTeam(player);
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

    public @Nullable GroupTeam getTeam() {
        return groupTeam;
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

    public TemporaryPlayerProperty<GameType> getGamemodeTempProp() {
        return gamemodeTempProp;
    }

    public TemporaryPlayerProperty<Location> getLocationTempProp() {
        return locationTempProp;
    }

    public TemporaryPlayerProperty<HashMap<Integer, ItemStack>> getItemsTempProp() {
        return itemsTempProp;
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
