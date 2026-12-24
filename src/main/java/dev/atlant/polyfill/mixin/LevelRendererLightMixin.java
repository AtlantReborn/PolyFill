//? if >=1.21.11 && <26.1 {
package dev.atlant.polyfill.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.atlant.polyfill.light.VehicleLightPass;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererLightMixin {

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void polyfill$captureWorldMatrices(GraphicsResourceAllocator allocator, DeltaTracker deltaTracker,
                                               boolean renderBlockOutline, Camera camera, Matrix4f modelView,
                                               Matrix4f projection, Matrix4f cullingProjection,
                                               GpuBufferSlice fogBuffer, Vector4f fogColor, boolean renderSky,
                                               CallbackInfo ci) {
        VehicleLightPass.captureMatrices(modelView, projection);
    }
}
//?}
