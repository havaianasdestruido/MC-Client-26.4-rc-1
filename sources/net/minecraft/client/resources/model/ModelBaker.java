package net.minecraft.client.resources.model;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/resources/model/ModelBaker.class */
public interface ModelBaker {

    /* loaded from: client (1).jar:net/minecraft/client/resources/model/ModelBaker$Interner.class */
    public interface Interner {
        Vector3fc vector(Vector3fc vector);

        BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo material);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/resources/model/ModelBaker$SharedOperationKey.class */
    public interface SharedOperationKey<T> {
        T compute(ModelBaker modelBakery);
    }

    ResolvedModel getModel(Identifier location);

    BlockStateModelPart missingBlockModelPart();

    MaterialBaker materials();

    Interner interner();

    <T> T compute(SharedOperationKey<T> key);
}
