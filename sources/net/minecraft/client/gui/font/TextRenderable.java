package net.minecraft.client.gui.font;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4fc;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/TextRenderable.class */
public interface TextRenderable {
    void render(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, boolean flat);

    RenderType renderType(Font.DisplayMode displayMode);

    GpuTextureView textureView();

    GuiPipeline guiPipeline();

    float left();

    float top();

    float right();

    float bottom();

    /* loaded from: client (1).jar:net/minecraft/client/gui/font/TextRenderable$Styled.class */
    public interface Styled extends TextRenderable, ActiveArea {
        @Override // net.minecraft.client.gui.font.ActiveArea
        default float activeLeft() {
            return left();
        }

        @Override // net.minecraft.client.gui.font.ActiveArea
        default float activeTop() {
            return top();
        }

        @Override // net.minecraft.client.gui.font.ActiveArea
        default float activeRight() {
            return right();
        }

        @Override // net.minecraft.client.gui.font.ActiveArea
        default float activeBottom() {
            return bottom();
        }
    }
}
