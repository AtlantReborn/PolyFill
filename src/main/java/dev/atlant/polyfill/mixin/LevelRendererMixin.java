package dev.atlant.polyfill.mixin;

//? if <1.21.9
//import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//? if >=1.21.6 && <26.1
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.atlant.polyfill.render.ServerUiPass;
import net.minecraft.client.renderer.LevelRenderer;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.LevelRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
*///?}
//? if >=1.21.6 && <26.1
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.6 {
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    //? if >=1.21.6 && <26.1 {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void polyfill$rememberProjection(CallbackInfo ci,
                                             @Local(argsOnly = true, ordinal = 1) Matrix4f projection) {
        ServerUiPass.rememberProjection(projection);
    }
    //?}

    //? if >=1.21.9 {
    @Inject(method = "submitEntities", at = @At("HEAD"))
    private void polyfill$captureServerUi(PoseStack poseStack, LevelRenderState level, SubmitNodeCollector nodes,
                                          CallbackInfo ci) {
        ServerUiPass.capture(level);
    }
    //?} elif >=1.21.2 {
    /*@WrapWithCondition(method = "renderEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private boolean polyfill$captureServerUi(LevelRenderer self, Entity entity, double x, double y, double z,
                                             float partialTick, PoseStack poseStack, MultiBufferSource buffers) {
        return !ServerUiPass.capture(entity, x, y, z, partialTick);
    }
    *///?} else {
    /*@WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private boolean polyfill$captureServerUi(LevelRenderer self, Entity entity, double x, double y, double z,
                                             float partialTick, PoseStack poseStack, MultiBufferSource buffers) {
        return !ServerUiPass.capture(entity, x, y, z, partialTick);
    }
    *///?}
}
