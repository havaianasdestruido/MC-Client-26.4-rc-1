package net.minecraft.client.renderer.rendertype;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.joml.Matrix4f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/rendertype/TextureTransform.class */
public class TextureTransform {
    public static final double MAX_ENCHANTMENT_GLINT_SPEED_MILLIS = 8.0d;
    private final String name;
    private final Supplier<Matrix4f> supplier;
    public static final TextureTransform DEFAULT_TEXTURING = new TextureTransform("default_texturing", Matrix4f::new);
    public static final TextureTransform GLINT_TEXTURING = new TextureTransform("glint_texturing", () -> {
        return setupGlintTexturing(8.0f);
    });
    public static final TextureTransform ENTITY_GLINT_TEXTURING = new TextureTransform("entity_glint_texturing", () -> {
        return setupGlintTexturing(0.5f);
    });
    public static final TextureTransform ARMOR_ENTITY_GLINT_TEXTURING = new TextureTransform("armor_entity_glint_texturing", () -> {
        return setupGlintTexturing(0.16f);
    });

    public TextureTransform(final String name, final Supplier<Matrix4f> matrix) {
        this.name = name;
        this.supplier = matrix;
    }

    public Matrix4f createMatrix() {
        return this.supplier.get();
    }

    public String toString() {
        return "TexturingStateShard[" + this.name + "]";
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/rendertype/TextureTransform$OffsetTextureTransform.class */
    public static final class OffsetTextureTransform extends TextureTransform {
        public OffsetTextureTransform(final float uOffset, final float vOffset) {
            super("offset_texturing", () -> {
                return new Matrix4f().translation(uOffset, vOffset, 0.0f);
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Matrix4f setupGlintTexturing(final float scale) {
        long millis = (long) (Util.getMillis() * Minecraft.getInstance().gameRenderer.gameRenderState().optionsRenderState.glintSpeed * 8.0d);
        float layerOffset0 = ((float) (millis % 110000)) / 110000.0f;
        float layerOffset1 = ((float) (millis % 30000)) / 30000.0f;
        Matrix4f matrix = new Matrix4f().translation(-layerOffset0, layerOffset1, 0.0f);
        matrix.rotateZ(0.17453292f).scale(scale);
        return matrix;
    }
}
