package dev.atlant.polyfill.render;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
//?} else {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
*///?}
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import org.jetbrains.annotations.Nullable;

public final class ServerUi {

    private static final float LOW_Y = -4500.0f;
    private static final float HIGH_Y = 512.0f;

    private static final int LEVEL_A = brightness(2, 1);
    private static final int LEVEL_B = brightness(15, 1);

    private static final byte KEY_A = (byte) (61 << 2 | 2);
    private static final byte KEY_B = (byte) (61 << 2);

    private static final float ANGLE = 36000.0f;
    private static final float ANGLE_RANGE = 4000.0f;

    private ServerUi() {
    }

    public static boolean keepOverlay() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && Math.abs(player.getYRot() - ANGLE) < ANGLE_RANGE;
    }

    //? if >=1.21.9 {
    static boolean matches(EntityRenderState state) {
        if (state instanceof DisplayEntityRenderState display) {
            return display.renderState != null && matches(display.renderState, display.interpolationProgress,
                    display instanceof TextDisplayEntityRenderState, display instanceof ItemDisplayEntityRenderState);
        }
        return state instanceof ItemFrameRenderState frame && frame.isInvisible && frame.mapId != null
                && matchesMap(Minecraft.getInstance().level.getMapData(frame.mapId));
    }
    //?} else {
    /*static boolean matches(Entity entity, float partialTick) {
        if (entity instanceof Display display) {
            return display.renderState() != null
                    && matches(display.renderState(), display.calculateInterpolationProgress(partialTick),
                    display instanceof Display.TextDisplay, display instanceof Display.ItemDisplay);
        }
        return entity instanceof ItemFrame frame && frame.isInvisible() && frame.getFramedMapId(frame.getItem()) != null
                && matchesMap(Minecraft.getInstance().level.getMapData(frame.getFramedMapId(frame.getItem())));
    }
    *///?}

    private static boolean matches(Display.RenderState state, float progress, boolean text, boolean item) {
        if (!text && !item) {
            return false;
        }
        Transformation transformation = state.transformation().get(progress);
        float y = transformation.getTranslation().y();
        if (y < LOW_Y) {
            return true;
        }
        return text
                ? state.brightnessOverride() == LEVEL_A
                        || state.brightnessOverride() == LEVEL_B
                : y > HIGH_Y;
    }

    private static boolean matchesMap(@Nullable MapItemSavedData map) {
        return map != null && (map.colors[0] == KEY_A || map.colors[0] == KEY_B);
    }

    private static int brightness(int block, int sky) {
        return block << 4 | sky << 20;
    }
}
