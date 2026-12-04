package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectFunction;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Function;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.cuboid.MissingCuboidModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/resources/model/ModelDiscovery.class */
public class ModelDiscovery {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ModelWrapper missingModel;
    private final Object2ObjectFunction<Identifier, ModelWrapper> uncachedResolver;
    private final ResolvableModel.Resolver resolver;
    private final Object2ObjectMap<Identifier, ModelWrapper> modelWrappers = new Object2ObjectOpenHashMap();
    private final Queue<ModelWrapper> parentDiscoveryQueue = new ArrayDeque();

    public ModelDiscovery(final Map<Identifier, UnbakedModel> unbakedModels, final UnbakedModel missingUnbakedModel) {
        this.missingModel = new ModelWrapper(MissingCuboidModel.LOCATION, missingUnbakedModel, true);
        this.modelWrappers.put(MissingCuboidModel.LOCATION, this.missingModel);
        this.uncachedResolver = rawId -> {
            Identifier id = (Identifier) rawId;
            UnbakedModel rawModel = (UnbakedModel) unbakedModels.get(id);
            if (rawModel == null) {
                LOGGER.warn("Missing block model: {}", id);
                return this.missingModel;
            }
            return createAndQueueWrapper(id, rawModel);
        };
        this.resolver = this::getOrCreateModel;
    }

    private static boolean isRoot(final UnbakedModel model) {
        return model.parent() == null;
    }

    private ModelWrapper getOrCreateModel(final Identifier id) {
        return (ModelWrapper) this.modelWrappers.computeIfAbsent(id, this.uncachedResolver);
    }

    private ModelWrapper createAndQueueWrapper(final Identifier id, final UnbakedModel rawModel) {
        boolean isRoot = isRoot(rawModel);
        ModelWrapper result = new ModelWrapper(id, rawModel, isRoot);
        if (!isRoot) {
            this.parentDiscoveryQueue.add(result);
        }
        return result;
    }

    public void addRoot(final ResolvableModel model) {
        model.resolveDependencies(this.resolver);
    }

    public void addSpecialModel(final Identifier id, final UnbakedModel model) {
        if (!isRoot(model)) {
            LOGGER.warn("Trying to add non-root special model {}, ignoring", id);
            return;
        }
        ModelWrapper previous = (ModelWrapper) this.modelWrappers.put(id, createAndQueueWrapper(id, model));
        if (previous != null) {
            LOGGER.warn("Duplicate special model {}", id);
        }
    }

    public ResolvedModel missingModel() {
        return this.missingModel;
    }

    public Map<Identifier, ResolvedModel> resolve() {
        List<ModelWrapper> toValidate = new ArrayList<>();
        discoverDependencies(toValidate);
        propagateValidity(toValidate);
        ImmutableMap.Builder<Identifier, ResolvedModel> result = ImmutableMap.builder();
        this.modelWrappers.forEach(location, model -> {
            if (model.valid) {
                result.put(location, model);
            } else {
                LOGGER.warn("Model {} ignored due to cyclic dependency", location);
            }
        });
        return result.build();
    }

    private void discoverDependencies(final List<ModelWrapper> toValidate) {
        while (true) {
            ModelWrapper current = this.parentDiscoveryQueue.poll();
            if (current != null) {
                Identifier parentLocation = (Identifier) Objects.requireNonNull(current.wrapped.parent());
                ModelWrapper parent = getOrCreateModel(parentLocation);
                current.parent = parent;
                if (parent.valid) {
                    current.valid = true;
                } else {
                    toValidate.add(current);
                }
            } else {
                return;
            }
        }
    }

