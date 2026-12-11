package dev.diamond.tappaa.game;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameManager {

    private final ConcurrentHashMap<UUID, AbstractGame<?>> games;
    protected GameManager() {
        this.games = new ConcurrentHashMap<>();
    }

    public static final GameManager INSTANCE = new GameManager();


}
