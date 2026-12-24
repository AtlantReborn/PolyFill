//? if <1.21.2 || 1.21.4 || >=1.21.11 {
package dev.atlant.polyfill.light;

import dev.atlant.polyfill.compat.IrisCompat;
import dev.atlant.polyfill.mixin.DisplayInvoker;
import dev.atlant.polyfill.mixin.ItemDisplayInvoker;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;

public final class VehicleLightGlow {

    private VehicleLightGlow() {
    }

    public static boolean skips(Entity entity) {
        if (!(entity instanceof Display.ItemDisplay display)) {
            return false;
        }
        if ((((DisplayInvoker) display).polyfill$glowColorOverride() & 0xFFFFFF) != VehicleLightMath.SKIP_KEY
                && !VehicleLightCollector.acceptsItem(((ItemDisplayInvoker) display).polyfill$itemStack())) {
            return false;
        }
        //? if >=26.2 {
        /*return true;
        *///?} else
        return IrisCompat.shaderPackInUse();
    }
}
//?}
