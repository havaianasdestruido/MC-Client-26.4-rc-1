package net.minecraft.client.renderer.blockentity.state;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.Direction;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/EndPortalRenderState.class */
public class EndPortalRenderState extends BlockEntityRenderState {
    public final Set<Direction> facesToShow = EnumSet.noneOf(Direction.class);
}
