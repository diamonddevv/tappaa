package dev.diamond.tappaa.player;

import net.minecraft.server.level.ServerPlayer;

public interface PlayerProperty<T> {

    /**
     *
     * Reads what the player currently has for this property.
     * For example, a "health" property would read the players current health at the time this function is called.
     *
     * @param player the player to fetch the property from.
     * @return the value of the property.
     */
    T get(ServerPlayer player);

    /**
     * Writes a value to this property for this player.
     * For example, a "health" property in a duel would probably set this to full health.
     *
     * @param player the player to set the property of
     * @param property the value to set it to.
     */
    void applyTemporary(ServerPlayer player, T property);

    /**
     * Writes a value to this property for this player, specifically for the sake of reversion.
     * This function is used when resetting back to some original state,
     * in the case of a duel, this would be to what the property was BEFORE the duel started.
     * Default implementation copies the behavior of <code>applyTemporary</code>.
     *
     * @see PlayerProperty#applyTemporary(ServerPlayer, Object)
     * @param player the player to set the property of
     * @param property the value to set it to.
     */
    default void applyReversion(ServerPlayer player, T property) {
        applyTemporary(player, property);
    }
}