    private static void propagateValidity(final List<ModelWrapper> toValidate) {
        boolean progressed = true;
        while (progressed) {
            progressed = false;
            Iterator<ModelWrapper> iterator = toValidate.iterator();
            while (iterator.hasNext()) {
                ModelWrapper model = iterator.next();
                if (((ModelWrapper) Objects.requireNonNull(model.parent)).valid) {
                    model.valid = true;
                    iterator.remove();
                    progressed = true;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/model/ModelDiscovery$Slot.class */
    public static final class Slot<T> extends Record {
        private final int index;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.resources.model.ModelDiscovery.Slot.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.resources.model.ModelDiscovery.Slot.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.resources.model.ModelDiscovery.Slot.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.resources.model.ModelDiscovery.Slot.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.resources.model.ModelDiscovery.Slot.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.resources.model.ModelDiscovery.Slot.equals(java.lang.Object):boolean");
        }

        private Slot(int index) {
            this.index = index;
        }

        public int index() {
            return this.index;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/model/ModelDiscovery$ModelWrapper.class */
    public static class ModelWrapper implements ResolvedModel {
        private static final Slot<Boolean> KEY_AMBIENT_OCCLUSION = slot(0);
        private static final Slot<UnbakedModel.GuiLight> KEY_GUI_LIGHT = slot(1);
        private static final Slot<UnbakedGeometry> KEY_GEOMETRY = slot(2);
        private static final Slot<ItemTransforms> KEY_TRANSFORMS = slot(3);
        private static final Slot<TextureSlots> KEY_TEXTURE_SLOTS = slot(4);
        private static final Slot<Material.Baked> KEY_PARTICLE_SPRITE = slot(5);
        private static final Slot<QuadCollection> KEY_DEFAULT_GEOMETRY = slot(6);
        private static final int SLOT_COUNT = 7;
        private final Identifier id;
        private boolean valid;
        private ModelWrapper parent;
        private final UnbakedModel wrapped;
        private final AtomicReferenceArray<Object> fixedSlots = new AtomicReferenceArray<>(7);
        private final Map<ModelState, QuadCollection> modelBakeCache = new ConcurrentHashMap();

        private static <T> Slot<T> slot(final int index) {
            Objects.checkIndex(index, 7);
            return new Slot<>(index);
        }

        private ModelWrapper(final Identifier id, final UnbakedModel wrapped, final boolean valid) {
            this.id = id;
            this.wrapped = wrapped;
            this.valid = valid;
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public UnbakedModel wrapped() {
            return this.wrapped;
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public ResolvedModel parent() {
            return this.parent;
        }

        @Override // net.minecraft.client.resources.model.ModelDebugName
        public String debugName() {
            return this.id.toString();
        }

        private <T> T getSlot(final Slot<T> key) {
            return (T) this.fixedSlots.get(((Slot) key).index);
        }

        private <T> T updateSlot(final Slot<T> key, final T value) {
            T currentValue = (T) this.fixedSlots.compareAndExchange(((Slot) key).index, null, value);
            if (currentValue == null) {
                return value;
            }
            return currentValue;
        }

        private <T> T getSimpleProperty(final Slot<T> key, final Function<ResolvedModel, T> getter) {
            T result = (T) getSlot(key);
            if (result != null) {
                return result;
            }
            return (T) updateSlot(key, getter.apply(this));
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public boolean getTopAmbientOcclusion() {
            return ((Boolean) getSimpleProperty(KEY_AMBIENT_OCCLUSION, ResolvedModel::findTopAmbientOcclusion)).booleanValue();
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public UnbakedModel.GuiLight getTopGuiLight() {
            return (UnbakedModel.GuiLight) getSimpleProperty(KEY_GUI_LIGHT, ResolvedModel::findTopGuiLight);
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public ItemTransforms getTopTransforms() {
            return (ItemTransforms) getSimpleProperty(KEY_TRANSFORMS, ResolvedModel::findTopTransforms);
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public UnbakedGeometry getTopGeometry() {
            return (UnbakedGeometry) getSimpleProperty(KEY_GEOMETRY, ResolvedModel::findTopGeometry);
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public TextureSlots getTopTextureSlots() {
            return (TextureSlots) getSimpleProperty(KEY_TEXTURE_SLOTS, ResolvedModel::findTopTextureSlots);
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public Material.Baked resolveParticleMaterial(final TextureSlots textureSlots, final ModelBaker baker) {
            Material.Baked result = (Material.Baked) getSlot(KEY_PARTICLE_SPRITE);
            if (result != null) {
                return result;
            }
            return (Material.Baked) updateSlot(KEY_PARTICLE_SPRITE, ResolvedModel.resolveParticleMaterial(textureSlots, baker, this));
        }

        private QuadCollection bakeDefaultState(final TextureSlots textureSlots, final ModelBaker baker, final ModelState state) {
            QuadCollection result = (QuadCollection) getSlot(KEY_DEFAULT_GEOMETRY);
            if (result != null) {
                return result;
            }
            return (QuadCollection) updateSlot(KEY_DEFAULT_GEOMETRY, getTopGeometry().bake(textureSlots, baker, state, this));
        }

        @Override // net.minecraft.client.resources.model.ResolvedModel
        public QuadCollection bakeTopGeometry(final TextureSlots textureSlots, final ModelBaker baker, final ModelState state) {
            if (state == BlockModelRotation.IDENTITY) {
                return bakeDefaultState(textureSlots, baker, state);
            }
            return this.modelBakeCache.computeIfAbsent(state, s -> {
                UnbakedGeometry topGeometry = getTopGeometry();
                return topGeometry.bake(textureSlots, baker, s, this);
            });
        }
    }
}
