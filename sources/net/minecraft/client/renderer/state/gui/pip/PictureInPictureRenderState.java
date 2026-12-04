package net.minecraft.client.renderer.state.gui.pip;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.ScreenArea;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/gui/pip/PictureInPictureRenderState.class */
public interface PictureInPictureRenderState extends ScreenArea {
    public static final Matrix3x2fc IDENTITY_POSE = new Matrix3x2f();

    int x0();

    int x1();

    int y0();

    int y1();

    float scale();

    ScreenRectangle scissorArea();

    default Matrix3x2fc pose() {
        return IDENTITY_POSE;
    }

    static ScreenRectangle getBounds(final int x0, final int y0, final int x1, final int y1, final ScreenRectangle scissorArea) {
        ScreenRectangle bounds = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0);
        return scissorArea != null ? scissorArea.intersection(bounds) : bounds;
    }

    static ScreenRectangle getBounds(final int x0, final int y0, final int x1, final int y1, final Matrix3x2fc pose, final ScreenRectangle scissorArea) {
        ScreenRectangle bounds = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformMaxBounds(pose);
        return scissorArea != null ? scissorArea.intersection(bounds) : bounds;
    }
}
