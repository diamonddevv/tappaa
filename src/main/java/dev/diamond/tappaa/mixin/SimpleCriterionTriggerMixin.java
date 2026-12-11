package dev.diamond.tappaa.mixin;

import dev.diamond.tappaa.duel.DuelManager;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(SimpleCriterionTrigger.class)
public class SimpleCriterionTriggerMixin<T extends SimpleCriterionTrigger.SimpleInstance> {
    @Inject(method = "trigger", at = @At("HEAD"), cancellable = true)
    private static <T extends SimpleCriterionTrigger.SimpleInstance> void tappaa$suppressAdvancementsToDuelingPlayer(ServerPlayer player, Predicate<T> matcher, CallbackInfo ci) {
        if (DuelManager.getDuel(player).isPresent()) {
            ci.cancel();
        }
    }
}
