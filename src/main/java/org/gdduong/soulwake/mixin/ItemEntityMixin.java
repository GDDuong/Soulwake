package org.gdduong.soulwake.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.gdduong.soulwake.HeadRecovery;
import org.gdduong.soulwake.Soulwake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
abstract class ItemEntityMixin extends Entity {
    protected ItemEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void soulwake$protectHead(ServerLevel level, DamageSource source, float amount,
                                      CallbackInfoReturnable<Boolean> result) {
        if (Soulwake.isDeathHead(((ItemEntity) (Object) this).getItem())) {
            result.setReturnValue(false);
        }
    }

    // Vanilla discards entities below the world without calling hurtServer.
    @Override
    protected void onBelowWorld() {
        ItemEntity item = (ItemEntity) (Object) this;
        if (!Soulwake.isDeathHead(item.getItem())) {
            super.onBelowWorld();
        } else if (level() instanceof ServerLevel serverLevel) {
            HeadRecovery.recover(item, serverLevel);
        }
    }
}
