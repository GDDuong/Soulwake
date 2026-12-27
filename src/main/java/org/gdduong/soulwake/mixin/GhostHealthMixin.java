package org.gdduong.soulwake.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.gdduong.soulwake.Ghost;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class GhostHealthMixin {
    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void soulwake$preventHealing(float amount, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && Ghost.active(player)) ci.cancel();
    }

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void soulwake$rejectBoosts(MobEffectInstance effect, CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof ServerPlayer player && Ghost.active(player)
                && (effect.is(MobEffects.HEALTH_BOOST) || effect.is(MobEffects.REGENERATION)
                || effect.is(MobEffects.ABSORPTION) || effect.is(MobEffects.INSTANT_HEALTH))) {
            result.setReturnValue(false);
        }
    }
}
