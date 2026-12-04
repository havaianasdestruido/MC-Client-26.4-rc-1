package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

@Deprecated
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/LakeFeature.class */
public final class LakeFeature extends Record implements Feature {
    private final Holder<BlockStateProvider> fluid;
    private final Holder<BlockStateProvider> barrier;
    private final BlockPredicate canPlaceFeature;
    private final BlockPredicate canReplaceWithAirOrFluid;
    private final BlockPredicate canReplaceWithBarrier;
    public static final MapCodec<LakeFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockStateProvider.CODEC.fieldOf("fluid").forGetter((v0) -> {
            return v0.fluid();
        }), BlockStateProvider.CODEC.fieldOf("barrier").forGetter((v0) -> {
            return v0.barrier();
        }), BlockPredicate.CODEC.fieldOf("can_place_feature").forGetter((v0) -> {
            return v0.canPlaceFeature();
        }), BlockPredicate.CODEC.fieldOf("can_replace_with_air_or_fluid").forGetter((v0) -> {
            return v0.canReplaceWithAirOrFluid();
        }), BlockPredicate.CODEC.fieldOf("can_replace_with_barrier").forGetter((v0) -> {
            return v0.canReplaceWithBarrier();
        })).apply(i, LakeFeature::new);
    });
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.LakeFeature.toString():java.lang.String
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.LakeFeature.toString():java.lang.String");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.LakeFeature.hashCode():int
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.LakeFeature.hashCode():int");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.LakeFeature.equals(java.lang.Object):boolean
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.LakeFeature.equals(java.lang.Object):boolean");
    }

    public Holder<BlockStateProvider> fluid() {
        return this.fluid;
    }

    public Holder<BlockStateProvider> barrier() {
        return this.barrier;
    }

    public BlockPredicate canPlaceFeature() {
        return this.canPlaceFeature;
    }

    public BlockPredicate canReplaceWithAirOrFluid() {
        return this.canReplaceWithAirOrFluid;
    }

    public BlockPredicate canReplaceWithBarrier() {
        return this.canReplaceWithBarrier;
    }

    public LakeFeature(Holder<BlockStateProvider> fluid, Holder<BlockStateProvider> barrier, BlockPredicate canPlaceFeature, BlockPredicate canReplaceWithAirOrFluid, BlockPredicate canReplaceWithBarrier) {
        this.fluid = fluid;
        this.barrier = barrier;
        this.canPlaceFeature = canPlaceFeature;
        this.canReplaceWithAirOrFluid = canReplaceWithAirOrFluid;
        this.canReplaceWithBarrier = canReplaceWithBarrier;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<LakeFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, BlockPos origin) {
        if (origin.getY() <= level.getMinY() + 4) {
            return false;
        }
        BlockPos origin2 = origin.offset(-8, -4, -8);
        boolean[] grid = new boolean[2048];
        int spots = random.nextInt(4) + 4;
        for (int i = 0; i < spots; i++) {
            double xr = (random.nextDouble() * 6.0d) + 3.0d;
            double yr = (random.nextDouble() * 4.0d) + 2.0d;
            double zr = (random.nextDouble() * 6.0d) + 3.0d;
            double xp = (random.nextDouble() * ((16.0d - xr) - 2.0d)) + 1.0d + (xr / 2.0d);
            double yp = (random.nextDouble() * ((8.0d - yr) - 4.0d)) + 2.0d + (yr / 2.0d);
            double zp = (random.nextDouble() * ((16.0d - zr) - 2.0d)) + 1.0d + (zr / 2.0d);
            for (int xx = 1; xx < 15; xx++) {
                for (int zz = 1; zz < 15; zz++) {
                    for (int yy = 1; yy < 7; yy++) {
                        double xd = (xx - xp) / (xr / 2.0d);
                        double yd = (yy - yp) / (yr / 2.0d);
                        double zd = (zz - zp) / (zr / 2.0d);
                        double d = (xd * xd) + (yd * yd) + (zd * zd);
                        if (d < 1.0d) {
                            grid[(((xx * 16) + zz) * 8) + yy] = true;
                        }
                    }
                }
            }
        }
        BlockState fluid = this.fluid.value().getState(level, random, origin2);
        int xx2 = 0;
        while (xx2 < 16) {
            int zz2 = 0;
            while (zz2 < 16) {
                int yy2 = 0;
                while (yy2 < 8) {
                    boolean check = !grid[(((xx2 * 16) + zz2) * 8) + yy2] && ((xx2 < 15 && grid[((((xx2 + 1) * 16) + zz2) * 8) + yy2]) || ((xx2 > 0 && grid[((((xx2 - 1) * 16) + zz2) * 8) + yy2]) || ((zz2 < 15 && grid[((((xx2 * 16) + zz2) + 1) * 8) + yy2]) || ((zz2 > 0 && grid[(((xx2 * 16) + (zz2 - 1)) * 8) + yy2]) || ((yy2 < 7 && grid[((((xx2 * 16) + zz2) * 8) + yy2) + 1]) || (yy2 > 0 && grid[(((xx2 * 16) + zz2) * 8) + (yy2 - 1)]))))));
                    if (check) {
                        BlockPos offsetPos = origin2.offset(xx2, yy2, zz2);
                        BlockState blockState = level.getBlockState(offsetPos);
                        if (yy2 >= 4 && blockState.liquid()) {
                            return false;
                        }
                        if ((yy2 < 4 && !blockState.isSolid() && blockState != fluid) || !this.canPlaceFeature.test(level, offsetPos)) {
                            return false;
                        }
                    }
                    yy2++;
                }
                zz2++;
            }
            xx2++;
        }
        for (int xx3 = 0; xx3 < 16; xx3++) {
            for (int zz3 = 0; zz3 < 16; zz3++) {
                int yy3 = 0;
                while (yy3 < 8) {
                    if (grid[(((xx3 * 16) + zz3) * 8) + yy3]) {
                        BlockPos placePos = origin2.offset(xx3, yy3, zz3);
                        if (this.canReplaceWithAirOrFluid.test(level, placePos)) {
                            boolean placeAir = yy3 >= 4;
                            level.setBlock(placePos, placeAir ? AIR : fluid, 2);
                            if (placeAir) {
                                level.scheduleTick(placePos, AIR.getBlock(), 0);
                                markAboveForPostProcessing(level, placePos);
                            }
                        }
                    }
                    yy3++;
                }
            }
        }
        BlockState barrier = this.barrier.value().getState(level, random, origin2);
        if (!barrier.isAir()) {
            int xx4 = 0;
            while (xx4 < 16) {
                int zz4 = 0;
                while (zz4 < 16) {
                    int yy4 = 0;
                    while (yy4 < 8) {
                        boolean check2 = !grid[(((xx4 * 16) + zz4) * 8) + yy4] && ((xx4 < 15 && grid[((((xx4 + 1) * 16) + zz4) * 8) + yy4]) || ((xx4 > 0 && grid[((((xx4 - 1) * 16) + zz4) * 8) + yy4]) || ((zz4 < 15 && grid[((((xx4 * 16) + zz4) + 1) * 8) + yy4]) || ((zz4 > 0 && grid[(((xx4 * 16) + (zz4 - 1)) * 8) + yy4]) || ((yy4 < 7 && grid[((((xx4 * 16) + zz4) * 8) + yy4) + 1]) || (yy4 > 0 && grid[(((xx4 * 16) + zz4) * 8) + (yy4 - 1)]))))));
                        if (check2 && (yy4 < 4 || random.nextInt(2) != 0)) {
                            BlockPos offset = origin2.offset(xx4, yy4, zz4);
                            if (level.getBlockState(offset).isSolid() && this.canReplaceWithBarrier.test(level, offset)) {
                                BlockPos barrierPos = origin2.offset(xx4, yy4, zz4);
                                level.setBlock(barrierPos, barrier, 2);
                                markAboveForPostProcessing(level, barrierPos);
                            }
                        }
                        yy4++;
                    }
                    zz4++;
                }
                xx4++;
            }
        }
        if (fluid.getFluidState().is((TagKey) FluidTags.WATER)) {
            for (int xx5 = 0; xx5 < 16; xx5++) {
                for (int zz5 = 0; zz5 < 16; zz5++) {
                    BlockPos offset2 = origin2.offset(xx5, 4, zz5);
                    if (level.getBiome(offset2).value().shouldFreeze(level, offset2, false) && this.canReplaceWithAirOrFluid.test(level, offset2)) {
                        level.setBlock(offset2, Blocks.ICE.defaultBlockState(), 2);
                    }
                }
            }
            return true;
        }
        return true;
    }
}
