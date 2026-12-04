package net.minecraft.client;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Vector2i;

/* loaded from: client (1).jar:net/minecraft/client/ScrollWheelHandler.class */
public class ScrollWheelHandler {
    private double accumulatedScrollX;
    private double accumulatedScrollY;

    public Vector2i onMouseScroll(final double scaledXScrollOffset, final double scaledYScrollOffset) {
        if (this.accumulatedScrollX != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && Math.signum(scaledXScrollOffset) != Math.signum(this.accumulatedScrollX)) {
            this.accumulatedScrollX = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        if (this.accumulatedScrollY != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && Math.signum(scaledYScrollOffset) != Math.signum(this.accumulatedScrollY)) {
            this.accumulatedScrollY = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        this.accumulatedScrollX += scaledXScrollOffset;
        this.accumulatedScrollY += scaledYScrollOffset;
        int wheelX = (int) this.accumulatedScrollX;
        int wheelY = (int) this.accumulatedScrollY;
        if (wheelX == 0 && wheelY == 0) {
            return new Vector2i(0, 0);
        }
        this.accumulatedScrollX -= wheelX;
        this.accumulatedScrollY -= wheelY;
        return new Vector2i(wheelX, wheelY);
    }

    public static int getNextScrollWheelSelection(final double wheel, int currentSelected, final int limit) {
        int currentSelected2;
        int step = (int) Math.signum(wheel);
        int max = Math.max(-1, currentSelected - step);
        while (true) {
            currentSelected2 = max;
            if (currentSelected2 >= 0) {
                break;
            }
            max = currentSelected2 + limit;
        }
        while (currentSelected2 >= limit) {
            currentSelected2 -= limit;
        }
        return currentSelected2;
    }
}
