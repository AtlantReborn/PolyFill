package dev.atlant.polyfill.light;

import org.joml.Matrix4fc;
import org.joml.Vector3fc;

public final class VehicleLightMath {

    public static final float ITEM_KEY = 30000.0f;
    public static final int SKIP_KEY = 0x3CA75A;
    public static final float SCALE_C = 0.25f;
    public static final float SCALE_A = 0.125f;
    public static final float SCALE_B = 0.25f;
    public static final float MARGIN = 0.7f;

    public static final int STRIDE = 20;
    public static final int STRIDE_VEC4 = STRIDE / 4;
    public static final int MAX_LIGHTS = 64;

    public static final int FLAG_A = 1;
    public static final int FLAG_B = 2;

    public static final int DEPTH_STANDARD = 0;
    public static final int DEPTH_ZERO_TO_ONE = 1;
    public static final int DEPTH_REVERSED = 2;

    public static final float[] P0 = {0.0f, 0.0f, 0.0f};
    public static final float[] P1 = {-0.5f, 0.0f, 0.0f};
    public static final float[] P2 = {0.0f, 0.5f, 0.0f};
    public static final float[] P3 = {0.0f, 0.0f, -0.5f};

    private VehicleLightMath() {
    }

    public static boolean accepts(int glow) {
        return glow != -1 && (glow & 0xFFFFFF) != SKIP_KEY;
    }

    public static boolean unpack(int key, Vector3fc c, Vector3fc xEnd, Vector3fc yEnd, Vector3fc zEnd,
                                 float[] out, int offset) {
        float xx = xEnd.x() - c.x(), xy = xEnd.y() - c.y(), xz = xEnd.z() - c.z();
        float yx = yEnd.x() - c.x(), yy = yEnd.y() - c.y(), yz = yEnd.z() - c.z();
        float zx = zEnd.x() - c.x(), zy = zEnd.y() - c.y(), zz = zEnd.z() - c.z();

        float zl = length(zx, zy, zz);
        if (zl < 1e-3f) {
            return false;
        }
        float zdx = zx / zl, zdy = zy / zl, zdz = zz / zl;
        float cb = yx * zdx + yy * zdy + yz * zdz;
        yx -= cb * zdx;
        yy -= cb * zdy;
        yz -= cb * zdz;
        float yl = length(yx, yy, yz);
        if (yl < 1e-3f) {
            return false;
        }
        float ydx = yx / yl, ydy = yy / yl, ydz = yz / yl;
        float cr = xx * ydx + xy * ydy + xz * ydz;
        float cg = xx * zdx + xy * zdy + xz * zdz;
        xx -= cr * ydx + cg * zdx;
        xy -= cr * ydy + cg * zdy;
        xz -= cr * ydz + cg * zdz;
        float xl = length(xx, xy, xz);
        if (xl < 1e-3f) {
            return false;
        }

        int r = (key >> 16) & 0xFF;
        int g = (key >> 8) & 0xFF;
        int b = key & 0xFF;
        float v0 = (g >> 3) / 31.0f;
        if (v0 <= 0.0f) {
            return false;
        }
        boolean fa = (r & 64) != 0;
        boolean fb = (r & 32) != 0;
        int k0 = ((g & 7) << 3) | (b & 7);
        int k1 = b >> 3;

        float v1;
        float v2;
        float v3;
        if (fa) {
            v1 = k1 * SCALE_B;
            v2 = k0;
            v3 = v1;
        } else {
            v1 = k1 * SCALE_A;
            v2 = k0 / 63.0f;
            v3 = 0.5f * v1;
        }
        float v4 = v3 + xl + yl + zl + MARGIN;

        int o = offset;
        out[o++] = c.x();
        out[o++] = c.y();
        out[o++] = c.z();
        out[o++] = v0;
        out[o++] = xx;
        out[o++] = xy;
        out[o++] = xz;
        out[o++] = v1;
        out[o++] = yx;
        out[o++] = yy;
        out[o++] = yz;
        out[o++] = v2;
        out[o++] = zx;
        out[o++] = zy;
        out[o++] = zz;
        out[o++] = (fa ? FLAG_A : 0) | (fb ? FLAG_B : 0);
        out[o++] = clamp01(cr / SCALE_C);
        out[o++] = clamp01(cg / SCALE_C);
        out[o++] = clamp01(cb / SCALE_C);
        out[o] = v4;
        return true;
    }

    public static int depthFlags(Matrix4fc projection, boolean zeroToOne) {
        float near = ndcZ(projection, -1.0f);
        float far = ndcZ(projection, -64.0f);
        return (zeroToOne ? DEPTH_ZERO_TO_ONE : 0) | (far < near ? DEPTH_REVERSED : 0);
    }

    private static float ndcZ(Matrix4fc p, float z) {
        return (p.m22() * z + p.m32()) / (p.m23() * z + p.m33());
    }

    public static float centerX(float[] data, int offset) {
        return data[offset];
    }

    public static float centerY(float[] data, int offset) {
        return data[offset + 1];
    }

    public static float centerZ(float[] data, int offset) {
        return data[offset + 2];
    }

    public static float radius(float[] data, int offset) {
        return data[offset + 19];
    }

    private static float length(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    private static float clamp01(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }
}
