package org.gdduong.soulwake.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.gdduong.soulwake.client.RitualCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class RitualCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void soulwake$frameRitual(float partial, CallbackInfo ci) {
        var shot = RitualCamera.sample(partial);
        if (shot == null) return;
        detached = true;
        setPosition(shot.position());
        setRotation(shot.yaw(), shot.pitch());
    }
}
