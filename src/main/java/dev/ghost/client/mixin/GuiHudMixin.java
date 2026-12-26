package dev.ghost.client.mixin;

import dev.ghost.client.GhostVisuals;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void ghostclient$rainbowHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        GhostVisuals.renderRainbowHud(graphics);
    }
}
