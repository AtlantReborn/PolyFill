package dev.atlant.polyfill.light;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.compat.IrisCompat;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static dev.atlant.polyfill.light.VehicleLightMath.STRIDE;
import static dev.atlant.polyfill.light.VehicleLightMath.MAX_LIGHTS;

public final class VehicleLightPass {

    private static final String SHADER_NAME = "polyfill_vehicle_lights";
    private static final String REDIRECT_PREFIX = "shaders/core/polyfill_";

    private static final int UBO_SIZE = 4 * 64 + 16 + MAX_LIGHTS * STRIDE * 4;

    private static final int GL_TEXTURE_2D = 0x0DE1;
    private static final int GL_RGBA = 0x1908;
    private static final int GL_RGBA8 = 0x8058;
    private static final int GL_UNSIGNED_BYTE = 0x1401;
    private static final int GL_NEAREST = 0x2600;
    private static final int GL_CLAMP_TO_EDGE = 0x812F;
    private static final int GL_TEXTURE_MIN_FILTER = 0x2801;
    private static final int GL_TEXTURE_MAG_FILTER = 0x2800;
    private static final int GL_TEXTURE_WRAP_S = 0x2802;
    private static final int GL_TEXTURE_WRAP_T = 0x2803;
    private static final int GL_FRAMEBUFFER = 0x8D40;
    private static final int GL_READ_FRAMEBUFFER = 0x8CA8;
    private static final int GL_DRAW_FRAMEBUFFER = 0x8CA9;
    private static final int GL_COLOR_BUFFER_BIT = 0x4000;
    private static final int GL_COLOR_ATTACHMENT0 = 0x8CE0;
    private static final int GL_FRAMEBUFFER_COMPLETE = 0x8CD5;
    private static final int GL_LINK_STATUS = 0x8B82;

    private static final Matrix4f MODEL_VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Matrix4f INVERSE_PROJECTION = new Matrix4f();
    private static final Matrix4f INVERSE_MODEL_VIEW = new Matrix4f();
    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
    private static final FrustumIntersection FRUSTUM = new FrustumIntersection();
    private static final VehicleLightCollector COLLECTOR = new VehicleLightCollector();
    private static final float[] LIGHTS = new float[MAX_LIGHTS * STRIDE];
    private static final ByteBuffer UNIFORM_DATA = ByteBuffer.allocateDirect(UBO_SIZE).order(ByteOrder.nativeOrder());
    private static final LegacyGlState SAVED = new LegacyGlState();

    private static boolean captured;
    private static boolean disabled;
    private static boolean shaderFailed;
    private static boolean warnedShader;
    private static boolean reloadListenerRegistered;
    private static volatile boolean resourcesReloaded;

    private static ShaderInstance shader;
    private static int uniformBinding = -1;
    private static int uniformBuffer;
    private static int sceneTexture;
    private static int sceneFramebuffer;
    private static int sceneWidth;
    private static int sceneHeight;
    private static int framebuffer;
    private static int attachedColor;
    private static int attachedWidth;
    private static int attachedHeight;

    private VehicleLightPass() {
    }

    public static void captureMatrices(Matrix4fc modelView, Matrix4fc projection) {
        MODEL_VIEW.set(modelView);
        PROJECTION.set(projection);
        captured = true;
    }

    public static void render(DeltaTracker deltaTracker) {
        if (!captured) {
            return;
        }
        captured = false;
        if (disabled || !IrisCompat.shaderPackInUse()) {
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
        int color = target.getColorTextureId();
        int depth = target.getDepthTextureId();
        int width = target.width;
        int height = target.height;
        if (color <= 0 || depth <= 0 || width <= 0 || height <= 0) {
            return;
        }
        ShaderInstance program = shader(minecraft);
        if (program == null) {
            return;
        }

        SAVED.capture(uniformBinding);
        try {
            LegacyGlState.setBlend(false);
            LegacyGlState.setDepthTest(false);
            LegacyGlState.setScissorTest(false);
            LegacyGlState.setDepthMask(false);
            LegacyGlState.setColorMask(true, true, true, false);
            if (!prepareFramebuffers(color, width, height)) {
                return;
            }
            copyScene(width, height);
            uploadUniforms(count);

            LegacyGlState.bindFramebuffer(GL_FRAMEBUFFER, framebuffer);
            GlStateManager._viewport(0, 0, width, height);

            program.setSampler("SceneSampler", sceneTexture);
            program.setSampler("DepthSampler", depth);
            program.apply();
            BufferBuilder quad = RenderSystem.renderThreadTesselator().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLIT_SCREEN);
            quad.addVertex(0.0f, 0.0f, 0.0f);
            quad.addVertex(1.0f, 0.0f, 0.0f);
            quad.addVertex(1.0f, 1.0f, 0.0f);
            quad.addVertex(0.0f, 1.0f, 0.0f);
            BufferUploader.draw(quad.buildOrThrow());
            program.clear();
        } finally {
            detachMainColor();
            SAVED.restore();
        }
    }

