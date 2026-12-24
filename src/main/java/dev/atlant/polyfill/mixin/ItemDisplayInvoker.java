//? if <1.21.2 || 1.21.4 || >=1.21.11 {
package dev.atlant.polyfill.mixin;

import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.ItemDisplay.class)
public interface ItemDisplayInvoker {

    @Invoker("getItemStack")
    ItemStack polyfill$itemStack();
}
//?}
