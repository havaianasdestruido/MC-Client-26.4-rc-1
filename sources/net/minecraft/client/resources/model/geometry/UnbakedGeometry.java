package net.minecraft.client.resources.model.geometry;

import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.sprite.TextureSlots;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/resources/model/geometry/UnbakedGeometry.class */
public interface UnbakedGeometry {
    public static final UnbakedGeometry EMPTY = textureSlots, modelBaker, modelState, modelDebugName -> {
        return QuadCollection.EMPTY;
    };

    QuadCollection bake(TextureSlots textureSlots, ModelBaker modelBaker, ModelState modelState, ModelDebugName name);
}
