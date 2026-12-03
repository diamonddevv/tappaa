package dev.diamond.tappaa.player;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerStateTracker<T extends AbstractPlayerState> {

    private final ConcurrentHashMap<UUID, T> map;

    public PlayerStateTracker() {
        this.map = new ConcurrentHashMap<>();
    }

}
