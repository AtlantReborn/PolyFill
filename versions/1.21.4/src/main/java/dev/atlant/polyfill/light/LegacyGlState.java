package dev.atlant.polyfill.light;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL31C;
import org.lwjgl.opengl.GL32C;

import java.nio.ByteBuffer;

final class LegacyGlState {

    private static final int GL_BLEND = 0x0BE2;
    private static final int GL_DEPTH_TEST = 0x0B71;
    private static final int GL_SCISSOR_TEST = 0x0C11;
    private static final int GL_DEPTH_WRITEMASK = 0x0B72;
    private static final int GL_COLOR_WRITEMASK = 0x0C23;
    private static final int GL_VIEWPORT = 0x0BA2;
    private static final int GL_DRAW_FRAMEBUFFER_BINDING = 0x8CA6;
    private static final int GL_READ_FRAMEBUFFER_BINDING = 0x8CAA;
    private static final int GL_READ_FRAMEBUFFER = 0x8CA8;
    private static final int GL_DRAW_FRAMEBUFFER = 0x8CA9;
    private static final int GL_UNIFORM_BUFFER = 0x8A11;
    private static final int GL_UNIFORM_BUFFER_BINDING = 0x8A28;
    private static final int GL_UNIFORM_BUFFER_START = 0x8A29;
    private static final int GL_UNIFORM_BUFFER_SIZE = 0x8A2A;
    private static final int GL_MAX_UNIFORM_BUFFER_BINDINGS = 0x8A2F;
    private static final int GL_UNIFORM_BLOCK_DATA_SIZE = 0x8A40;
    private static final int GL_INVALID_INDEX = -1;
    private static final int GL_PIXEL_UNPACK_BUFFER = 0x88EC;
    private static final int GL_PIXEL_UNPACK_BUFFER_BINDING = 0x88EF;
    private static final int GL_STREAM_DRAW = 0x88E0;
    private static final int GL_TEXTURE_2D = 0x0DE1;
    private static final int GL_ACTIVE_TEXTURE = 0x84E0;
    static final int GL_TEXTURE0 = 0x84C0;

    private final int[] viewport = new int[4];
    private final ByteBuffer colorMask = ByteBuffer.allocateDirect(16);
    private boolean blend;
    private boolean depthTest;
    private boolean scissorTest;
    private boolean depthMask;
    private boolean maskRed;
    private boolean maskGreen;
    private boolean maskBlue;
    private boolean maskAlpha;
    private int drawFramebuffer;
    private int readFramebuffer;
    private int uniformGeneric;
    private int uniformIndex = -1;
    private int uniformIndexed;
    private long uniformStart;
    private long uniformSize;

    void capture(int uniformBinding) {
        drawFramebuffer = GL11C.glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        readFramebuffer = GL11C.glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
        GL11C.glGetIntegerv(GL_VIEWPORT, viewport);
        blend = GL11C.glIsEnabled(GL_BLEND);
        depthTest = GL11C.glIsEnabled(GL_DEPTH_TEST);
        scissorTest = GL11C.glIsEnabled(GL_SCISSOR_TEST);
        depthMask = GL11C.glGetBoolean(GL_DEPTH_WRITEMASK);
        colorMask.clear();
        GL11C.glGetBooleanv(GL_COLOR_WRITEMASK, colorMask);
        maskRed = colorMask.get(0) != 0;
        maskGreen = colorMask.get(1) != 0;
        maskBlue = colorMask.get(2) != 0;
        maskAlpha = colorMask.get(3) != 0;
        uniformGeneric = GL11C.glGetInteger(GL_UNIFORM_BUFFER_BINDING);
        uniformIndex = uniformBinding;
        if (uniformBinding >= 0) {
            uniformIndexed = GL30C.glGetIntegeri(GL_UNIFORM_BUFFER_BINDING, uniformBinding);
            uniformStart = GL32C.glGetInteger64i(GL_UNIFORM_BUFFER_START, uniformBinding);
            uniformSize = GL32C.glGetInteger64i(GL_UNIFORM_BUFFER_SIZE, uniformBinding);
        }
    }

