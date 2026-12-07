package dev.diamond.tappaa.player;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class TemporaryPlayerProperty<T> {
    private final PlayerProperty<T> manager;
    private final ServerPlayer player;

    private T temporary;
    private final T original;

    public TemporaryPlayerProperty(PlayerProperty<T> manager, ServerPlayer player, @Nullable Function<T, @Nullable T> temporaryProvider) {
        this.manager = manager;
        this.player = player;

        this.original = manager.get(player);
        this.temporary = temporaryProvider == null ? null : temporaryProvider.apply(this.original);
    }

    private void apply(T t) {
        this.manager.applyTemporary(this.player, t);
    }

    public void applyTemporary() {
        this.apply(this.temporary);
    }

    public void setTemporary(T t) {
        this.temporary = t;
    }

    public void revert() {
        this.manager.applyReversion(this.player, this.original);
    }
}
