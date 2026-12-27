package org.gdduong.soulwake.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.gdduong.soulwake.client.RitualCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class RitualHudMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void soulwake$letterbox(GuiGraphicsExtractor gui, DeltaTracker time, CallbackInfo ci) {
        if (!RitualCamera.active()) return;
        ci.cancel();
        int height = gui.guiHeight();
        int bar = RitualCamera.barHeight(height, time.getGameTimeDeltaPartialTick(false));
        if (bar == 0) return;
        gui.fill(0, 0, gui.guiWidth(), bar, 0xff000000);
        gui.fill(0, height - bar, gui.guiWidth(), height, 0xff000000);
    }
}
