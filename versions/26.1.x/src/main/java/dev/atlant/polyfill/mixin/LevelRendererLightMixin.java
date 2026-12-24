package dev.atlant.polyfill.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.atlant.polyfill.light.VehicleLightPass;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererLightMixin {

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void polyfill$captureWorldModelView(GraphicsResourceAllocator allocator, DeltaTracker deltaTracker,
                                                boolean renderOutline, CameraRenderState cameraState,
                                                Matrix4fc modelView, GpuBufferSlice terrainFog, Vector4f fogColor,
                                                boolean shouldRenderSky, ChunkSectionsToRender chunkSectionsToRender,
                                                CallbackInfo ci) {
        VehicleLightPass.captureModelView(modelView);
    }
}
