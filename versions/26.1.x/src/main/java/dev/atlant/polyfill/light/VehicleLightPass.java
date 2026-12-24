package dev.atlant.polyfill.light;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.compat.IrisCompat;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.Optional;
import java.util.OptionalInt;

import static dev.atlant.polyfill.light.VehicleLightMath.STRIDE;
import static dev.atlant.polyfill.light.VehicleLightMath.MAX_LIGHTS;

public final class VehicleLightPass {

    private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(PolyfillMod.MOD_ID, "pipeline/vehicle_lights"))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Identifier.fromNamespaceAndPath(PolyfillMod.MOD_ID, "core/vehicle_lights"))
            .withSampler("SceneSampler")
            .withSampler("DepthSampler")
            .withUniform("Data", UniformType.UNIFORM_BUFFER)
            .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_COLOR))
            .build();

    private static final int UBO_SIZE = 4 * 64 + 16 + MAX_LIGHTS * STRIDE * 4;

    private static final Matrix4f MODEL_VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Matrix4f INVERSE_PROJECTION = new Matrix4f();
    private static final Matrix4f INVERSE_MODEL_VIEW = new Matrix4f();
    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
    private static final FrustumIntersection FRUSTUM = new FrustumIntersection();
    private static final VehicleLightCollector COLLECTOR = new VehicleLightCollector();
    private static final float[] LIGHTS = new float[MAX_LIGHTS * STRIDE];

    private static boolean capturedProjection;
    private static boolean capturedModelView;
    private static boolean disabled;
    private static boolean warnedCopySource;
    private static boolean warnedShader;

    private static MappableRingBuffer uniforms;
    private static GpuTexture scene;
    private static GpuTextureView sceneView;

    private VehicleLightPass() {
    }

    public static void captureProjection(Matrix4fc projection) {
        PROJECTION.set(projection);
        capturedProjection = true;
    }

    public static void captureModelView(Matrix4fc modelView) {
        MODEL_VIEW.set(modelView);
        capturedModelView = true;
    }

    public static void render(DeltaTracker deltaTracker) {
        boolean ready = capturedProjection && capturedModelView;
        capturedProjection = false;
        capturedModelView = false;
        if (!ready || disabled || !IrisCompat.shaderPackInUse()) {
            return;
        }
        try {
            renderUnchecked(deltaTracker);
        } catch (Throwable error) {
            disabled = true;
            PolyfillMod.logger().error("Проход света машин упал — выключен до перезапуска клиента", error);
        }
    }

    private static void renderUnchecked(DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        FRUSTUM.set(VIEW_PROJECTION.set(PROJECTION).mul(MODEL_VIEW));
        int count = COLLECTOR.collect(minecraft, deltaTracker, FRUSTUM, LIGHTS);
        if (count == 0) {
            return;
        }

        RenderTarget target = minecraft.getMainRenderTarget();
        GpuTexture color = target.getColorTexture();
        GpuTextureView colorView = target.getColorTextureView();
        GpuTextureView depthView = target.getDepthTextureView();
        if (color == null || colorView == null || depthView == null) {
            return;
        }
        if ((color.usage() & GpuTexture.USAGE_COPY_SRC) == 0) {
            if (!warnedCopySource) {
                warnedCopySource = true;
                PolyfillMod.logger().warn("Главный кадр без USAGE_COPY_SRC — свет машин под шейдерпаком не рисуется");
            }
            return;
        }
        GpuDevice device = RenderSystem.getDevice();
        if (!device.precompilePipeline(PIPELINE).isValid()) {
            if (!warnedShader) {
                warnedShader = true;
                PolyfillMod.logger().error("Шейдер света машин не собрался (см. ошибку компиляции выше) — прохода нет");
            }
            return;
        }

        int width = color.getWidth(0);
        int height = color.getHeight(0);
        ensureScene(device, width, height);
        if (uniforms == null) {
            uniforms = new MappableRingBuffer(() -> "Polyfill vehicle lights UBO",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, UBO_SIZE);
        }

        CommandEncoder encoder = device.createCommandEncoder();
        encoder.copyTextureToTexture(color, scene, 0, 0, 0, 0, 0, width, height);

        INVERSE_PROJECTION.set(PROJECTION).invert();
        INVERSE_MODEL_VIEW.set(MODEL_VIEW).invert();
        int depthFlags = VehicleLightMath.depthFlags(PROJECTION, device.isZZeroToOne());
        GpuBuffer buffer = uniforms.currentBuffer();
        try (GpuBuffer.MappedView view = encoder.mapBuffer(buffer, false, true)) {
            Std140Builder builder = Std140Builder.intoBuffer(view.data())
                    .putMat4f(PROJECTION)
                    .putMat4f(INVERSE_PROJECTION)
                    .putMat4f(MODEL_VIEW)
                    .putMat4f(INVERSE_MODEL_VIEW)
                    .putIVec4(count, depthFlags, 0, 0);
            for (int i = 0; i < count * STRIDE; i += 4) {
                builder.putVec4(LIGHTS[i], LIGHTS[i + 1], LIGHTS[i + 2], LIGHTS[i + 3]);
            }
        }

        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        try (RenderPass pass = encoder.createRenderPass(() -> "Polyfill vehicle lights", colorView, OptionalInt.empty())) {
            pass.setPipeline(PIPELINE);
            pass.bindTexture("SceneSampler", sceneView, sampler);
            pass.bindTexture("DepthSampler", depthView, sampler);
            pass.setUniform("Data", buffer);
            pass.draw(0, 3);
        }
        uniforms.rotate();
    }

    private static void ensureScene(GpuDevice device, int width, int height) {
        if (scene != null && !scene.isClosed() && scene.getWidth(0) == width && scene.getHeight(0) == height) {
            return;
        }
        if (sceneView != null) {
            sceneView.close();
        }
        if (scene != null) {
            scene.close();
        }
        scene = device.createTexture(() -> "Polyfill vehicle lights / scene",
                GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, TextureFormat.RGBA8, width, height, 1, 1);
        sceneView = device.createTextureView(scene);
    }
}
