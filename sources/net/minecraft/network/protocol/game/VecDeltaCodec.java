package net.minecraft.network.protocol.game;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/VecDeltaCodec.class */
public class VecDeltaCodec {
    private static final double TRUNCATION_STEPS = 4096.0d;
    private Vec3 base = Vec3.ZERO;

    /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.network.protocol.game.VecDeltaCodec.tryEncode(net.minecraft.world.entity.PositionPath):net.minecraft.network.protocol.game.VecDelta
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
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public net.minecraft.network.protocol.game.VecDelta tryEncode(net.minecraft.world.entity.PositionPath r6) {
        /*
            r5 = this;
            r0 = r6
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r7
            r3 = -1
            r4 = r5
            r5 = 0
            r6 = r5
            java.lang.MatchException r5 = new java.lang.MatchException
            r6 = r5
            r7 = 0
            r8 = 0
            r6.<init>(r7, r8)
            throw r5
            r0 = r7
            net.minecraft.world.entity.PositionPath$Linear r0 = (net.minecraft.world.entity.PositionPath.Linear) r0
            r9 = r0
            r0 = r9
            net.minecraft.world.phys.Vec3 r0 = r0.endPosition()
            r11 = r0
            r0 = r11
            r10 = r0
            r0 = r5
            r1 = r10
            net.minecraft.network.protocol.game.VecDelta r0 = r0.tryEncode(r1)
            goto L8a
            r1 = r7
            net.minecraft.world.entity.PositionPath$Stepped r1 = (net.minecraft.world.entity.PositionPath.Stepped) r1
            r11 = r1
            r1 = r11
            net.minecraft.world.phys.Vec3 r1 = r1.endPosition()
            r14 = r1
            r1 = r11
            java.util.List r1 = r1.steps()
            r14 = r1
            r1 = r14
            r12 = r1
            r1 = r11
            boolean r1 = r1.startImmediately()
            r14 = r1
            r1 = r14
            r15 = r1
            r1 = 1
            if (r1 == 0) goto L7a
            r1 = r14
            r13 = r1
            goto L7f
            r1 = 2
            r8 = r1
            goto L5
            r1 = r5
            r2 = r12
            r3 = r13
            net.minecraft.network.protocol.game.VecDelta$Stepped r1 = net.minecraft.network.protocol.game.VecDelta.Stepped.tryEncode(r1, r2, r3)
            goto L8a
            return r0
            r7 = r-1
            java.lang.MatchException r-1 = new java.lang.MatchException
            r1 = move-exception
            r2 = r7
            java.lang.String r2 = r2.toString()
            r3 = r7
            r1.<init>(r2, r3)
            throw r0
            r0 = 1
            r8 = r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.network.protocol.game.VecDeltaCodec.tryEncode(net.minecraft.world.entity.PositionPath):net.minecraft.network.protocol.game.VecDelta");
    }

    @VisibleForTesting
    static long encode(final double input) {
        return Math.round(input * TRUNCATION_STEPS);
    }

    @VisibleForTesting
    static double decode(final long v) {
        return v / TRUNCATION_STEPS;
    }

    public static double encodingPrecisionLoss(final double d) {
        return decode(encode(d)) - d;
    }

    public static boolean isDeltaTooBig(final long xa, final long ya, final long za) {
        return xa < -32768 || xa > 32767 || ya < -32768 || ya > 32767 || za < -32768 || za > 32767;
    }

    public Vec3 decode(final long xa, final long ya, final long za) {
        if (xa == 0 && ya == 0 && za == 0) {
            return this.base;
        }
        double x = xa == 0 ? this.base.x : decode(encode(this.base.x) + xa);
        double y = ya == 0 ? this.base.y : decode(encode(this.base.y) + ya);
        double z = za == 0 ? this.base.z : decode(encode(this.base.z) + za);
        return new Vec3(x, y, z);
    }

    public VecDelta tryEncode(final Vec3 pos) {
        long xa = encodeX(pos);
        long ya = encodeY(pos);
        long za = encodeZ(pos);
        if (isDeltaTooBig(xa, ya, za)) {
            return null;
        }
        return new VecDelta.Linear((short) xa, (short) ya, (short) za);
    }

    public long encodeX(final Vec3 pos) {
        return encode(pos.x) - encode(this.base.x);
    }

    public long encodeY(final Vec3 pos) {
        return encode(pos.y) - encode(this.base.y);
    }

    public long encodeZ(final Vec3 pos) {
        return encode(pos.z) - encode(this.base.z);
    }

    public Vec3 delta(final Vec3 pos) {
        return pos.subtract(this.base);
    }

    public void setBase(final Vec3 base) {
        this.base = base;
    }

    public Vec3 getBase() {
        return this.base;
    }
}
