package net.minecraft.core;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/* loaded from: client (1).jar:net/minecraft/core/CompositeDirection.class */
public final class CompositeDirection extends Record implements Directional {
    private final Set<Direction> directions;
    private final Vec3i step;
    public static final CompositeDirection NORTH = new CompositeDirection(Direction.NORTH);
    public static final CompositeDirection EAST = new CompositeDirection(Direction.EAST);
    public static final CompositeDirection SOUTH = new CompositeDirection(Direction.SOUTH);
    public static final CompositeDirection WEST = new CompositeDirection(Direction.WEST);
    public static final CompositeDirection NORTH_EAST = NORTH.compose(EAST);
    public static final CompositeDirection SOUTH_EAST = SOUTH.compose(EAST);
    public static final CompositeDirection SOUTH_WEST = SOUTH.compose(WEST);
    public static final CompositeDirection NORTH_WEST = NORTH.compose(WEST);
    public static final CompositeDirection UP = new CompositeDirection(Direction.UP);
    public static final CompositeDirection NORTH_UP = NORTH.compose(UP);
    public static final CompositeDirection EAST_UP = EAST.compose(UP);
    public static final CompositeDirection SOUTH_UP = SOUTH.compose(UP);
    public static final CompositeDirection WEST_UP = WEST.compose(UP);
    public static final CompositeDirection NORTH_EAST_UP = NORTH_EAST.compose(UP);
    public static final CompositeDirection SOUTH_EAST_UP = SOUTH_EAST.compose(UP);
    public static final CompositeDirection SOUTH_WEST_UP = SOUTH_WEST.compose(UP);
    public static final CompositeDirection NORTH_WEST_UP = NORTH_WEST.compose(UP);
    public static final CompositeDirection DOWN = new CompositeDirection(Direction.DOWN);
    public static final CompositeDirection NORTH_DOWN = NORTH.compose(DOWN);
    public static final CompositeDirection EAST_DOWN = EAST.compose(DOWN);
    public static final CompositeDirection SOUTH_DOWN = SOUTH.compose(DOWN);
    public static final CompositeDirection WEST_DOWN = WEST.compose(DOWN);
    public static final CompositeDirection NORTH_EAST_DOWN = NORTH_EAST.compose(DOWN);
    public static final CompositeDirection SOUTH_EAST_DOWN = SOUTH_EAST.compose(DOWN);
    public static final CompositeDirection SOUTH_WEST_DOWN = SOUTH_WEST.compose(DOWN);
    public static final CompositeDirection NORTH_WEST_DOWN = NORTH_WEST.compose(DOWN);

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.CompositeDirection.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.CompositeDirection.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.CompositeDirection.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.CompositeDirection.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.CompositeDirection.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.CompositeDirection.equals(java.lang.Object):boolean");
    }

    public Set<Direction> directions() {
        return this.directions;
    }

    public Vec3i step() {
        return this.step;
    }

    public CompositeDirection(Set<Direction> directions, Vec3i step) {
        if (!directions.isEmpty()) {
            this.directions = directions;
            this.step = step;
            return;
        }
        throw new IllegalArgumentException("Directions cannot be empty");
    }

    /* JADX WARN: Illegal instructions before constructor call */
    @com.google.common.annotations.VisibleForTesting
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    CompositeDirection(final net.minecraft.core.Direction... r9) {
        /*
            r8 = this;
            r0 = r9
            java.util.List r0 = java.util.Arrays.asList(r0)
            com.google.common.collect.ImmutableSet r0 = com.google.common.collect.Sets.immutableEnumSet(r0)
            r10 = r0
            r0 = 0
            r11 = r0
            r0 = 0
            r12 = r0
            r0 = 0
            r13 = r0
            r0 = r10
            java.util.Iterator r0 = r0.iterator()
            r14 = r0
        L18:
            r0 = r14
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L4d
            r0 = r14
            java.lang.Object r0 = r0.next()
            net.minecraft.core.Direction r0 = (net.minecraft.core.Direction) r0
            r15 = r0
            r0 = r11
            r1 = r15
            int r1 = r1.getStepX()
            int r0 = r0 + r1
            r11 = r0
            r0 = r12
            r1 = r15
            int r1 = r1.getStepY()
            int r0 = r0 + r1
            r12 = r0
            r0 = r13
            r1 = r15
            int r1 = r1.getStepZ()
            int r0 = r0 + r1
            r13 = r0
            goto L18
        L4d:
            r0 = r8
            r1 = r10
            net.minecraft.core.Vec3i r2 = new net.minecraft.core.Vec3i
            r3 = r2
            r4 = r11
            r5 = r12
            r6 = r13
            r3.<init>(r4, r5, r6)
            r0.<init>(r1, r2)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.CompositeDirection.<init>(net.minecraft.core.Direction[]):void");
    }

    public CompositeDirection compose(final CompositeDirection other) {
        Set<Direction> newDirections = EnumSet.copyOf((Collection) this.directions);
        newDirections.addAll(other.directions);
        Vec3i step = new Vec3i(getStepX(), getStepY(), getStepZ());
        Vec3i additionalStep = other.getStep();
        step.setX(step.getX() + additionalStep.getX()).setY(step.getY() + additionalStep.getY()).setZ(step.getZ() + additionalStep.getZ());
        return new CompositeDirection(Sets.immutableEnumSet(newDirections), step);
    }

    @Override // net.minecraft.core.Directional
    public int getStepX() {
        return this.step.getX();
    }

    @Override // net.minecraft.core.Directional
    public int getStepY() {
        return this.step.getY();
    }

    @Override // net.minecraft.core.Directional
    public int getStepZ() {
        return this.step.getZ();
    }

    @Override // net.minecraft.core.Directional
    public Vec3i getStep() {
        return this.step;
    }

    /* loaded from: client (1).jar:net/minecraft/core/CompositeDirection$Direction8.class */
    public enum Direction8 implements Directional {
        NORTH(CompositeDirection.NORTH),
        NORTH_EAST(CompositeDirection.NORTH_EAST),
        EAST(CompositeDirection.EAST),
        SOUTH_EAST(CompositeDirection.SOUTH_EAST),
        SOUTH(CompositeDirection.SOUTH),
        SOUTH_WEST(CompositeDirection.SOUTH_WEST),
        WEST(CompositeDirection.WEST),
        NORTH_WEST(CompositeDirection.NORTH_WEST);
        
        private final CompositeDirection compositeDirection;

        Direction8(final CompositeDirection compositeDirection) {
            this.compositeDirection = compositeDirection;
        }

        public Set<Direction> getDirections() {
            return this.compositeDirection.directions();
        }

        @Override // net.minecraft.core.Directional
        public int getStepX() {
            return this.compositeDirection.getStepX();
        }

        @Override // net.minecraft.core.Directional
        public int getStepY() {
            return this.compositeDirection.getStepY();
        }

        @Override // net.minecraft.core.Directional
        public int getStepZ() {
            return this.compositeDirection.getStepZ();
        }

        @Override // net.minecraft.core.Directional
        public Vec3i getStep() {
            return this.compositeDirection.getStep();
        }
    }
}
