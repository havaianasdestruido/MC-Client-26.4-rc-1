package net.minecraft.client.renderer.block.dispatch.multipart;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/multipart/MultiPartModel.class */
public class MultiPartModel implements BlockStateModel {
    private final SharedBakedState shared;
    private final BlockState blockState;
    private List<BlockStateModel> models;

    private MultiPartModel(final SharedBakedState shared, final BlockState blockState) {
        this.shared = shared;
        this.blockState = blockState;
    }

    @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel
    public Material.Baked particleMaterial() {
        return this.shared.particleMaterial;
    }

    @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel
    public int materialFlags() {
        return this.shared.materialFlags;
    }

    @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel
    public void collectParts(final RandomSource random, final List<BlockStateModelPart> output) {
        if (this.models == null) {
            this.models = this.shared.selectModels(this.blockState);
        }
        long seed = random.nextLong();
        for (BlockStateModel model : this.models) {
            random.setSeed(seed);
            model.collectParts(random, output);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/multipart/MultiPartModel$Selector.class */
    public static final class Selector<T> extends Record {
        private final Predicate<BlockState> condition;
        private final T model;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector.equals(java.lang.Object):boolean");
        }

        public Selector(Predicate<BlockState> condition, T model) {
            this.condition = condition;
            this.model = model;
        }

        public Predicate<BlockState> condition() {
            return this.condition;
        }

        public T model() {
            return this.model;
        }

        public <S> Selector<S> with(final S newModel) {
            return new Selector<>(this.condition, newModel);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/multipart/MultiPartModel$SharedBakedState.class */
    public static final class SharedBakedState {
        private final List<Selector<BlockStateModel>> selectors;
        private final Material.Baked particleMaterial;
        private final int materialFlags;
        private final Map<BitSet, List<BlockStateModel>> subsets = new ConcurrentHashMap();

        private static BlockStateModel getFirstModel(final List<Selector<BlockStateModel>> selectors) {
            if (selectors.isEmpty()) {
                throw new IllegalArgumentException("Model must have at least one selector");
            }
            return (BlockStateModel) ((Selector) selectors.getFirst()).model();
        }

        private static int computeMaterialFlags(final List<Selector<BlockStateModel>> selectors) {
            int flags = 0;
            for (Selector<BlockStateModel> selector : selectors) {
                flags |= ((Selector) selector).model.materialFlags();
            }
            return flags;
        }

        public SharedBakedState(final List<Selector<BlockStateModel>> selectors) {
            this.selectors = selectors;
            BlockStateModel firstModel = getFirstModel(selectors);
            this.particleMaterial = firstModel.particleMaterial();
            this.materialFlags = computeMaterialFlags(selectors);
        }

        public List<BlockStateModel> selectModels(final BlockState state) {
            BitSet selectedModels = new BitSet();
            for (int i = 0; i < this.selectors.size(); i++) {
                if (((Selector) this.selectors.get(i)).condition.test(state)) {
                    selectedModels.set(i);
                }
            }
            return this.subsets.computeIfAbsent(selectedModels, selected -> {
                ImmutableList.Builder<BlockStateModel> result = ImmutableList.builder();
                for (int i2 = 0; i2 < this.selectors.size(); i2++) {
                    if (selected.get(i2)) {
                        result.add(((Selector) this.selectors.get(i2)).model);
                    }
                }
                return result.build();
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/multipart/MultiPartModel$Unbaked.class */
    public static class Unbaked implements BlockStateModel.UnbakedRoot {
        private final List<Selector<BlockStateModel.Unbaked>> selectors;
        private final ModelBaker.SharedOperationKey<SharedBakedState> sharedStateKey = new ModelBaker.SharedOperationKey<SharedBakedState>(this) { // from class: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.1
            final /* synthetic */ Unbaked this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // net.minecraft.client.resources.model.ModelBaker.SharedOperationKey
            public SharedBakedState compute(final ModelBaker modelBakery) {
                ImmutableList.Builder<Selector<BlockStateModel>> selectors = ImmutableList.builderWithExpectedSize(this.this$0.selectors.size());
                for (Selector<BlockStateModel.Unbaked> selector : this.this$0.selectors) {
                    selectors.add(selector.with(((Selector) selector).model.bake(modelBakery)));
                }
                return new SharedBakedState(selectors.build());
            }
        };

        public Unbaked(final List<Selector<BlockStateModel.Unbaked>> selectors) {
            this.selectors = selectors;
        }

        @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot
        public Object visualEqualityGroup(final BlockState blockState) {
            IntArrayList intArrayList = new IntArrayList();
            for (int i = 0; i < this.selectors.size(); i++) {
                if (((Selector) this.selectors.get(i)).condition.test(blockState)) {
                    intArrayList.add(i);
                }
            }
            return new Record(this, intArrayList) { // from class: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.1Key
                private final Unbaked model;
                private final IntList selectors;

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
                /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.1Key.toString():java.lang.String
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
                    */
                public final java.lang.String toString() {
                    /*
                        r2 = this;
                        r0 = r2
                        // decode failed: Can't encode constant CLASS as encoded value
                        r1 = -1
                    */
                    throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.C1Key.toString():java.lang.String");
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
                /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.1Key.hashCode():int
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
                    */
                public final int hashCode() {
                    /*
                        r2 = this;
                        r0 = r2
                        // decode failed: Can't encode constant CLASS as encoded value
                        r1 = -1
                    */
                    throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.C1Key.hashCode():int");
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
                /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.1Key.equals(java.lang.Object):boolean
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
                    */
                public final boolean equals(java.lang.Object r4) {
                    /*
                        r3 = this;
                        r0 = r3
                        r1 = r4
                        // decode failed: Can't encode constant CLASS as encoded value
                        r2 = -1
                    */
                    throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Unbaked.C1Key.equals(java.lang.Object):boolean");
                }

                {
                    this.model = this;
                    this.selectors = intArrayList;
                }

                public Unbaked model() {
                    return this.model;
                }

                public IntList selectors() {
                    return this.selectors;
                }
            };
        }

        @Override // net.minecraft.client.resources.model.ResolvableModel
        public void resolveDependencies(final ResolvableModel.Resolver resolver) {
            this.selectors.forEach(s -> {
                ((BlockStateModel.Unbaked) s.model).resolveDependencies(resolver);
            });
        }

        @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot
        public BlockStateModel bake(final BlockState blockState, final ModelBaker modelBakery) {
            SharedBakedState shared = (SharedBakedState) modelBakery.compute(this.sharedStateKey);
            return new MultiPartModel(shared, blockState);
        }
    }
}