    void restore() {
        if (uniformIndex >= 0) {
            if (uniformIndexed != 0 && uniformSize > 0) {
                GL30C.glBindBufferRange(GL_UNIFORM_BUFFER, uniformIndex, uniformIndexed, uniformStart, uniformSize);
            } else {
                GL30C.glBindBufferBase(GL_UNIFORM_BUFFER, uniformIndex, uniformIndexed);
            }
        }
        GL15C.glBindBuffer(GL_UNIFORM_BUFFER, uniformGeneric);
        setColorMask(maskRed, maskGreen, maskBlue, maskAlpha);
        setDepthMask(depthMask);
        setScissorTest(scissorTest);
        setDepthTest(depthTest);
        setBlend(blend);
        GlStateManager._viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
        bindFramebuffer(GL_READ_FRAMEBUFFER, readFramebuffer);
        bindFramebuffer(GL_DRAW_FRAMEBUFFER, drawFramebuffer);
    }

    static void bindFramebuffer(int target, int framebuffer) {
        GlStateManager._glBindFramebuffer(target, framebuffer);
        GL30C.glBindFramebuffer(target, framebuffer);
    }

    static int activeTexture() {
        return GL11C.glGetInteger(GL_ACTIVE_TEXTURE);
    }

    static void setActiveTexture(int unit) {
        GlStateManager._activeTexture(unit);
        GL13C.glActiveTexture(unit);
    }

    static void bindTexture(int texture) {
        GlStateManager._bindTexture(texture);
        GL11C.glBindTexture(GL_TEXTURE_2D, texture);
    }

    static void setBlend(boolean on) {
        if (on) {
            GlStateManager._enableBlend();
        } else {
            GlStateManager._disableBlend();
        }
        toggle(GL_BLEND, on);
    }

    static void setDepthTest(boolean on) {
        if (on) {
            GlStateManager._enableDepthTest();
        } else {
            GlStateManager._disableDepthTest();
        }
        toggle(GL_DEPTH_TEST, on);
    }

    static void setScissorTest(boolean on) {
        if (on) {
            GlStateManager._enableScissorTest();
        } else {
            GlStateManager._disableScissorTest();
        }
        toggle(GL_SCISSOR_TEST, on);
    }

    static void setDepthMask(boolean on) {
        GlStateManager._depthMask(on);
        GL11C.glDepthMask(on);
    }

    static void setColorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        GlStateManager._colorMask(red, green, blue, alpha);
        GL11C.glColorMask(red, green, blue, alpha);
    }

    private static void toggle(int capability, boolean on) {
        if (on) {
            GL11C.glEnable(capability);
        } else {
            GL11C.glDisable(capability);
        }
    }

    static int lastUniformBinding() {
        return Math.max(0, GL11C.glGetInteger(GL_MAX_UNIFORM_BUFFER_BINDINGS) - 1);
    }

    static void bindUniformBlock(int program, String name, int expectedSize, int binding) {
        int index = GL31C.glGetUniformBlockIndex(program, name);
        if (index == GL_INVALID_INDEX) {
            throw new IllegalStateException("в шейдере нет uniform-блока " + name);
        }
        int size = GL31C.glGetActiveUniformBlocki(program, index, GL_UNIFORM_BLOCK_DATA_SIZE);
        if (size != expectedSize) {
            throw new IllegalStateException("uniform-блок " + name + ": " + size + " байт в шейдере, " + expectedSize + " в Java");
        }
        GL31C.glUniformBlockBinding(program, index, binding);
    }

    static int genBuffer() {
        return GlStateManager._glGenBuffers();
    }

    static void uploadUniformBuffer(int binding, int buffer, ByteBuffer data) {
        GL15C.glBindBuffer(GL_UNIFORM_BUFFER, buffer);
        GL15C.glBufferData(GL_UNIFORM_BUFFER, data, GL_STREAM_DRAW);
        GL30C.glBindBufferBase(GL_UNIFORM_BUFFER, binding, buffer);
    }

    static int unbindPixelUnpackBuffer() {
        int previous = GL11C.glGetInteger(GL_PIXEL_UNPACK_BUFFER_BINDING);
        if (previous != 0) {
            GL15C.glBindBuffer(GL_PIXEL_UNPACK_BUFFER, 0);
        }
        return previous;
    }

    static void restorePixelUnpackBuffer(int previous) {
        if (previous != 0) {
            GL15C.glBindBuffer(GL_PIXEL_UNPACK_BUFFER, previous);
        }
    }
}
