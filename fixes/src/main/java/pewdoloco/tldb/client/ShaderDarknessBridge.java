package pewdoloco.tldb.client;

/** Ratios measured from More Darkness's actual lightmap edits; used only by opt-in shaders. */
public final class ShaderDarknessBridge {
    private static final float[][] ROWS = new float[16][16];
    private static boolean captured;
    private static boolean dirty = true;
    private static int texture;
    private static final java.nio.FloatBuffer PIXELS = org.lwjgl.BufferUtils.createFloatBuffer(256);
    private ShaderDarknessBridge() {}

    public static void capture(int original, int darkened, int block, int sky) {
        if (block < 0 || block > 15 || sky < 0 || sky > 15) return;
        float before = luma(original), after = luma(darkened);
        float value = before > 0 ? Math.clamp(after / before, 0, 1) : 0;
        if (ROWS[sky][block] != value) {
            ROWS[sky][block] = value;
            dirty = true;
        }
        captured = true;
    }

    private static float luma(int rgba) {
        return (rgba & 255) * .2126f + ((rgba >> 8) & 255) * .7152f + ((rgba >> 16) & 255) * .0722f;
    }

    public static float active() {
        return captured && net.neoforged.fml.ModList.get().isLoaded("more_darkness")
                && com.payangar.moredarkness.darkness.DarknessCalculator.isActive() ? 1 : 0;
    }

    public static float[] row(int sky) { return ROWS[sky]; }

    /** One bilinear GPU fetch replaces the fragment shader's table-selection branches. */
    public static int textureId() {
        com.mojang.blaze3d.systems.RenderSystem.assertOnRenderThread();
        if (texture != 0 && !dirty) return texture;
        int previous = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
        try {
            if (texture == 0) {
                texture = com.mojang.blaze3d.platform.TextureUtil.generateTextureId();
                org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, texture);
                org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
                org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
                org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S, org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
                org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T, org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
                org.lwjgl.opengl.GL11.glTexImage2D(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL30.GL_R32F,
                        16, 16, 0, org.lwjgl.opengl.GL11.GL_RED, org.lwjgl.opengl.GL11.GL_FLOAT, (java.nio.FloatBuffer) null);
            } else org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, texture);
            PIXELS.clear();
            for (float[] row : ROWS) PIXELS.put(row);
            PIXELS.flip();
            org.lwjgl.opengl.GL11.glTexSubImage2D(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, 0, 0, 16, 16,
                    org.lwjgl.opengl.GL11.GL_RED, org.lwjgl.opengl.GL11.GL_FLOAT, PIXELS);
            dirty = false;
            return texture;
        } finally {
            org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, previous);
        }
    }
}
