package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer.class */
public abstract class FoliagePlacer {
    public static final Codec<FoliagePlacer> CODEC = BuiltInRegistries.FOLIAGE_PLACER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    protected final IntProvider radius;
    protected final IntProvider offset;

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer$FoliageSetter.class */
    public interface FoliageSetter {
        void set(final BlockPos pos, final BlockState state);

        boolean isSet(final BlockPos pos);
    }

    protected abstract FoliagePlacerType<?> type();

    protected abstract void createFoliage(final WorldGenLevel level, final FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final int treeHeight, final FoliageAttachment foliageAttachment, final int foliageHeight, final int leafRadius, final int offset);

    public abstract int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree);

    protected abstract boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk);

    /* JADX INFO: Access modifiers changed from: protected */
    public static <P extends FoliagePlacer> Products.P2<RecordCodecBuilder.Mu<P>, IntProvider, IntProvider> foliagePlacerParts(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group(IntProviders.codec(0, 16).fieldOf("radius").forGetter(p -> {
            return p.radius;
        }), IntProviders.codec(0, 16).fieldOf("offset").forGetter(p2 -> {
            return p2.offset;
        }));
    }

    public FoliagePlacer(final IntProvider radius, final IntProvider offset) {
        this.radius = radius;
        this.offset = offset;
    }

    public void createFoliage(final WorldGenLevel level, final FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final int treeHeight, final FoliageAttachment foliageAttachment, final int foliageHeight, final int leafRadius) {
        createFoliage(level, foliageSetter, random, tree, treeHeight, foliageAttachment, foliageHeight, leafRadius, offset(random));
    }

    public int foliageRadius(final RandomSource random, final int trunkHeight) {
        return this.radius.sample(random);
    }

    private int offset(final RandomSource random) {
        return this.offset.sample(random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean shouldSkipLocationSigned(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
        int minDx;
        int minDz;
        if (doubleTrunk) {
            minDx = Math.min(Math.abs(dx), Math.abs(dx - 1));
            minDz = Math.min(Math.abs(dz), Math.abs(dz - 1));
        } else {
            minDx = Math.abs(dx);
            minDz = Math.abs(dz);
        }
        return shouldSkipLocation(random, minDx, y, minDz, currentRadius, doubleTrunk);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void placeLeavesRow(final WorldGenLevel level, final FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final BlockPos origin, final int currentRadius, final int y, final boolean doubleTrunk) {
        int offset = doubleTrunk ? 1 : 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -currentRadius; dx <= currentRadius + offset; dx++) {
            for (int dz = -currentRadius; dz <= currentRadius + offset; dz++) {
                if (!shouldSkipLocationSigned(random, dx, y, dz, currentRadius, doubleTrunk)) {
                    pos.setWithOffset(origin, dx, y, dz);
                    tryPlaceLeaf(level, foliageSetter, random, tree, pos);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void placeLeavesRowWithHangingLeavesBelow(final WorldGenLevel level, final FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final BlockPos origin, final int currentRadius, final int y, final boolean doubleTrunk, final float hangingLeavesChance, final float hangingLeavesExtensionChance) {
        placeLeavesRow(level, foliageSetter, random, tree, origin, currentRadius, y, doubleTrunk);
        int offset = doubleTrunk ? 1 : 0;
        BlockPos logPos = origin.below();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction alongEdge = it.next();
            Direction toEdge = alongEdge.getClockWise();
            int offsetToEdge = toEdge.getAxisDirection() == Direction.AxisDirection.POSITIVE ? currentRadius + offset : currentRadius;
            pos.setWithOffset(origin, 0, y - 1, 0).move(toEdge, offsetToEdge).move(alongEdge, -currentRadius);
            int offsetAlongEdge = -currentRadius;
            while (offsetAlongEdge < currentRadius + offset) {
                boolean leavesAbove = foliageSetter.isSet(pos.move(Direction.UP));
                pos.move(Direction.DOWN);
                if (leavesAbove && tryPlaceExtension(level, foliageSetter, random, tree, hangingLeavesChance, logPos, pos)) {
                    pos.move(Direction.DOWN);
                    tryPlaceExtension(level, foliageSetter, random, tree, hangingLeavesExtensionChance, logPos, pos);
                    pos.move(Direction.UP);
                }
                offsetAlongEdge++;
                pos.move(alongEdge);
            }
        }
    }

    private static boolean tryPlaceExtension(final WorldGenLevel level, final FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final float chance, final BlockPos logPos, final BlockPos.MutableBlockPos pos) {
        if (pos.distManhattan(logPos) >= 7 || random.nextFloat() > chance) {
            return false;
        }
        return tryPlaceLeaf(level, foliageSetter, random, tree, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean tryPlaceLeaf(final WorldGenLevel level, final FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final BlockPos pos) {
        boolean isPersistent = level.isStateAtPosition(pos, state -> {
            return ((Boolean) state.getValueOrElse(BlockStateProperties.PERSISTENT, false)).booleanValue();
        });
        if (isPersistent || !TreeFeature.validTreePos(level, pos)) {
            return false;
        }
        BlockState foliageState = tree.foliageProvider().value().getState(level, random, pos);
        if (foliageState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            foliageState = foliageState.setValue(BlockStateProperties.WATERLOGGED, Boolean.valueOf(level.isFluidAtPosition(pos, fluidState -> {
                return fluidState.isSourceOfType(Fluids.WATER);
            })));
        }
        foliageSetter.set(pos, foliageState);
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer$FoliageAttachment.class */
    public static final class FoliageAttachment extends Record {
        private final BlockPos pos;
        private final int radiusOffsetXZ;
        private final int foliageHeightOffset;
        private final int sizeX;
        private final int sizeZ;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.equals(java.lang.Object):boolean");
        }

        public FoliageAttachment(BlockPos pos, int radiusOffsetXZ, int foliageHeightOffset, int sizeX, int sizeZ) {
            this.pos = pos;
            this.radiusOffsetXZ = radiusOffsetXZ;
            this.foliageHeightOffset = foliageHeightOffset;
            this.sizeX = sizeX;
            this.sizeZ = sizeZ;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public int radiusOffsetXZ() {
            return this.radiusOffsetXZ;
        }

        public int foliageHeightOffset() {
            return this.foliageHeightOffset;
        }

        public int sizeX() {
            return this.sizeX;
        }

        public int sizeZ() {
            return this.sizeZ;
        }

        /* JADX WARN: Illegal instructions before constructor call */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public FoliageAttachment(final net.minecraft.core.BlockPos r7, final int r8, final boolean r9) {
            /*
                r6 = this;
                r0 = r9
                if (r0 == 0) goto L8
                r0 = 2
                goto L9
            L8:
                r0 = 1
            L9:
                r10 = r0
                r0 = r6
                r1 = r7
                r2 = r8
                r3 = r10
                r4 = r10
                r0.<init>(r1, r2, r3, r4)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment.<init>(net.minecraft.core.BlockPos, int, boolean):void");
        }

        public FoliageAttachment(final BlockPos pos, final int radiusOffsetXZ, final int sizeX, final int sizeZ) {
            this(pos, radiusOffsetXZ, 0, sizeX, sizeZ);
        }

        public boolean doubleTrunk() {
            return this.sizeX == 2 && this.sizeZ == 2;
        }
    }
}
