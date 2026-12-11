package dev.diamond.tappaa.mixin;

import dev.diamond.tappaa.duel.Duel;
import dev.diamond.tappaa.duel.DuelManager;
import dev.diamond.tappaa.kit.Kit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.UUID;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity {
    @Shadow
    public abstract @Nullable Entity getOwner();

    @Shadow
    public abstract ItemStack getItem();

    public ItemEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void tappaa$preventItemPickup(Player player, CallbackInfo ci) {
        if (!this.level().isClientSide()) {
            if (player instanceof ServerPlayer serverPlayer) {
                Optional<Duel> playerDuel = DuelManager.INSTANCE.getDuel(serverPlayer);

                ItemStack stack = getItem();
                Optional<UUID> itemDuelUuid = Kit.getDuelUuidOfStack(stack);

                if (itemDuelUuid.isPresent()) { // only check if the item is/was associated with a duel
                    Entity owner = getOwner();

                    // players in a duel can only pick up their OWN items
                    // (or items with no owner - mined blocks..)

                    if (owner == null) return; // the item has no owner, its fine
                    if (owner.getUUID() == player.getUUID()                     // owner is this player trying to pick the item up
                            && playerDuel.isPresent()                           // player is in a duel
                            && itemDuelUuid.get().equals(playerDuel.get().getGameUuid()) // player's duel matches the item's duel
                    ) return;

                    // if neither of the above cases passed, the player cant pick the item up.
                    ci.cancel();
                }
            }
        }
    }


}
