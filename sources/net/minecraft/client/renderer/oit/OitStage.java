package net.minecraft.client.renderer.oit;

import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.minecraft.client.renderer.RenderPassLayouts;

/* loaded from: client (1).jar:net/minecraft/client/renderer/oit/OitStage.class */
public enum OitStage {
    DEPTH_BOUNDS,
    TRANSMITTANCE,
    ACCUMULATE;

    public RenderPassLayout.Subpass subpass() {
        switch (ordinal()) {
            case 0:
                return RenderPassLayouts.OIT_DEPTH_BOUNDS_SUBPASS;
            case 1:
                return RenderPassLayouts.OIT_TRANSMITTANCE_SUBPASS;
            case 2:
                return RenderPassLayouts.OIT_ACCUMULATE_SUBPASS;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
