package net.minecraft.world.level.block;

import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;

/* loaded from: client (1).jar:net/minecraft/world/level/block/StainedGlassPaneBlock.class */
public class StainedGlassPaneBlock extends IronBarsBlock implements BeaconBeamBlock {
    private static final ColorCollection<Integer> BEAM_DYE_COLORS = CommonColors.TEXTURE_TINT_COLORS;
    private final DyeColor color;

    public StainedGlassPaneBlock(final DyeColor color, final BlockBehaviour.Properties properties) {
        super(properties);
        this.color = color;
        registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(WATERLOGGED, false));
    }

    @Override // net.minecraft.world.level.block.BeaconBeamBlock
    public int getColor() {
        return BEAM_DYE_COLORS.pick(this.color).intValue();
    }
}