    private static boolean prepareFramebuffers(int color, int width, int height) {
        if (framebuffer == 0) {
            framebuffer = GlStateManager.glGenFramebuffers();
        }
        if (sceneTexture == 0 || width != sceneWidth || height != sceneHeight) {
            if (!allocateScene(width, height)) {
                return false;
            }
        }
        LegacyGlState.bindFramebuffer(GL_FRAMEBUFFER, framebuffer);
        GlStateManager._glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, color, 0);
        if (color != attachedColor || width != attachedWidth || height != attachedHeight) {
            if (!complete("main")) {
                return false;
            }
            attachedColor = color;
            attachedWidth = width;
            attachedHeight = height;
        }
        return true;
    }

    private static void detachMainColor() {
        if (framebuffer == 0) {
            return;
        }
        LegacyGlState.bindFramebuffer(GL_FRAMEBUFFER, framebuffer);
        GlStateManager._glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, 0, 0);
    }

    private static boolean allocateScene(int width, int height) {
        int unit = LegacyGlState.activeTexture();
        if (sceneTexture == 0) {
            sceneTexture = GlStateManager._genTexture();
        }
        LegacyGlState.setActiveTexture(LegacyGlState.GL_TEXTURE0);
        LegacyGlState.bindTexture(sceneTexture);
        GlStateManager._texParameter(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        GlStateManager._texParameter(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        GlStateManager._texParameter(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        int unpack = LegacyGlState.unbindPixelUnpackBuffer();
        GlStateManager._texImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, null);
        LegacyGlState.restorePixelUnpackBuffer(unpack);
        LegacyGlState.setActiveTexture(unit);
        if (sceneFramebuffer == 0) {
            sceneFramebuffer = GlStateManager.glGenFramebuffers();
        }
        LegacyGlState.bindFramebuffer(GL_FRAMEBUFFER, sceneFramebuffer);
        GlStateManager._glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, sceneTexture, 0);
        if (!complete("копии сцены")) {
            return false;
        }
        sceneWidth = width;
        sceneHeight = height;
        return true;
    }

    private static boolean complete(String what) {
        int status = GlStateManager.glCheckFramebufferStatus(GL_FRAMEBUFFER);
        if (status == GL_FRAMEBUFFER_COMPLETE) {
            return true;
        }
        disabled = true;
        PolyfillMod.logger().error("Кадровый буфер {} для света машин неполон (0x{}) — проход выключен", what, Integer.toHexString(status));
        return false;
    }

    private static void copyScene(int width, int height) {
        LegacyGlState.bindFramebuffer(GL_READ_FRAMEBUFFER, framebuffer);
        LegacyGlState.bindFramebuffer(GL_DRAW_FRAMEBUFFER, sceneFramebuffer);
        GlStateManager._glBlitFrameBuffer(0, 0, width, height, 0, 0, width, height, GL_COLOR_BUFFER_BIT, GL_NEAREST);
    }

    private static void uploadUniforms(int count) {
        INVERSE_PROJECTION.set(PROJECTION).invert();
        INVERSE_MODEL_VIEW.set(MODEL_VIEW).invert();
        ByteBuffer data = UNIFORM_DATA;
        PROJECTION.get(0, data);
        INVERSE_PROJECTION.get(64, data);
        MODEL_VIEW.get(128, data);
        INVERSE_MODEL_VIEW.get(192, data);
        data.putInt(256, count).putInt(260, 0).putInt(264, 0).putInt(268, 0);
        for (int i = 0; i < count * STRIDE; i++) {
            data.putFloat(272 + i * 4, LIGHTS[i]);
        }
        data.clear();
        if (uniformBuffer == 0) {
            uniformBuffer = LegacyGlState.genBuffer();
        }
        LegacyGlState.uploadUniformBuffer(uniformBinding, uniformBuffer, data);
    }

    private static ShaderInstance shader(Minecraft minecraft) {
        registerReloadListener(minecraft);
        if (resourcesReloaded) {
            resourcesReloaded = false;
            if (shader != null) {
                shader.close();
                shader = null;
            }
            shaderFailed = false;
        }
        if (shader != null || shaderFailed) {
            return shader;
        }
        ShaderInstance created = null;
        try {
            ResourceManager resources = minecraft.getResourceManager();
            created = new ShaderInstance(id -> resources.getResource(redirect(id)), SHADER_NAME, DefaultVertexFormat.BLIT_SCREEN);
            int programId = created.getId();
            if (GlStateManager.glGetProgrami(programId, GL_LINK_STATUS) == 0) {
                throw new IllegalStateException("программа не слинковалась (лог линковки выше)");
            }
            if (Uniform.glGetUniformLocation(programId, "SceneSampler") < 0
                    || Uniform.glGetUniformLocation(programId, "DepthSampler") < 0) {
                throw new IllegalStateException("в шейдере нет SceneSampler/DepthSampler");
            }
            if (uniformBinding < 0) {
                uniformBinding = LegacyGlState.lastUniformBinding();
            }
            LegacyGlState.bindUniformBlock(programId, "Data", UBO_SIZE, uniformBinding);
            shader = created;
        } catch (Throwable error) {
            if (created != null) {
                created.close();
            }
            shaderFailed = true;
            if (!warnedShader) {
                warnedShader = true;
                PolyfillMod.logger().error("Шейдер света машин не собрался — прохода нет (повтор после перезагрузки ресурсов)", error);
            }
        }
        return shader;
    }

    private static ResourceLocation redirect(ResourceLocation id) {
        if (ResourceLocation.DEFAULT_NAMESPACE.equals(id.getNamespace()) && id.getPath().startsWith(REDIRECT_PREFIX)) {
            return ResourceLocation.fromNamespaceAndPath(PolyfillMod.MOD_ID,
                    "shaders/core/" + id.getPath().substring(REDIRECT_PREFIX.length()));
        }
        return id;
    }

    private static void registerReloadListener(Minecraft minecraft) {
        if (reloadListenerRegistered) {
            return;
        }
        reloadListenerRegistered = true;
        if (minecraft.getResourceManager() instanceof ReloadableResourceManager manager) {
            manager.registerReloadListener((ResourceManagerReloadListener) resourceManager -> resourcesReloaded = true);
        }
    }
}
