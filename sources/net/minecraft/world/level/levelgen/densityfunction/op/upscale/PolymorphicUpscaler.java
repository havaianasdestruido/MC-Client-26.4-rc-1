package net.minecraft.world.level.levelgen.densityfunction.op.upscale;

import java.lang.invoke.MethodHandles;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/op/upscale/PolymorphicUpscaler.class */
public final class PolymorphicUpscaler extends Record implements Upscaler {
    private final UpscaleFunction.Mode modeX;
    private final UpscaleFunction.Mode modeY;
    private final UpscaleFunction.Mode modeZ;
    private final int sampleCountX;
    private final int sampleCountY;
    private final int sampleCountZ;
    private final int sampleStrideY;
    private final int sampleStrideZ;
    private final int sampleStrideX;
    private final int cellSizeX;
    private final int cellSizeY;
    private final int cellSizeZ;
    private final float cellSizeYInv;
    private final float cellSizeZInv;
    private final Upscaler.Coefficients[] coefficientsX;
    private final Upscaler.Coefficients[] coefficientsY;
    private final Upscaler.Coefficients[] coefficientsZ;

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.densityfunction.op.upscale.PolymorphicUpscaler.toString():java.lang.String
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
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.densityfunction.op.upscale.PolymorphicUpscaler.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.densityfunction.op.upscale.PolymorphicUpscaler.hashCode():int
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
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.densityfunction.op.upscale.PolymorphicUpscaler.hashCode():int");
    }

    public PolymorphicUpscaler(UpscaleFunction.Mode modeX, UpscaleFunction.Mode modeY, UpscaleFunction.Mode modeZ, int sampleCountX, int sampleCountY, int sampleCountZ, int sampleStrideY, int sampleStrideZ, int sampleStrideX, int cellSizeX, int cellSizeY, int cellSizeZ, float cellSizeYInv, float cellSizeZInv, Upscaler.Coefficients[] coefficientsX, Upscaler.Coefficients[] coefficientsY, Upscaler.Coefficients[] coefficientsZ) {
        this.modeX = modeX;
        this.modeY = modeY;
        this.modeZ = modeZ;
        this.sampleCountX = sampleCountX;
        this.sampleCountY = sampleCountY;
        this.sampleCountZ = sampleCountZ;
        this.sampleStrideY = sampleStrideY;
        this.sampleStrideZ = sampleStrideZ;
        this.sampleStrideX = sampleStrideX;
        this.cellSizeX = cellSizeX;
        this.cellSizeY = cellSizeY;
        this.cellSizeZ = cellSizeZ;
        this.cellSizeYInv = cellSizeYInv;
        this.cellSizeZInv = cellSizeZInv;
        this.coefficientsX = coefficientsX;
        this.coefficientsY = coefficientsY;
        this.coefficientsZ = coefficientsZ;
    }

    public UpscaleFunction.Mode modeX() {
        return this.modeX;
    }

    public UpscaleFunction.Mode modeY() {
        return this.modeY;
    }

    public UpscaleFunction.Mode modeZ() {
        return this.modeZ;
    }

    public int sampleCountX() {
        return this.sampleCountX;
    }

    public int sampleCountY() {
        return this.sampleCountY;
    }

    public int sampleCountZ() {
        return this.sampleCountZ;
    }

    public int sampleStrideY() {
        return this.sampleStrideY;
    }

    public int sampleStrideZ() {
        return this.sampleStrideZ;
    }

    public int sampleStrideX() {
        return this.sampleStrideX;
    }

    public int cellSizeX() {
        return this.cellSizeX;
    }

    public int cellSizeY() {
        return this.cellSizeY;
    }

    public int cellSizeZ() {
        return this.cellSizeZ;
    }

    public float cellSizeYInv() {
        return this.cellSizeYInv;
    }

    public float cellSizeZInv() {
        return this.cellSizeZInv;
    }

    public Upscaler.Coefficients[] coefficientsX() {
        return this.coefficientsX;
    }

    public Upscaler.Coefficients[] coefficientsY() {
        return this.coefficientsY;
    }

    public Upscaler.Coefficients[] coefficientsZ() {
        return this.coefficientsZ;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public PolymorphicUpscaler(final net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler.Parameters r21) {
        /*
            r20 = this;
            r0 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r0 = r0.modeX()
            int r0 = r0.sampleCount()
            r22 = r0
            r0 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r0 = r0.modeY()
            int r0 = r0.sampleCount()
            r23 = r0
            r0 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r0 = r0.modeZ()
            int r0 = r0.sampleCount()
            r24 = r0
            r0 = r20
            r1 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r1 = r1.modeX()
            r2 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r2 = r2.modeY()
            r3 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r3 = r3.modeZ()
            r4 = r22
            r5 = r23
            r6 = r24
            r7 = 1
            r8 = r23
            r9 = r24
            r10 = r23
            int r9 = r9 * r10
            r10 = r21
            int r10 = r10.cellSizeX()
            r11 = r21
            int r11 = r11.cellSizeY()
            r12 = r21
            int r12 = r12.cellSizeZ()
            r13 = 1065353216(0x3f800000, float:1.0)
            r14 = r21
            int r14 = r14.cellSizeY()
            float r14 = (float) r14
            float r13 = r13 / r14
            r14 = 1065353216(0x3f800000, float:1.0)
            r15 = r21
            int r15 = r15.cellSizeZ()
            float r15 = (float) r15
            float r14 = r14 / r15
            r15 = r21
            int r15 = r15.cellSizeX()
            r16 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r16 = r16.modeX()
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler$Coefficients[] r15 = net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler.Coefficients.computeTable(r15, r16)
            r16 = r21
            int r16 = r16.cellSizeY()
            r17 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r17 = r17.modeY()
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler$Coefficients[] r16 = net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler.Coefficients.computeTable(r16, r17)
            r17 = r21
            int r17 = r17.cellSizeZ()
            r18 = r21
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction$Mode r18 = r18.modeZ()
            net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler$Coefficients[] r17 = net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler.Coefficients.computeTable(r17, r18)
            r0.<init>(r1, r2, r3, r4, r5, r6, r7, r8, r9, r10, r11, r12, r13, r14, r15, r16, r17)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.densityfunction.op.upscale.PolymorphicUpscaler.<init>(net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler$Parameters):void");
    }

    public Upscaler makeMonomorphicDelegate() {
        return new Upscaler.Delegate(this).makeMonomorphic(MethodHandles.lookup());
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler
    public void doUpscale(final Upscaler.AxisPlan x, final Upscaler.AxisPlan y, final Upscaler.AxisPlan z, final DensityBuffer outputBuffer, final DensityVolume outputVolume, final DensityBuffer cellBuffer, final DensityVolume cellVolume) {
        if (x.mode() != this.modeX || y.mode() != this.modeY || z.mode() != this.modeZ || x.cellSize() != this.cellSizeX || y.cellSize() != this.cellSizeY || z.cellSize() != this.cellSizeZ) {
            throw new IllegalArgumentException("Axis plans " + String.valueOf(x) + ", " + String.valueOf(y) + ", " + String.valueOf(z) + " are not supported for " + String.valueOf(this));
        }
        float[] samples = new float[this.sampleCountX * this.sampleCountY * this.sampleCountZ];
        float[] scratchSamplesX = new float[this.sampleStrideX];
        float[] scratchSamplesZ = new float[this.sampleStrideZ];
        for (int cellZ = 0; cellZ < z.cellOutputCount(); cellZ++) {
            int cellOutputZ = z.minCellOutput() + (cellZ * this.cellSizeZ);
            for (int cellX = 0; cellX < x.cellOutputCount(); cellX++) {
                int cellOutputX = x.minCellOutput() + (cellX * this.cellSizeX);
                for (int sampleOffsetX = 0; sampleOffsetX < this.sampleCountX; sampleOffsetX++) {
                    int sampleX = Math.min(cellX + sampleOffsetX, cellVolume.sizeX() - 1);
                    for (int sampleOffsetZ = 0; sampleOffsetZ < this.sampleCountZ; sampleOffsetZ++) {
                        int sampleZ = Math.min(cellZ + sampleOffsetZ, cellVolume.sizeZ() - 1);
                        for (int sampleOffsetY = 0; sampleOffsetY < this.sampleCountY; sampleOffsetY++) {
                            int sampleY = Math.min(sampleOffsetY, cellVolume.sizeY() - 1);
                            samples[(sampleOffsetX * this.sampleStrideX) + (sampleOffsetY * this.sampleStrideY) + (sampleOffsetZ * this.sampleStrideZ)] = cellBuffer.get(cellVolume.indexUnchecked(sampleX, sampleY, sampleZ));
                        }
                    }
                }
                fillCell(outputBuffer, outputVolume, cellOutputX, y.minCellOutput(), cellOutputZ, samples, scratchSamplesX, scratchSamplesZ);
                for (int cellY = 1; cellY < y.cellOutputCount(); cellY++) {
                    int cellOutputY = y.minCellOutput() + (cellY * this.cellSizeY);
                    int newSampleOffsetY = this.sampleCountY - 1;
                    int newSampleY = Math.min(cellY + newSampleOffsetY, cellVolume.sizeY() - 1);
                    for (int sampleOffsetX2 = 0; sampleOffsetX2 < this.sampleCountX; sampleOffsetX2++) {
                        int sampleX2 = Math.min(cellX + sampleOffsetX2, cellVolume.sizeX() - 1);
                        for (int sampleOffsetZ2 = 0; sampleOffsetZ2 < this.sampleCountZ; sampleOffsetZ2++) {
                            int sampleZ2 = Math.min(cellZ + sampleOffsetZ2, cellVolume.sizeZ() - 1);
                            int sampleColumnIndex = (sampleOffsetX2 * this.sampleStrideX) + (sampleOffsetZ2 * this.sampleStrideZ);
                            for (int sampleOffsetY2 = 1; sampleOffsetY2 < this.sampleCountY; sampleOffsetY2++) {
                                int sampleIndex = sampleColumnIndex + (sampleOffsetY2 * this.sampleStrideY);
                                samples[sampleIndex - this.sampleStrideY] = samples[sampleIndex];
                            }
                            samples[sampleColumnIndex + (newSampleOffsetY * this.sampleStrideY)] = cellBuffer.get(cellVolume.indexUnchecked(sampleX2, newSampleY, sampleZ2));
                        }
                    }
                    fillCell(outputBuffer, outputVolume, cellOutputX, cellOutputY, cellOutputZ, samples, scratchSamplesX, scratchSamplesZ);
                }
            }
        }
    }

    private void fillCell(final DensityBuffer outputBuffer, final DensityVolume outputVolume, final int cellOutputX, final int cellOutputY, final int cellOutputZ, final float[] samples, final float[] scratchSamplesX, final float[] scratchSamplesZ) {
        int x0 = this.cellSizeX == 1 ? 0 : Math.max(0, -cellOutputX);
        int y0 = this.cellSizeY == 1 ? 0 : Math.max(0, -cellOutputY);
        int z0 = this.cellSizeZ == 1 ? 0 : Math.max(0, -cellOutputZ);
        int x1 = this.cellSizeX == 1 ? 0 : Math.min(this.cellSizeX, outputVolume.sizeX() - cellOutputX) - 1;
        int y1 = this.cellSizeY == 1 ? 0 : Math.min(this.cellSizeY, outputVolume.sizeY() - cellOutputY) - 1;
        int z1 = this.cellSizeZ == 1 ? 0 : Math.min(this.cellSizeZ, outputVolume.sizeZ() - cellOutputZ) - 1;
        int strideX = outputVolume.strideX();
        int strideZ = outputVolume.strideZ();
        int outputIndex = outputVolume.indexUnchecked(cellOutputX + x0, cellOutputY + y0, cellOutputZ + z0);
        for (int x = x0; x <= x1; x++) {
            Upscaler.Coefficients coefficientsX = this.coefficientsX[x];
            for (int i = 0; i < this.sampleStrideX; i++) {
                scratchSamplesX[i] = coefficientsX.multiply(samples, i, this.sampleStrideX);
            }
            fillCellZy(outputBuffer, scratchSamplesX, scratchSamplesZ, z0, z1, y0, y1, outputIndex, strideZ);
            outputIndex += strideX;
        }
    }

    private void fillCellZy(final DensityBuffer outputBuffer, final float[] samples, final float[] scratchSamplesZ, final int z0, final int z1, final int y0, final int y1, int outputIndex, final int strideZ) {
        if (this.modeZ == UpscaleFunction.Mode.INTERPOLATE_LINEAR && this.modeY == UpscaleFunction.Mode.NEAREST_NEIGHBOR) {
            float v0 = samples[0];
            float v1 = samples[1];
            float valueStep = (v1 - v0) * this.cellSizeZInv;
            for (int z = z0; z <= z1; z++) {
                scratchSamplesZ[0] = v0 + (valueStep * z);
                fillCellY(outputBuffer, scratchSamplesZ, y0, y1, outputIndex);
                outputIndex += strideZ;
            }
            return;
        }
        for (int z2 = z0; z2 <= z1; z2++) {
            Upscaler.Coefficients coefficientsZ = this.coefficientsZ[z2];
            for (int i = 0; i < this.sampleStrideZ; i++) {
                scratchSamplesZ[i] = coefficientsZ.multiply(samples, i, this.sampleStrideZ);
            }
            fillCellY(outputBuffer, scratchSamplesZ, y0, y1, outputIndex);
            outputIndex += strideZ;
        }
    }

    private void fillCellY(final DensityBuffer outputBuffer, final float[] samples, final int y0, final int y1, int outputIndex) {
        if (this.modeY == UpscaleFunction.Mode.NEAREST_NEIGHBOR) {
            float value = samples[0];
            for (int y = y0; y <= y1; y++) {
                int i = outputIndex;
                outputIndex++;
                outputBuffer.set(i, value);
            }
        } else if (this.modeY == UpscaleFunction.Mode.INTERPOLATE_LINEAR) {
            float v0 = samples[0];
            float v1 = samples[this.sampleStrideY];
            float valueStep = (v1 - v0) * this.cellSizeYInv;
            for (int y2 = y0; y2 <= y1; y2++) {
                int i2 = outputIndex;
                outputIndex++;
                outputBuffer.set(i2, v0 + (valueStep * y2));
            }
        } else {
            for (int y3 = y0; y3 <= y1; y3++) {
                int i3 = outputIndex;
                outputIndex++;
                outputBuffer.set(i3, this.coefficientsY[y3].multiply(samples, 0, this.sampleStrideY));
            }
        }
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler
    public float upscaleValue(final int xInCell, final int yInCell, final int zInCell, final DensityBuffer cellBuffer) {
        if (cellBuffer.size() != this.sampleCountX * this.sampleCountY * this.sampleCountZ) {
            throw new IllegalArgumentException("Buffer had wrong size: " + cellBuffer.size() + " for " + this.sampleCountX + "x" + this.sampleCountY + "x" + this.sampleCountZ + " samples");
        }
        Upscaler.Coefficients coefficientsX = this.coefficientsX[xInCell];
        float[] samplesX = new float[this.sampleStrideX];
        for (int i = 0; i < this.sampleStrideX; i++) {
            samplesX[i] = coefficientsX.multiply(cellBuffer.asArrayUnsafe(), i, this.sampleStrideX);
        }
        Upscaler.Coefficients coefficientsZ = this.coefficientsZ[zInCell];
        float[] samplesZ = new float[this.sampleStrideZ];
        for (int i2 = 0; i2 < this.sampleStrideZ; i2++) {
            samplesZ[i2] = coefficientsZ.multiply(samplesX, i2, this.sampleStrideZ);
        }
        return this.coefficientsY[yInCell].multiply(samplesZ, 0, this.sampleStrideY);
    }

    public boolean equals(final Object obj) {
        throw new UnsupportedOperationException();
    }
}
