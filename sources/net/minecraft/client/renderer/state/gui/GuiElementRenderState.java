package net.minecraft.client.renderer.state.gui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/gui/GuiElementRenderState.class */
public interface GuiElementRenderState extends ScreenArea {
    void buildVertices(final VertexConsumer vertexConsumer);

    GuiPipeline pipeline();

    TextureSetup textureSetup();

    ScreenRectangle scissorArea();
}
