package net.minecraft.client.renderer.blockentity.state;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/TestInstanceRenderState.class */
public class TestInstanceRenderState extends BlockEntityRenderState {
    public BeaconRenderState beaconRenderState;
    public BlockEntityWithBoundingBoxRenderState blockEntityWithBoundingBoxRenderState;
    public final List<TestInstanceBlockEntity.ErrorMarker> errorMarkers = new ArrayList();
}
