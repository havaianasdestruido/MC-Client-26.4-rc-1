package net.minecraft.client.gui.components;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ImageWidget.class */
public abstract class ImageWidget extends AbstractWidget {
    public abstract void updateResource(Identifier identifier);

    private ImageWidget(final int x, final int y, final int width, final int height) {
        super(x, y, width, height, CommonComponents.EMPTY);
    }

    public static ImageWidget texture(final int width, final int height, final Identifier texture, final int textureWidth, final int textureHeight) {
        return new Texture(0, 0, width, height, texture, textureWidth, textureHeight);
    }

    public static ImageWidget sprite(final int width, final int height, final Identifier sprite) {
        return new Sprite(0, 0, width, height, sprite);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public boolean isActive() {
        return false;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ImageWidget$Sprite.class */
    public static class Sprite extends ImageWidget {
        private Identifier sprite;

        public Sprite(final int x, final int y, final int width, final int height, final Identifier sprite) {
            super(x, y, width, height);
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, this.sprite, getX(), getY(), getWidth(), getHeight());
        }

        @Override // net.minecraft.client.gui.components.ImageWidget
        public void updateResource(final Identifier identifier) {
            this.sprite = identifier;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ImageWidget$Texture.class */
    public static class Texture extends ImageWidget {
        private Identifier texture;
        private final int textureWidth;
        private final int textureHeight;

        public Texture(final int x, final int y, final int width, final int height, final Identifier texture, final int textureWidth, final int textureHeight) {
            super(x, y, width, height);
            this.texture = texture;
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            graphics.blit(GuiPipeline.TEXTURED, this.texture, getX(), getY(), 0.0f, 0.0f, getWidth(), getHeight(), this.textureWidth, this.textureHeight);
        }

        @Override // net.minecraft.client.gui.components.ImageWidget
        public void updateResource(final Identifier identifier) {
            this.texture = identifier;
        }
    }
}
