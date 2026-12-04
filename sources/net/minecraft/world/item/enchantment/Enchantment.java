package net.minecraft.world.item.enchantment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.effects.DamageImmunity;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;

/* loaded from: client (1).jar:net/minecraft/world/item/enchantment/Enchantment.class */
public final class Enchantment extends Record {
    private final Component description;
    private final EnchantmentDefinition definition;
    private final HolderSet<Enchantment> exclusiveSet;
    private final DataComponentMap effects;
    public static final int MAX_LEVEL = 255;
    public static final Codec<Enchantment> DIRECT_CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ComponentSerialization.CODEC.fieldOf("description").forGetter((v0) -> {
            return v0.description();
        }), EnchantmentDefinition.CODEC.forGetter((v0) -> {
            return v0.definition();
        }), RegistryCodecs.holderSet(Registries.ENCHANTMENT).optionalFieldOf("exclusive_set", HolderSet.empty()).forGetter((v0) -> {
            return v0.exclusiveSet();
        }), EnchantmentEffectComponents.CODEC.optionalFieldOf("effects", DataComponentMap.EMPTY).forGetter((v0) -> {
            return v0.effects();
        })).apply(i, Enchantment::new);
    });
    public static final Codec<Holder<Enchantment>> CODEC = RegistryCodecs.holder(Registries.ENCHANTMENT);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ENCHANTMENT);

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/enchantment/Enchantment$GenericAction.class */
    public interface GenericAction<T> {
        void apply(T effect);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.equals(java.lang.Object):boolean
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
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.equals(java.lang.Object):boolean");
    }

    public Enchantment(Component description, EnchantmentDefinition definition, HolderSet<Enchantment> exclusiveSet, DataComponentMap effects) {
        this.description = description;
        this.definition = definition;
        this.exclusiveSet = exclusiveSet;
        this.effects = effects;
    }

    public Component description() {
        return this.description;
    }

    public EnchantmentDefinition definition() {
        return this.definition;
    }

    public HolderSet<Enchantment> exclusiveSet() {
        return this.exclusiveSet;
    }

    public DataComponentMap effects() {
        return this.effects;
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/enchantment/Enchantment$Cost.class */
    public static final class Cost extends Record {
        private final int base;
        private final int perLevelAboveFirst;
        public static final Codec<Cost> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.INT.fieldOf("base").forGetter((v0) -> {
                return v0.base();
            }), Codec.INT.fieldOf("per_level_above_first").forGetter((v0) -> {
                return v0.perLevelAboveFirst();
            })).apply(i, (v1, v2) -> {
                return new Cost(v1, v2);
            });
        });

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.Cost.toString():java.lang.String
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
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.Cost.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.Cost.hashCode():int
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
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.Cost.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.Cost.equals(java.lang.Object):boolean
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
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.Cost.equals(java.lang.Object):boolean");
        }

        public Cost(int base, int perLevelAboveFirst) {
            this.base = base;
            this.perLevelAboveFirst = perLevelAboveFirst;
        }

        public int base() {
            return this.base;
        }

        public int perLevelAboveFirst() {
            return this.perLevelAboveFirst;
        }

        public int calculate(final int level) {
            return this.base + (this.perLevelAboveFirst * (level - 1));
        }
    }

    public static Cost constantCost(final int base) {
        return new Cost(base, 0);
    }

    public static Cost dynamicCost(final int base, final int perLevel) {
        return new Cost(base, perLevel);
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/enchantment/Enchantment$EnchantmentDefinition.class */
    public static final class EnchantmentDefinition extends Record {
        private final HolderSet<Item> supportedItems;
        private final Optional<HolderSet<Item>> primaryItems;
        private final int weight;
        private final int maxLevel;
        private final Cost minCost;
        private final Cost maxCost;
        private final int anvilCost;
        private final List<EquipmentSlotGroup> slots;
        public static final MapCodec<EnchantmentDefinition> CODEC = RecordCodecBuilder.mapCodec(i -> {
            return i.group(RegistryCodecs.holderSet(Registries.ITEM).fieldOf("supported_items").forGetter((v0) -> {
                return v0.supportedItems();
            }), RegistryCodecs.holderSet(Registries.ITEM).optionalFieldOf("primary_items").forGetter((v0) -> {
                return v0.primaryItems();
            }), ExtraCodecs.intRange(1, 1024).fieldOf("weight").forGetter((v0) -> {
                return v0.weight();
            }), ExtraCodecs.intRange(1, 255).fieldOf("max_level").forGetter((v0) -> {
                return v0.maxLevel();
            }), Cost.CODEC.fieldOf("min_cost").forGetter((v0) -> {
                return v0.minCost();
            }), Cost.CODEC.fieldOf("max_cost").forGetter((v0) -> {
                return v0.maxCost();
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("anvil_cost").forGetter((v0) -> {
                return v0.anvilCost();
            }), EquipmentSlotGroup.CODEC.listOf().fieldOf("slots").forGetter((v0) -> {
                return v0.slots();
            })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8) -> {
                return new EnchantmentDefinition(v1, v2, v3, v4, v5, v6, v7, v8);
            });
        });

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition.toString():java.lang.String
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
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition.hashCode():int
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
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition.equals(java.lang.Object):boolean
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
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition.equals(java.lang.Object):boolean");
        }

        public EnchantmentDefinition(HolderSet<Item> supportedItems, Optional<HolderSet<Item>> primaryItems, int weight, int maxLevel, Cost minCost, Cost maxCost, int anvilCost, List<EquipmentSlotGroup> slots) {
            this.supportedItems = supportedItems;
            this.primaryItems = primaryItems;
            this.weight = weight;
            this.maxLevel = maxLevel;
            this.minCost = minCost;
            this.maxCost = maxCost;
            this.anvilCost = anvilCost;
            this.slots = slots;
        }

        public HolderSet<Item> supportedItems() {
            return this.supportedItems;
        }

        public Optional<HolderSet<Item>> primaryItems() {
            return this.primaryItems;
        }

        public int weight() {
            return this.weight;
        }

        public int maxLevel() {
            return this.maxLevel;
        }

        public Cost minCost() {
            return this.minCost;
        }

        public Cost maxCost() {
            return this.maxCost;
        }

        public int anvilCost() {
            return this.anvilCost;
        }

        public List<EquipmentSlotGroup> slots() {
            return this.slots;
        }
    }

    public static EnchantmentDefinition definition(final HolderSet<Item> supportedItems, final HolderSet<Item> primaryItems, final int weight, final int maxLevel, final Cost minCost, final Cost maxCost, final int anvilCost, final EquipmentSlotGroup... slots) {
        return new EnchantmentDefinition(supportedItems, Optional.of(primaryItems), weight, maxLevel, minCost, maxCost, anvilCost, List.of((Object[]) slots));
    }

    public static EnchantmentDefinition definition(final HolderSet<Item> supportedItems, final int weight, final int maxLevel, final Cost minCost, final Cost maxCost, final int anvilCost, final EquipmentSlotGroup... slots) {
        return new EnchantmentDefinition(supportedItems, Optional.empty(), weight, maxLevel, minCost, maxCost, anvilCost, List.of((Object[]) slots));
    }

    public Map<EquipmentSlot, ItemStack> getSlotItems(final LivingEntity entity) {
        Map<EquipmentSlot, ItemStack> itemStacks = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (matchingSlot(slot)) {
                ItemStack itemStack = entity.getItemBySlot(slot);
                if (!itemStack.isEmpty()) {
                    itemStacks.put(slot, itemStack);
                }
            }
        }
        return itemStacks;
    }

    public HolderSet<Item> getSupportedItems() {
        return this.definition.supportedItems();
    }

    public boolean matchingSlot(final EquipmentSlot slot) {
        return this.definition.slots().stream().anyMatch(group -> {
            return group.test(slot);
        });
    }

    public boolean isPrimaryItem(final ItemStack item) {
        return isSupportedItem(item) && (this.definition.primaryItems.isEmpty() || item.is((HolderSet) this.definition.primaryItems.get()));
    }

    public boolean isSupportedItem(final ItemStack item) {
        return item.is((HolderSet) this.definition.supportedItems);
    }

    public int getWeight() {
        return this.definition.weight();
    }

    public int getAnvilCost() {
        return this.definition.anvilCost();
    }

    public int getMinLevel() {
        return 1;
    }

    public int getMaxLevel() {
        return this.definition.maxLevel();
    }

    public int getMinCost(final int level) {
        return this.definition.minCost().calculate(level);
    }

    public int getMaxCost(final int level) {
        return this.definition.maxCost().calculate(level);
    }

    public String toString() {
        return "Enchantment " + this.description.getString();
    }

    public static boolean areCompatible(final Holder<Enchantment> enchantment, final Holder<Enchantment> other) {
        return (enchantment.equals(other) || enchantment.value().exclusiveSet.contains(other) || other.value().exclusiveSet.contains(enchantment)) ? false : true;
    }

    public static Component getFullname(final Holder<Enchantment> enchantment, final int level) {
        MutableComponent result;
        MutableComponent result2 = enchantment.value().description.copy();
        if (enchantment.is(EnchantmentTags.CURSE)) {
            result = ComponentUtils.mergeStyles(result2, Style.EMPTY.withColor(ChatFormatting.RED));
        } else {
            result = ComponentUtils.mergeStyles(result2, Style.EMPTY.withColor(ChatFormatting.GRAY));
        }
        if (level != 1 || enchantment.value().getMaxLevel() != 1) {
            result.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + level));
        }
        return result;
    }

    public boolean canEnchant(final ItemStack itemStack) {
        return this.definition.supportedItems().contains(itemStack.typeHolder());
    }

    public <T> List<T> getEffects(final DataComponentType<List<T>> type) {
        return (List) this.effects.getOrDefault(type, List.of());
    }

    public boolean isImmuneToDamage(final ServerLevel serverLevel, final int enchantmentLevel, final Entity victim, final DamageSource source) {
        LootContext context = damageContext(serverLevel, enchantmentLevel, victim, source);
        for (ConditionalEffect<DamageImmunity> filteredEffect : getEffects(EnchantmentEffectComponents.DAMAGE_IMMUNITY)) {
            if (filteredEffect.matches(context)) {
                return true;
            }
        }
        return false;
    }

    public void modifyDamageProtection(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack item, final Entity victim, final DamageSource source, final MutableFloat protection) {
        applyEffects(getEffects(EnchantmentEffectComponents.DAMAGE_PROTECTION), damageContext(serverLevel, enchantmentLevel, victim, source), protection, e, v -> {
            return e.process(enchantmentLevel, victim.getRandom(), v);
        });
    }

    public void modifyDurabilityChange(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final MutableFloat change) {
        modifyItemFilteredCount(EnchantmentEffectComponents.ITEM_DAMAGE, serverLevel, enchantmentLevel, itemStack, change);
    }

    public void modifyAmmoCount(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final MutableFloat change) {
        modifyItemFilteredCount(EnchantmentEffectComponents.AMMO_USE, serverLevel, enchantmentLevel, itemStack, change);
    }

    public void modifyPiercingCount(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final MutableFloat count) {
        modifyItemFilteredCount(EnchantmentEffectComponents.PROJECTILE_PIERCING, serverLevel, enchantmentLevel, itemStack, count);
    }

    public void modifyBlockExperience(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final MutableFloat count) {
        modifyItemFilteredCount(EnchantmentEffectComponents.BLOCK_EXPERIENCE, serverLevel, enchantmentLevel, itemStack, count);
    }

    public void modifyMobExperience(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity killer, final MutableFloat experience) {
        modifyEntityFilteredValue(EnchantmentEffectComponents.MOB_EXPERIENCE, serverLevel, enchantmentLevel, itemStack, killer, experience);
    }

    public void modifyDurabilityToRepairFromXp(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final MutableFloat change) {
        modifyItemFilteredCount(EnchantmentEffectComponents.REPAIR_WITH_XP, serverLevel, enchantmentLevel, itemStack, change);
    }

    public void modifyTridentReturnToOwnerAcceleration(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity trident, final MutableFloat count) {
        modifyEntityFilteredValue(EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION, serverLevel, enchantmentLevel, itemStack, trident, count);
    }

    public void modifyTridentSpinAttackStrength(final RandomSource random, final int enchantmentLevel, final MutableFloat strength) {
        modifyUnfilteredValue(EnchantmentEffectComponents.TRIDENT_SPIN_ATTACK_STRENGTH, random, enchantmentLevel, strength);
    }

    public void modifyFishingTimeReduction(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity fisher, final MutableFloat timeReduction) {
        modifyEntityFilteredValue(EnchantmentEffectComponents.FISHING_TIME_REDUCTION, serverLevel, enchantmentLevel, itemStack, fisher, timeReduction);
    }

    public void modifyFishingLuckBonus(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity fisher, final MutableFloat luck) {
        modifyEntityFilteredValue(EnchantmentEffectComponents.FISHING_LUCK_BONUS, serverLevel, enchantmentLevel, itemStack, fisher, luck);
    }

    public void modifyDamage(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity victim, final DamageSource damageSource, final MutableFloat amount) {
        modifyDamageFilteredValue(EnchantmentEffectComponents.DAMAGE, serverLevel, enchantmentLevel, itemStack, victim, damageSource, amount);
    }

    public void modifyFallBasedDamage(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity victim, final DamageSource damageSource, final MutableFloat amount) {
        modifyDamageFilteredValue(EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK, serverLevel, enchantmentLevel, itemStack, victim, damageSource, amount);
    }

    public void modifyKnockback(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity victim, final DamageSource damageSource, final MutableFloat amount) {
        modifyDamageFilteredValue(EnchantmentEffectComponents.KNOCKBACK, serverLevel, enchantmentLevel, itemStack, victim, damageSource, amount);
    }

    public void modifyArmorEffectivness(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity victim, final DamageSource damageSource, final MutableFloat amount) {
        modifyDamageFilteredValue(EnchantmentEffectComponents.ARMOR_EFFECTIVENESS, serverLevel, enchantmentLevel, itemStack, victim, damageSource, amount);
    }

    public void doPostAttack(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse item, final EnchantmentTarget forTarget, final Entity victim, final DamageSource damageSource) {
        for (TargetedConditionalEffect<EnchantmentEntityEffect> effect : getEffects(EnchantmentEffectComponents.POST_ATTACK)) {
            if (forTarget == effect.enchanted()) {
                doPostAttack(effect, serverLevel, enchantmentLevel, item, victim, damageSource);
            }
        }
    }

    public static void doPostAttack(final TargetedConditionalEffect<EnchantmentEntityEffect> effect, final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse item, final Entity victim, final DamageSource damageSource) {
        Entity entity;
        if (effect.matches(damageContext(serverLevel, enchantmentLevel, victim, damageSource))) {
            switch (effect.affected()) {
                case ATTACKER:
                    entity = damageSource.getEntity();
                    break;
                case DAMAGING_ENTITY:
                    entity = damageSource.getDirectEntity();
                    break;
                case VICTIM:
                    entity = victim;
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            Entity target = entity;
            if (target != null) {
                effect.effect().apply(serverLevel, enchantmentLevel, item, target, target.position());
            }
        }
    }

    public void doPostPiercingAttack(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse item, final Entity user) {
        applyEffects(getEffects(EnchantmentEffectComponents.POST_PIERCING_ATTACK), entityContext(serverLevel, enchantmentLevel, user, user.position()), e -> {
            e.apply(serverLevel, enchantmentLevel, item, user, user.position());
        });
    }

    public void modifyProjectileCount(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack weapon, final Entity shooter, final MutableFloat count) {
        modifyEntityFilteredValue(EnchantmentEffectComponents.PROJECTILE_COUNT, serverLevel, enchantmentLevel, weapon, shooter, count);
    }

    public void modifyProjectileSpread(final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack weapon, final Entity shooter, final MutableFloat angle) {
        modifyEntityFilteredValue(EnchantmentEffectComponents.PROJECTILE_SPREAD, serverLevel, enchantmentLevel, weapon, shooter, angle);
    }

    public void modifyCrossbowChargeTime(final RandomSource random, final int enchantmentLevel, final MutableFloat time) {
        modifyUnfilteredValue(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME, random, enchantmentLevel, time);
    }

    public void modifyUnfilteredValue(final DataComponentType<EnchantmentValueEffect> component, final RandomSource random, final int enchantmentLevel, final MutableFloat value) {
        EnchantmentValueEffect effect = (EnchantmentValueEffect) this.effects.get(component);
        if (effect != null) {
            value.setValue(effect.process(enchantmentLevel, random, value.floatValue()));
        }
    }

    public void tick(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity) {
        applyEffects(getEffects(EnchantmentEffectComponents.TICK), entityContext(serverLevel, enchantmentLevel, entity, entity.position()), e -> {
            e.apply(serverLevel, enchantmentLevel, item, entity, entity.position());
        });
    }

    public void onProjectileSpawned(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse weapon, final Entity projectile) {
        applyEffects(getEffects(EnchantmentEffectComponents.PROJECTILE_SPAWNED), entityContext(serverLevel, enchantmentLevel, projectile, projectile.position()), e -> {
            e.apply(serverLevel, enchantmentLevel, weapon, projectile, projectile.position());
        });
    }

    public void onHitBlock(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse weapon, final Entity projectile, final Vec3 position, final BlockState hitBlock) {
        applyEffects(getEffects(EnchantmentEffectComponents.HIT_BLOCK), blockHitContext(serverLevel, enchantmentLevel, projectile, position, hitBlock), e -> {
            e.apply(serverLevel, enchantmentLevel, weapon, projectile, position);
        });
    }

    private void modifyItemFilteredCount(final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> effectType, final ServerLevel serverLevel, final int enchantmentLevel, final ItemInstance itemStack, final MutableFloat value) {
        applyEffects(getEffects(effectType), itemContext(serverLevel, enchantmentLevel, itemStack), value, e, v -> {
            return e.process(enchantmentLevel, serverLevel.getRandom(), v);
        });
    }

    private void modifyEntityFilteredValue(final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> effectType, final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity entity, final MutableFloat value) {
        applyEffects(getEffects(effectType), entityContext(serverLevel, enchantmentLevel, entity, entity.position()), value, e, v -> {
            return e.process(enchantmentLevel, entity.getRandom(), v);
        });
    }

    private void modifyDamageFilteredValue(final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> effectType, final ServerLevel serverLevel, final int enchantmentLevel, final ItemStack itemStack, final Entity victim, final DamageSource damageSource, final MutableFloat value) {
        applyEffects(getEffects(effectType), damageContext(serverLevel, enchantmentLevel, victim, damageSource), value, e, v -> {
            return e.process(enchantmentLevel, victim.getRandom(), v);
        });
    }

    public static LootContext damageContext(final ServerLevel serverLevel, final int enchantmentLevel, final Entity victim, final DamageSource source) {
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, victim).withParameter(LootContextParams.ENCHANTMENT_LEVEL, Integer.valueOf(enchantmentLevel)).withParameter(LootContextParams.ORIGIN, victim.position()).withParameter(LootContextParams.DAMAGE_SOURCE, source).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity()).create(LootContextParamSets.ENCHANTED_DAMAGE);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    private static LootContext itemContext(final ServerLevel serverLevel, final int enchantmentLevel, final ItemInstance itemStack) {
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.TOOL, itemStack).withParameter(LootContextParams.ENCHANTMENT_LEVEL, Integer.valueOf(enchantmentLevel)).create(LootContextParamSets.ENCHANTED_ITEM);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    private static LootContext locationContext(final ServerLevel serverLevel, final int enchantmentLevel, final Entity entity, final boolean active) {
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, Integer.valueOf(enchantmentLevel)).withParameter(LootContextParams.ORIGIN, entity.position()).withParameter(LootContextParams.ENCHANTMENT_ACTIVE, Boolean.valueOf(active)).create(LootContextParamSets.ENCHANTED_LOCATION);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    private static LootContext entityContext(final ServerLevel serverLevel, final int enchantmentLevel, final Entity entity, final Vec3 position) {
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, Integer.valueOf(enchantmentLevel)).withParameter(LootContextParams.ORIGIN, position).create(LootContextParamSets.ENCHANTED_ENTITY);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    private static LootContext blockHitContext(final ServerLevel serverLevel, final int enchantmentLevel, final Entity entity, final Vec3 position, final BlockState hitBlock) {
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, Integer.valueOf(enchantmentLevel)).withParameter(LootContextParams.ORIGIN, position).withParameter(LootContextParams.BLOCK_STATE, hitBlock).create(LootContextParamSets.HIT_BLOCK);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    private static <T> void applyEffects(final List<ConditionalEffect<T>> effects, final LootContext filterData, final GenericAction<T> action) {
        for (ConditionalEffect<T> conditionalEffect : effects) {
            if (conditionalEffect.matches(filterData)) {
                action.apply(conditionalEffect.effect());
            }
        }
    }

    private static <T> void applyEffects(final List<ConditionalEffect<T>> effects, final LootContext filterData, final MutableFloat value, final FloatAction<T> action) {
        applyEffects(effects, filterData, action.asGeneric(value));
    }

    public void runLocationChangedEffects(final ServerLevel serverLevel, final int enchantmentLevel, final EnchantedItemInUse item, final LivingEntity entity) {
        EquipmentSlot slot = item.inSlot();
        if (slot == null) {
            return;
        }
        Map<Enchantment, Set<EnchantmentLocationBasedEffect>> activeLocationDependentEffects = entity.activeLocationDependentEnchantments(slot);
        if (!matchingSlot(slot)) {
            Set<EnchantmentLocationBasedEffect> activeEffects = activeLocationDependentEffects.remove(this);
            if (activeEffects != null) {
                activeEffects.forEach(effect -> {
                    effect.onDeactivated(item, entity, entity.position(), enchantmentLevel);
                });
                return;
            }
            return;
        }
        Set<EnchantmentLocationBasedEffect> activeEffects2 = activeLocationDependentEffects.get(this);
        for (ConditionalEffect<EnchantmentLocationBasedEffect> filteredEffect : getEffects(EnchantmentEffectComponents.LOCATION_CHANGED)) {
            EnchantmentLocationBasedEffect effect2 = filteredEffect.effect();
            boolean wasActive = activeEffects2 != null && activeEffects2.contains(effect2);
            if (filteredEffect.matches(locationContext(serverLevel, enchantmentLevel, entity, wasActive))) {
                if (!wasActive) {
                    if (activeEffects2 == null) {
                        activeEffects2 = new ObjectArraySet<>();
                        activeLocationDependentEffects.put(this, activeEffects2);
                    }
                    activeEffects2.add(effect2);
                }
                effect2.onChangedBlock(serverLevel, enchantmentLevel, item, entity, entity.position(), !wasActive);
            } else if (activeEffects2 != null && activeEffects2.remove(effect2)) {
                effect2.onDeactivated(item, entity, entity.position(), enchantmentLevel);
            }
        }
        if (activeEffects2 != null && activeEffects2.isEmpty()) {
            activeLocationDependentEffects.remove(this);
        }
    }

    public void stopLocationBasedEffects(final int enchantmentLevel, final EnchantedItemInUse item, final LivingEntity entity) {
        Set<EnchantmentLocationBasedEffect> activeEffects;
        EquipmentSlot slot = item.inSlot();
        if (slot == null || (activeEffects = entity.activeLocationDependentEnchantments(slot).remove(this)) == null) {
            return;
        }
        for (EnchantmentLocationBasedEffect effect : activeEffects) {
            effect.onDeactivated(item, entity, entity.position(), enchantmentLevel);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/enchantment/Enchantment$Builder.class */
    public static class Builder {
        private final EnchantmentDefinition definition;
        private HolderSet<Enchantment> exclusiveSet = HolderSet.empty();
        private final Map<DataComponentType<?>, List<?>> effectLists = new HashMap();
        private final DataComponentMap.Builder effectMapBuilder = DataComponentMap.builder();

        public Builder(final EnchantmentDefinition definition) {
            this.definition = definition;
        }

        public Builder exclusiveWith(final HolderSet<Enchantment> set) {
            this.exclusiveSet = set;
            return this;
        }

        public <E> Builder withEffect(final DataComponentType<List<ConditionalEffect<E>>> type, final E effect, final LootItemCondition.Builder condition) {
            getEffectsList(type).add((E) new ConditionalEffect(effect, Optional.of(Holder.direct(condition.build()))));
            return this;
        }

        public <E> Builder withEffect(final DataComponentType<List<ConditionalEffect<E>>> type, final E effect) {
            getEffectsList(type).add((E) new ConditionalEffect(effect, Optional.empty()));
            return this;
        }

        public <E> Builder withEffect(final DataComponentType<List<TargetedConditionalEffect<E>>> type, final EnchantmentTarget enchanted, final EnchantmentTarget affected, final E effect, final LootItemCondition.Builder condition) {
            getEffectsList(type).add((E) new TargetedConditionalEffect(enchanted, affected, effect, Optional.of(Holder.direct(condition.build()))));
            return this;
        }

        public <E> Builder withEffect(final DataComponentType<List<TargetedConditionalEffect<E>>> type, final EnchantmentTarget enchanted, final EnchantmentTarget affected, final E effect) {
            getEffectsList(type).add((E) new TargetedConditionalEffect(enchanted, affected, effect, Optional.empty()));
            return this;
        }

        public Builder withEffect(final DataComponentType<List<EnchantmentAttributeEffect>> type, final EnchantmentAttributeEffect effect) {
            getEffectsList(type).add(effect);
            return this;
        }

        public <E> Builder withSpecialEffect(final DataComponentType<E> type, final E effect) {
            this.effectMapBuilder.set(type, effect);
            return this;
        }

        public Builder withEffect(final DataComponentType<Unit> type) {
            this.effectMapBuilder.set(type, Unit.INSTANCE);
            return this;
        }

        private <E> List<E> getEffectsList(final DataComponentType<List<E>> type) {
            return (List<E>) this.effectLists.computeIfAbsent(type, k -> {
                ArrayList arrayList = new ArrayList();
                this.effectMapBuilder.set(type, arrayList);
                return arrayList;
            });
        }

        public Enchantment build(final Identifier descriptionKey) {
            return new Enchantment(Component.translatable(Util.makeDescriptionId("enchantment", descriptionKey)), this.definition, this.exclusiveSet, this.effectMapBuilder.build());
        }
    }

    public static Builder enchantment(final EnchantmentDefinition definition) {
        return new Builder(definition);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/enchantment/Enchantment$FloatAction.class */
    public interface FloatAction<T> {
        float apply(T effect, float value);

        default GenericAction<T> asGeneric(final MutableFloat v) {
            return effect -> {
                v.setValue(apply(effect, v.floatValue()));
            };
        }
    }
}
