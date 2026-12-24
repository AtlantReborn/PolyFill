package dev.atlant.polyfill.light;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

import static dev.atlant.polyfill.light.VehicleLightMath.STRIDE;

final class VehicleLightCollector {

    static final double MAX_DISTANCE = 192.0;
    private static final int MAX_CANDIDATES = 256;
    private static final float DEG = (float) (Math.PI / 180.0);

    private final float[] candidates = new float[MAX_CANDIDATES * STRIDE];
    private final float[] distances = new float[MAX_CANDIDATES];
    private final Integer[] order = new Integer[MAX_CANDIDATES];
    private final Quaternionf orientation = new Quaternionf();
    private final Vector3f center = new Vector3f();
    private final Vector3f xEnd = new Vector3f();
    private final Vector3f yEnd = new Vector3f();
    private final Vector3f zEnd = new Vector3f();
    private final float[] light = new float[STRIDE];

    int collect(Minecraft minecraft, DeltaTracker deltaTracker, FrustumIntersection frustum, float[] out) {
        ClientLevel level = minecraft.level;
        if (level == null) {
            return 0;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 cameraPosition = camera.getPosition();
        double camX = cameraPosition.x;
        double camY = cameraPosition.y;
        double camZ = cameraPosition.z;
        double maxDistanceSqr = MAX_DISTANCE * MAX_DISTANCE;

        int count = 0;
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof Display.ItemDisplay display) || !display.isCurrentlyGlowing()) {
                continue;
            }
            Display.RenderState renderState = display.renderState();
            if (renderState == null || !VehicleLightMath.accepts(renderState.glowColorOverride())) {
                continue;
            }
            Display.ItemDisplay.ItemRenderState item = display.itemRenderState();
            if (item == null || !acceptsItem(item.itemStack())) {
                continue;
            }

            float partialTick = deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(display));
            boolean fresh = display.tickCount == 0;
            double relX = (fresh ? display.getX() : Mth.lerp(partialTick, display.xOld, display.getX())) - camX;
            double relY = (fresh ? display.getY() : Mth.lerp(partialTick, display.yOld, display.getY())) - camY;
            double relZ = (fresh ? display.getZ() : Mth.lerp(partialTick, display.zOld, display.getZ())) - camZ;
            if (relX * relX + relY * relY + relZ * relZ > maxDistanceSqr) {
                continue;
            }

            float progress = display.calculateInterpolationProgress(partialTick);
            Matrix4fc matrix = renderState.transformation().get(progress).getMatrix();
            orient(renderState.billboardConstraints(), display, partialTick, camera);
            toCameraRelative(matrix, VehicleLightMath.P0, relX, relY, relZ, center);
            toCameraRelative(matrix, VehicleLightMath.P1, relX, relY, relZ, xEnd);
            toCameraRelative(matrix, VehicleLightMath.P2, relX, relY, relZ, yEnd);
            toCameraRelative(matrix, VehicleLightMath.P3, relX, relY, relZ, zEnd);

            if (!VehicleLightMath.unpack(renderState.glowColorOverride(), center, xEnd, yEnd, zEnd, light, 0)) {
                continue;
            }
            float radius = VehicleLightMath.radius(light, 0);
            if (!frustum.testSphere(center.x, center.y, center.z, radius)) {
                continue;
            }
            count = offer(count, center.length());
        }

        int kept = Math.min(count, VehicleLightMath.MAX_LIGHTS);
        if (count > kept) {
            for (int i = 0; i < count; i++) {
                order[i] = i;
            }
            java.util.Arrays.sort(order, 0, count, (a, b) -> Float.compare(distances[a], distances[b]));
            for (int i = 0; i < kept; i++) {
                System.arraycopy(candidates, order[i] * STRIDE, out, i * STRIDE, STRIDE);
            }
        } else {
            System.arraycopy(candidates, 0, out, 0, count * STRIDE);
        }
        return kept;
    }

    private int offer(int count, float distance) {
        int slot = count;
        if (count == MAX_CANDIDATES) {
            slot = 0;
            for (int i = 1; i < count; i++) {
                if (distances[i] > distances[slot]) {
                    slot = i;
                }
            }
            if (distances[slot] <= distance) {
                return count;
            }
        } else {
            count++;
        }
        System.arraycopy(light, 0, candidates, slot * STRIDE, STRIDE);
        distances[slot] = distance;
        return count;
    }

    static boolean acceptsItem(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.LEATHER_BOOTS)) {
            return false;
        }
        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (data == null) {
            return false;
        }
        List<Float> floats = data.floats();
        return !floats.isEmpty() && floats.get(0) == VehicleLightMath.ITEM_KEY;
    }

    private void orient(Display.BillboardConstraints billboard, Display display, float partialTick, Camera camera) {
        float entityYRot = display.getYRot(partialTick);
        float entityXRot = display.getXRot(partialTick);
        switch (billboard) {
            case FIXED -> orientation.rotationYXZ(-DEG * entityYRot, DEG * entityXRot, 0.0f);
            case HORIZONTAL -> orientation.rotationYXZ(-DEG * entityYRot, DEG * -camera.getXRot(), 0.0f);
            case VERTICAL -> orientation.rotationYXZ(-DEG * (camera.getYRot() - 180.0f), DEG * entityXRot, 0.0f);
            case CENTER -> orientation.rotationYXZ(-DEG * (camera.getYRot() - 180.0f), DEG * -camera.getXRot(), 0.0f);
        }
    }

    private void toCameraRelative(Matrix4fc matrix, float[] point, double relX, double relY, double relZ,
                                  Vector3f dest) {
        matrix.transformPosition(point[0], point[1], point[2], dest);
        orientation.transform(dest);
        dest.add((float) relX, (float) relY, (float) relZ);
    }
}
