package dev.atlant.polyfill.render;

//? if >=1.21.6
import com.mojang.blaze3d.buffers.GpuBufferSlice;
//? if >=1.21.2
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.atlant.polyfill.compat.IrisCompat;
//? if <1.21.9
//import dev.atlant.polyfill.mixin.LevelRendererInvoker;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/*import net.minecraft.client.renderer.ProjectionMatrixBuffer;
*///?} elif >=1.21.6 {
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
//?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
*///?}
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public final class ServerUiPass {

    //? if >=1.21.9 {
    private static final List<EntityRenderState> CAPTURED = new ArrayList<>();
    private static CameraRenderState camera;
    //?} else {
    /*private static final List<Captured> CAPTURED = new ArrayList<>();
    private static double cameraX;
    private static double cameraY;
    private static double cameraZ;

    private record Captured(Entity entity, float partialTick) {
    }
    *///?}

    private static final Matrix4f VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();

    private ServerUiPass() {
    }

    private static void splitMatrices(Matrix4fc projection, Matrix4fc modelView, Matrix4fc rotation) {
        VIEW.set(rotation);
        PROJECTION.set(projection).mul(modelView).mul(new Matrix4f(rotation).invert());
    }

    //? if >=1.21.6 && <26.1 {
    private static final Matrix4f WORLD_PROJECTION = new Matrix4f();

    public static void rememberProjection(Matrix4fc projection) {
        WORLD_PROJECTION.set(projection);
    }
    //?}

    //? if >=1.21.9 {
    public static void capture(LevelRenderState level) {
        CAPTURED.clear();
        if (!IrisCompat.shaderPackInUse()) {
            return;
        }
        level.entityRenderStates.removeIf(state -> ServerUi.matches(state) && CAPTURED.add(state));
        camera = level.cameraRenderState;
        //? if >=26.1 {
        /*Matrix4fc projection = camera.projectionMatrix;
        *///?} else {
        Matrix4fc projection = WORLD_PROJECTION;
        //?}
        splitMatrices(projection, RenderSystem.getModelViewStack(),
                new Matrix4f().rotation(camera.orientation.conjugate(new Quaternionf())));
    }

    private static void render(Minecraft client) {
        SubmitNodeCollector nodes = client.gameRenderer.getSubmitNodeStorage();
        PoseStack poseStack = new PoseStack();
        for (EntityRenderState state : CAPTURED) {
            state.outlineColor = 0;
            client.getEntityRenderDispatcher().submit(state, camera,
                    state.x - camera.pos.x(), state.y - camera.pos.y(), state.z - camera.pos.z(), poseStack, nodes);
        }
        client.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
        client.renderBuffers().bufferSource().endBatch();
    }
    //?} else {
    /*public static boolean capture(Entity entity, double x, double y, double z, float partialTick) {
        if (!ServerUi.matches(entity, partialTick) || !IrisCompat.shaderPackInUse()) {
            return false;
        }
        CAPTURED.add(new Captured(entity, partialTick));
        cameraX = x;
        cameraY = y;
        cameraZ = z;
        splitMatrices(worldProjection(), RenderSystem.getModelViewStack(), new Matrix4f().rotation(
                Minecraft.getInstance().gameRenderer.getMainCamera().rotation().conjugate(new Quaternionf())));
        return true;
    }

    private static void render(Minecraft client) {
        PoseStack poseStack = new PoseStack();
        MultiBufferSource.BufferSource buffers = client.renderBuffers().bufferSource();
        for (Captured captured : CAPTURED) {
            ((LevelRendererInvoker) client.levelRenderer).polyfill$renderEntity(captured.entity(),
                    cameraX, cameraY, cameraZ, captured.partialTick(), poseStack, buffers);
        }
        buffers.endBatch();
    }
    *///?}

    //? if >=1.21.6 {
    //? if >=26.1 {
    /*public static void draw(ProjectionMatrixBuffer projection, GpuBufferSlice worldFog) {
    *///?} else {
    public static void draw(PerspectiveProjectionMatrixBuffer projection, GpuBufferSlice worldFog) {
    //?}
        if (CAPTURED.isEmpty()) {
            return;
        }
        GpuBufferSlice fog = RenderSystem.getShaderFog();
        RenderSystem.setShaderFog(worldFog);
        RenderSystem.setProjectionMatrix(projection.getBuffer(PROJECTION), ProjectionType.PERSPECTIVE);
        RenderSystem.getModelViewStack().pushMatrix().set(VIEW);
        render(Minecraft.getInstance());
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.setShaderFog(fog);
        CAPTURED.clear();
    }
    //?} else {
    /*public static void draw() {
        if (CAPTURED.isEmpty()) {
            return;
        }
        enableDepthWrite();
        RenderSystem.backupProjectionMatrix();
        setProjection();
        RenderSystem.getModelViewStack().pushMatrix().set(VIEW);
        applyModelView();
        render(Minecraft.getInstance());
        RenderSystem.getModelViewStack().popMatrix();
        applyModelView();
        RenderSystem.restoreProjectionMatrix();
        CAPTURED.clear();
    }
    *///?}

    //? if >=1.21.6 && <1.21.9 {
    /*private static Matrix4fc worldProjection() {
        return WORLD_PROJECTION;
    }
    *///?} elif <1.21.6 {
    /*private static Matrix4fc worldProjection() {
        return RenderSystem.getProjectionMatrix();
    }
    *///?}

    //? if >=1.21.5 && <1.21.6 {
    /*private static void enableDepthWrite() {
    }
    *///?} elif <1.21.5 {
    /*private static void enableDepthWrite() {
        RenderSystem.depthMask(true);
    }
    *///?}

    //? if >=1.21.2 && <1.21.6 {
    /*private static void setProjection() {
        RenderSystem.setProjectionMatrix(PROJECTION, ProjectionType.PERSPECTIVE);
    }

    private static void applyModelView() {
    }
    *///?} elif <1.21.2 {
    /*private static void setProjection() {
        RenderSystem.setProjectionMatrix(PROJECTION, com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
    }

    private static void applyModelView() {
        RenderSystem.applyModelViewMatrix();
    }
    *///?}
}
