package net.minecraft.client.gui.screens.social;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/EntityPortraitWidget.class */
public class EntityPortraitWidget extends AbstractWidget {
    private final EntityRenderState renderState;
    private final float rotationScale;

    public EntityPortraitWidget(final Component message, final int width, final int height, final float rotationScale, final EntityRenderState renderState) {
        super(0, 0, width, height, message);
        this.renderState = renderState;
        this.rotationScale = rotationScale;
        this.active = false;
    }

    public EntityPortraitWidget(final int width, final int height, final float rotationScale, final EntityRenderState renderState) {
        this(CommonComponents.GUI_CANCEL, width, height, rotationScale, renderState);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        int x = getX();
        int y = getY();
        float size = this.height * 0.45f;
        extractEntityInInventoryFollowsMouse(graphics, x, y, x + this.width, y + this.height, size, 0.0625f, this.rotationScale, this.renderState);
    }

    public static void extractEntityInInventoryFollowsMouse(final GuiGraphicsExtractor graphics, final int x0, final int y0, final int x1, final int y1, final float size, final float offsetY, final float rotationScale, final EntityRenderState renderState) {
        float translateY = (renderState.boundingBoxHeight / 2.0f) + offsetY;
        float centerX = (x0 + x1) / 2.0f;
        float centerY = ((y0 + y1) / 2.0f) + ((translateY - renderState.eyeHeight) * size);
        float xAngle = (float) Math.atan((centerX - graphics.mouseX()) * rotationScale);
        float yAngle = (float) Math.atan((centerY - graphics.mouseY()) * rotationScale);
        Quaternionf rotation = new Quaternionf().rotateZ(3.1415927f);
        Quaternionf xRotation = new Quaternionf().rotateX(yAngle * 20.0f * 0.017453292f);
        rotation.mul(xRotation);
        if (renderState instanceof LivingEntityRenderState) {
            LivingEntityRenderState livingRenderState = (LivingEntityRenderState) renderState;
            livingRenderState.bodyRot = 180.0f + (xAngle * 20.0f);
            livingRenderState.yRot = xAngle * 20.0f;
            if (livingRenderState.pose != Pose.FALL_FLYING) {
                livingRenderState.xRot = (-yAngle) * 20.0f;
            } else {
                livingRenderState.xRot = 0.0f;
            }
        }
        Vector3f translation = new Vector3f(0.0f, translateY, 0.0f);
        graphics.entity(renderState, size, translation, rotation, xRotation, x0, y0, x1, y1);
    }

    public static void extractEntityInInventoryFollowsMouse(final GuiGraphicsExtractor graphics, final int x0, final int y0, final int x1, final int y1, final float size, final float offsetY, final Entity entity) {
        EntityRenderState renderState = extractRenderState(entity);
        extractEntityInInventoryFollowsMouse(graphics, x0, y0, x1, y1, size, offsetY, 0.025f, renderState);
    }

    private static EntityRenderState extractRenderState(final Entity entity) {
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super Entity, ?> renderer = entityRenderDispatcher.getRenderer((EntityRenderDispatcher) entity);
        EntityRenderState renderState = renderer.createRenderState(entity, 1.0f);
        renderState.shadowPieces.clear();
        renderState.outlineColor = 0;
        if (renderState instanceof LivingEntityRenderState) {
            LivingEntityRenderState livingRenderState = (LivingEntityRenderState) renderState;
            livingRenderState.boundingBoxWidth /= livingRenderState.scale;
            livingRenderState.boundingBoxHeight /= livingRenderState.scale;
            livingRenderState.eyeHeight /= livingRenderState.scale;
            livingRenderState.scale = 1.0f;
        }
        return renderState;
    }
}
