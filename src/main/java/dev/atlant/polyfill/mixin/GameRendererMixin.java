package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.render.ServerUiPass;
import net.minecraft.client.renderer.GameRenderer;
//? if >=26.1 {
/*import net.minecraft.client.renderer.ProjectionMatrixBuffer;
*///?} elif >=1.21.6 {
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
//?}
//? if >=1.21.6
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.6 {
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?}
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GameRenderer.class, priority = 1600)
public abstract class GameRendererMixin {

    //? if >=1.21.6 {
    @Shadow
    @Final
    private FogRenderer fogRenderer;
    //?}
    //? if >=26.1 {
    /*@Shadow
    @Final
    private ProjectionMatrixBuffer levelProjectionMatrixBuffer;
    *///?} elif >=1.21.6 {
    @Shadow
    @Final
    private PerspectiveProjectionMatrixBuffer levelProjectionMatrixBuffer;
    //?}

    //? if >=26.1 {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZLnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;)V"))
    private void polyfill$drawServerUi(CallbackInfo ci) {
        ServerUiPass.draw(this.levelProjectionMatrixBuffer, this.fogRenderer.getBuffer(FogRenderer.FogMode.WORLD));
    }
    *///?} elif >=1.21.9 {
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"))
    private void polyfill$drawServerUi(CallbackInfo ci) {
        ServerUiPass.draw(this.levelProjectionMatrixBuffer, this.fogRenderer.getBuffer(FogRenderer.FogMode.WORLD));
    }
    //?} elif >=1.21.6 {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"))
    private void polyfill$drawServerUi(CallbackInfo ci) {
        ServerUiPass.draw(this.levelProjectionMatrixBuffer, this.fogRenderer.getBuffer(FogRenderer.FogMode.WORLD));
    }
    *///?} elif >=1.21.4 {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"))
    private void polyfill$drawServerUi(CallbackInfo ci) {
        ServerUiPass.draw();
    }
    *///?} elif >=1.21.2 {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"))
    private void polyfill$drawServerUi(CallbackInfo ci) {
        ServerUiPass.draw();
    }
    *///?} else {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"))
    private void polyfill$drawServerUi(CallbackInfo ci) {
        ServerUiPass.draw();
    }
    *///?}
}
