package net.minecraft.client.gui.font;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.font.TextRenderable;
import org.joml.Matrix4fc;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/PlainTextRenderable.class */
public interface PlainTextRenderable extends TextRenderable.Styled {
    public static final float DEFAULT_WIDTH = 8.0f;
    public static final float DEFAULT_HEIGHT = 8.0f;
    public static final float DEFUAULT_ASCENT = 8.0f;

    void renderSprite(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, float offsetX, float offsetY, float z, int color);

    float x();

    float y();

    int color();

    int shadowColor();

    float shadowOffset();

    @Override // net.minecraft.client.gui.font.TextRenderable
    default void render(final Matrix4fc pose, final VertexConsumer buffer, final int packedLightCoords, final boolean flat) {
        float frontDepth = 0.0f;
        if (shadowColor() != 0) {
            renderSprite(pose, buffer, packedLightCoords, shadowOffset(), shadowOffset(), 0.0f, shadowColor());
            if (!flat) {
                frontDepth = 0.0f + 0.03f;
            }
        }
        renderSprite(pose, buffer, packedLightCoords, 0.0f, 0.0f, frontDepth, color());
    }

    default float width() {
        return 8.0f;
    }

    default float height() {
        return 8.0f;
    }

    default float ascent() {
        return 8.0f;
    }

    @Override // net.minecraft.client.gui.font.TextRenderable
    default float left() {
        return x();
    }

    @Override // net.minecraft.client.gui.font.TextRenderable
    default float right() {
        return left() + width();
    }

    @Override // net.minecraft.client.gui.font.TextRenderable
    default float top() {
        return (y() + 7.0f) - ascent();
    }

    @Override // net.minecraft.client.gui.font.TextRenderable
    default float bottom() {
        return activeTop() + height();
    }
}
