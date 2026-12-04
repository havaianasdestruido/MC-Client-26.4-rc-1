package net.minecraft.client.renderer.blockentity.state;

import com.mojang.math.Transformation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/state/BannerRenderState.class */
public class BannerRenderState extends BlockEntityRenderState {
    public DyeColor baseColor;
    public float phase;
    public BannerPatternLayers patterns = BannerPatternLayers.EMPTY;
    public Transformation transformation = Transformation.IDENTITY;
    public BannerBlock.AttachmentType attachmentType = BannerBlock.AttachmentType.GROUND;
}
