package dev.atlant.polyfill.mixin;

//? if <1.21.9 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LevelRenderer.class)
public interface LevelRendererInvoker {

    @Invoker("renderEntity")
    void polyfill$renderEntity(Entity entity, double cameraX, double cameraY, double cameraZ, float partialTick,
                               PoseStack poseStack, MultiBufferSource buffers);
}
*///?}
