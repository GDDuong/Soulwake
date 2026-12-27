package org.gdduong.soulwake.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.resources.Identifier;
import org.gdduong.soulwake.Ghost;
import org.gdduong.soulwake.client.RitualCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class RitualRendererMixin {
    @Unique private static final Identifier GHOST = Identifier.fromNamespaceAndPath("soulwake", "ghost");
    @Shadow public abstract GameRenderState gameRenderState();

    @Inject(method = "extract", at = @At("TAIL"))
    private void soulwake$effects(CallbackInfo ci) {
        var state = gameRenderState();
        if (!state.shouldRenderLevel) return;
        // Hide first-person hands in this frame only. Leave the user's F1 setting alone.
        if (RitualCamera.active()) state.guiRenderState.isHudHidden = true;
        else if (Ghost.active(Minecraft.getInstance().player)) state.requestedPostEffects.add(GHOST);
    }
}
