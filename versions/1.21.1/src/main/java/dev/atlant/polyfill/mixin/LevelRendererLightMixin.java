package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.light.VehicleLightPass;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererLightMixin {

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void polyfill$captureWorldMatrices(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera,
                                               GameRenderer gameRenderer, LightTexture lightTexture,
                                               Matrix4f modelView, Matrix4f projection, CallbackInfo ci) {
        VehicleLightPass.captureMatrices(modelView, projection);
    }
}
