//? if <1.21.2 || 1.21.4 || >=1.21.11 {
package dev.atlant.polyfill.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.atlant.polyfill.light.VehicleLightGlow;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class MinecraftGlowMixin {

    @ModifyReturnValue(method = "shouldEntityAppearGlowing", at = @At("RETURN"), require = 0)
    private boolean polyfill$filterGlow(boolean glowing, Entity entity) {
        return glowing && !VehicleLightGlow.skips(entity);
    }
}
//?}
