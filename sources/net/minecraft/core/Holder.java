package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/* loaded from: client (1).jar:net/minecraft/core/Holder.class */
public interface Holder<T> {

    /* loaded from: client (1).jar:net/minecraft/core/Holder$Kind.class */
    public enum Kind {
        REFERENCE,
        DIRECT
    }

    T value();

    boolean isBound();

    boolean areComponentsBound();

    boolean is(Identifier key);

    boolean is(ResourceKey<T> key);

    boolean is(Predicate<ResourceKey<T>> predicate);

    boolean is(TagKey<T> tag);

    @Deprecated
    boolean is(Holder<T> holder);

    Stream<TagKey<T>> tags();

    DataComponentMap components();

    Either<ResourceKey<T>, T> unwrap();

    Optional<ResourceKey<T>> unwrapKey();

    Kind kind();

    boolean canSerializeIn(HolderOwner<T> registry);

    default Optional<String> getRegisteredNameIfPresent() {
        return unwrapKey().map(key -> {
            return key.identifier().toString();
        });
    }

    default String getRegisteredName() {
        return getRegisteredNameIfPresent().orElse("[unregistered]");
    }

    static <T> Holder<T> direct(final T value) {
        return new Direct(value, DataComponentMap.EMPTY);
    }

    static <T> Holder<T> direct(final T value, final DataComponentMap components) {
        return new Direct(value, components);
    }

    /* loaded from: client (1).jar:net/minecraft/core/Holder$Direct.class */
    public static final class Direct<T> extends Record implements Holder<T> {
        private final T value;
        private final DataComponentMap components;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.core.Holder.Direct.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.Holder.Direct.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.core.Holder.Direct.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.core.Holder.Direct.equals(java.lang.Object):boolean");
        }

        public Direct(T value, DataComponentMap components) {
            this.value = value;
            this.components = components;
        }

        @Override // net.minecraft.core.Holder
        public T value() {
            return this.value;
        }

        @Override // net.minecraft.core.Holder
        public DataComponentMap components() {
            return this.components;
        }

        @Override // net.minecraft.core.Holder
        public boolean isBound() {
            return true;
        }

        @Override // net.minecraft.core.Holder
        public boolean areComponentsBound() {
            return true;
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final Identifier key) {
            return false;
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final ResourceKey<T> key) {
            return false;
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final TagKey<T> tag) {
            return false;
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final Holder<T> holder) {
            return this.value.equals(holder.value());
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final Predicate<ResourceKey<T>> predicate) {
            return false;
        }

        @Override // net.minecraft.core.Holder
        public Either<ResourceKey<T>, T> unwrap() {
            return Either.right(this.value);
        }

        @Override // net.minecraft.core.Holder
        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.empty();
        }

        @Override // net.minecraft.core.Holder
        public Kind kind() {
            return Kind.DIRECT;
        }

        public String toString() {
            return "Direct{" + String.valueOf(this.value) + "}";
        }

        @Override // net.minecraft.core.Holder
        public boolean canSerializeIn(final HolderOwner<T> registry) {
            return true;
        }

        @Override // net.minecraft.core.Holder
        public Stream<TagKey<T>> tags() {
            return Stream.of((Object[]) new TagKey[0]);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/Holder$Reference.class */
    public static class Reference<T> implements Holder<T> {
        private final HolderOwner<T> owner;
        private ReferenceSet<TagKey<T>> tags;
        private DataComponentMap components;
        private final Type type;
        private ResourceKey<T> key;
        private T value;

        /* loaded from: client (1).jar:net/minecraft/core/Holder$Reference$Type.class */
        protected enum Type {
            STAND_ALONE,
            INTRUSIVE
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public Reference(final Type type, final HolderOwner<T> owner, final ResourceKey<T> key, final T value) {
            this.owner = owner;
            this.type = type;
            this.key = key;
            this.value = value;
        }

        public static <T> Reference<T> createStandAlone(final HolderOwner<T> owner, final ResourceKey<T> key) {
            return new Reference<>(Type.STAND_ALONE, owner, key, null);
        }

        @Deprecated
        public static <T> Reference<T> createIntrusive(final HolderOwner<T> owner, final T value) {
            return new Reference<>(Type.INTRUSIVE, owner, null, value);
        }

        public ResourceKey<T> key() {
            if (this.key == null) {
                throw new IllegalStateException("Trying to access unbound value '" + String.valueOf(this.value) + "' from registry " + String.valueOf(this.owner));
            }
            return this.key;
        }

        @Override // net.minecraft.core.Holder
        public T value() {
            if (this.value == null) {
                throw new IllegalStateException("Trying to access unbound value '" + String.valueOf(this.key) + "' from registry " + String.valueOf(this.owner));
            }
            return this.value;
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final Identifier key) {
            return key().identifier().equals(key);
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final ResourceKey<T> key) {
            return key() == key;
        }

        private ReferenceSet<TagKey<T>> boundTags() {
            if (this.tags == null) {
                throw new IllegalStateException("Tags not bound");
            }
            return this.tags;
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final TagKey<T> tag) {
            return boundTags().contains(tag);
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final Holder<T> holder) {
            return holder.is(key());
        }

        @Override // net.minecraft.core.Holder
        public boolean is(final Predicate<ResourceKey<T>> predicate) {
            return predicate.test(key());
        }

        @Override // net.minecraft.core.Holder
        public boolean canSerializeIn(final HolderOwner<T> context) {
            return context.canSerialize(this.owner);
        }

        @Override // net.minecraft.core.Holder
        public Either<ResourceKey<T>, T> unwrap() {
            return Either.left(key());
        }

        @Override // net.minecraft.core.Holder
        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.of(key());
        }

        @Override // net.minecraft.core.Holder
        public Kind kind() {
            return Kind.REFERENCE;
        }

        @Override // net.minecraft.core.Holder
        public boolean isBound() {
            return (this.key == null || this.value == null) ? false : true;
        }

        @Override // net.minecraft.core.Holder
        public boolean areComponentsBound() {
            return this.components != null;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void bindKey(final ResourceKey<T> key) {
            if (this.key != null && key != this.key) {
                throw new IllegalStateException("Can't change holder key: existing=" + String.valueOf(this.key) + ", new=" + String.valueOf(key));
            }
            this.key = key;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public void bindValue(final T value) {
            if (this.type == Type.INTRUSIVE && this.value != value) {
                throw new IllegalStateException("Can't change holder " + String.valueOf(this.key) + " value: existing=" + String.valueOf(this.value) + ", new=" + String.valueOf(value));
            }
            this.value = value;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void bindTags(final Collection<TagKey<T>> tags) {
            this.tags = new ReferenceOpenHashSet(tags);
        }

        public void bindComponents(final DataComponentMap components) {
            this.components = components;
        }

        @Override // net.minecraft.core.Holder
        public Stream<TagKey<T>> tags() {
            return boundTags().stream();
        }

        @Override // net.minecraft.core.Holder
        public DataComponentMap components() {
            return (DataComponentMap) Objects.requireNonNull(this.components, "Components not bound yet");
        }

        public String toString() {
            return "Reference{" + String.valueOf(this.key) + "=" + String.valueOf(this.value) + "}";
        }
    }
}
