package net.minecraft.client.renderer.block.dispatch;

import java.util.List;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/BlockStateModelPart.class */
public interface BlockStateModelPart {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/BlockStateModelPart$Unbaked.class */
    public interface Unbaked extends ResolvableModel {
        BlockStateModelPart bake(ModelBaker modelBakery);
    }

    List<BakedQuad> getQuads(Direction direction);

    boolean useAmbientOcclusion();

    Material.Baked particleMaterial();

    int materialFlags();
}
