package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TorchBlock.class */
public class TorchBlock extends BaseTorchBlock {
    protected static final MapCodec<SimpleParticleType> PARTICLE_OPTIONS_FIELD = BuiltInRegistries.PARTICLE_TYPE.byNameCodec().comapFlatMap(type -> {
        if (type instanceof SimpleParticleType) {
            SimpleParticleType simple = (SimpleParticleType) type;
            return DataResult.success(simple);
        }
        return DataResult.error(() -> {
            return "Not a SimpleParticleType: " + String.valueOf(type);
        });
    }, type2 -> {
        return type2;
    }).fieldOf("particle_options");
    protected final SimpleParticleType flameParticle;

    /* JADX INFO: Access modifiers changed from: protected */
    public TorchBlock(final SimpleParticleType flameParticle, final BlockBehaviour.Properties properties) {
        super(properties);
        this.flameParticle = flameParticle;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        double x = pos.getX() + 0.5d;
        double y = pos.getY() + 0.7d;
        double z = pos.getZ() + 0.5d;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        level.addParticle(this.flameParticle, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }
}
