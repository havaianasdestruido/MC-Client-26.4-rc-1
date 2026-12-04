package net.minecraft.client.renderer.entity.state;

import net.minecraft.world.entity.Display;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/TextDisplayEntityRenderState.class */
public class TextDisplayEntityRenderState extends DisplayEntityRenderState {
    public Display.TextDisplay.TextRenderState textRenderState;
    public Display.TextDisplay.CachedInfo cachedInfo;

    @Override // net.minecraft.client.renderer.entity.state.DisplayEntityRenderState
    public boolean hasSubState() {
        return this.textRenderState != null;
    }
}
