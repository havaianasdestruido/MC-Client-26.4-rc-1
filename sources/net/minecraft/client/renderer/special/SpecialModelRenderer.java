package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/special/SpecialModelRenderer.class */
public interface SpecialModelRenderer<T> {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/special/SpecialModelRenderer$BakingContext.class */
    public interface BakingContext {
        EntityModelSet entityModelSet();

        SpriteGetter sprites();

        PlayerSkinRenderCache playerSkinRenderCache();
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/special/SpecialModelRenderer$Unbaked.class */
    public interface Unbaked<T> {
        SpecialModelRenderer<T> bake(BakingContext context);

        MapCodec<? extends Unbaked<T>> type();
    }

    void submit(T argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, final int outlineColor);

    void getExtents(Consumer<Vector3fc> output);

    T extractArgument(ItemStack stack);
}
