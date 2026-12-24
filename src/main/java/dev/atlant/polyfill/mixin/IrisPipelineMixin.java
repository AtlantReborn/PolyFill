package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.render.ServerUi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.IrisRenderingPipeline", remap = false)
public abstract class IrisPipelineMixin {

    @Inject(method = "shouldRenderUnderwaterOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void polyfill$keepOverlay(CallbackInfoReturnable<Boolean> cir) {
        if (ServerUi.keepOverlay()) {
            cir.setReturnValue(true);
        }
    }
}
