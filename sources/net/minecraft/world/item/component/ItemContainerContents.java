package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ContainerComponent;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/item/component/ItemContainerContents.class */
public final class ItemContainerContents implements ContainerComponent<ItemContainerContents>, TooltipProvider {
    private static final int NO_SLOT = -1;
    public static final int MAX_SIZE = 256;
    public static final ItemContainerContents EMPTY = new ItemContainerContents(List.of());
    public static final Codec<ItemContainerContents> CODEC = Slot.CODEC.sizeLimitedListOf(256).xmap(ItemContainerContents::fromSlots, (v0) -> {
        return v0.asSlots();
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> STREAM_CODEC = ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs::optional).apply(ByteBufCodecs.list(256)).map(ItemContainerContents::new, c -> {
        return c.items;
    });
    private final List<Optional<ItemStackTemplate>> items;
    private final int hashCode;

    @Override // net.minecraft.world.item.component.ContainerComponent
    public /* bridge */ /* synthetic */ ItemContainerContents copyWithContents(final Stream newContents) {
        return copyWithContents((Stream<ItemStack>) newContents);
    }

    private ItemContainerContents(final List<Optional<ItemStackTemplate>> items) {
        if (items.size() > 256) {
            throw new IllegalArgumentException("Got " + items.size() + " items, but maximum is 256");
        }
        this.items = items;
        this.hashCode = items.hashCode();
    }

    private static List<Optional<ItemStackTemplate>> emptyContents(final int size) {
        return new ArrayList(Collections.nCopies(size, Optional.empty()));
    }

    private static ItemContainerContents fromSlots(final List<Slot> slots) {
        OptionalInt maxSlotIndex = slots.stream().mapToInt((v0) -> {
            return v0.index();
        }).max();
        if (maxSlotIndex.isEmpty()) {
            return EMPTY;
        }
        List<Optional<ItemStackTemplate>> items = emptyContents(maxSlotIndex.getAsInt() + 1);
        for (Slot slot : slots) {
            items.set(slot.index(), Optional.of(slot.item()));
        }
        return new ItemContainerContents(items);
    }

    public static ItemContainerContents fromItems(final List<ItemStack> itemStacks) {
        int lastNonEmptySlot = findLastNonEmptySlot(itemStacks);
        if (lastNonEmptySlot == -1) {
            return EMPTY;
        }
        List<Optional<ItemStackTemplate>> items = emptyContents(lastNonEmptySlot + 1);
        for (int i = 0; i <= lastNonEmptySlot; i++) {
            ItemStack sourceStack = itemStacks.get(i);
            if (!sourceStack.isEmpty()) {
                items.set(i, Optional.of(ItemStackTemplate.fromNonEmptyStack(sourceStack)));
            }
        }
        return new ItemContainerContents(items);
    }

    private static int findLastNonEmptySlot(final List<ItemStack> itemStacks) {
        for (int i = itemStacks.size() - 1; i >= 0; i--) {
            if (!itemStacks.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private List<Slot> asSlots() {
        List<Slot> slots = new ArrayList<>();
        for (int i = 0; i < this.items.size(); i++) {
            Optional<ItemStackTemplate> item = this.items.get(i);
            if (item.isPresent()) {
                slots.add(new Slot(i, item.get()));
            }
        }
        return slots;
    }

    private ItemStack createStackFromSlot(final int slot) {
        if (slot < this.items.size()) {
            Optional<ItemStackTemplate> slotContents = this.items.get(slot);
            if (slotContents.isPresent()) {
                return slotContents.get().create();
            }
        }
        return ItemStack.EMPTY;
    }

    public void copyInto(final NonNullList<ItemStack> destination) {
        for (int i = 0; i < destination.size(); i++) {
            destination.set(i, createStackFromSlot(i));
        }
    }

    public ItemStack copyOne() {
        return createStackFromSlot(0);
    }

    @Override // net.minecraft.world.item.component.ContainerComponent
    public Stream<ItemStack> itemCopies() {
        return this.items.stream().map(i -> {
            return (ItemStack) i.map((v0) -> {
                return v0.create();
            }).orElse(ItemStack.EMPTY);
        });
    }

    private Stream<ItemStackTemplate> nonEmptyItemsStream() {
        return this.items.stream().flatMap((v0) -> {
            return v0.stream();
        });
    }

    public Stream<ItemStack> nonEmptyItemCopyStream() {
        return nonEmptyItemsStream().map((v0) -> {
            return v0.create();
        });
    }

    public Iterable<ItemStackTemplate> nonEmptyItems() {
        return () -> {
            return nonEmptyItemsStream().iterator();
        };
    }

    @Override // net.minecraft.world.item.component.ContainerComponent
    public int size() {
        return this.items.size();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.world.item.component.ContainerComponent
    public ItemContainerContents copyWithContents(final Stream<ItemStack> newContents) {
        return fromItems(newContents.toList());
    }

    @Override // net.minecraft.world.item.component.ContainerComponent
    /* renamed from: asMutable */
    public ContainerComponent.Mutable<ItemContainerContents> asMutable2() {
        List<ItemStack> itemsList = new ArrayList<>(this.items.size());
        for (Optional<ItemStackTemplate> item : this.items) {
            itemsList.add((ItemStack) item.map((v0) -> {
                return v0.create();
            }).orElse(ItemStack.EMPTY));
        }
        return new Mutable(itemsList);
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof ItemContainerContents) {
            ItemContainerContents contents = (ItemContainerContents) obj;
            if (this.items.equals(contents.items)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.hashCode;
    }

    @Override // net.minecraft.world.item.component.TooltipProvider
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> consumer, final TooltipFlag flag, final DataComponentGetter components) {
        int lineCount = 0;
        int itemCount = 0;
        for (Optional<ItemStackTemplate> item : this.items) {
            if (!item.isEmpty()) {
                itemCount++;
                if (lineCount <= 4) {
                    lineCount++;
                    ItemStack itemStack = item.get().create();
                    consumer.accept(Component.translatable("item.container.item_count", Integer.valueOf(itemStack.getCount()), itemStack.getHoverName()));
                }
            }
        }
        if (itemCount - lineCount > 0) {
            consumer.accept(Component.translatable("item.container.more_items", Integer.valueOf(itemCount - lineCount)).withStyle(ChatFormatting.ITALIC));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/component/ItemContainerContents$Slot.class */
    private static final class Slot extends Record {
        private final int index;
        private final ItemStackTemplate item;
        public static final Codec<Slot> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.intRange(0, 255).fieldOf("slot").forGetter((v0) -> {
                return v0.index();
            }), ItemStackTemplate.CODEC.fieldOf(DecoratedPotBlockEntity.TAG_ITEM).forGetter((v0) -> {
                return v0.item();
            })).apply(i, (v1, v2) -> {
                return new Slot(v1, v2);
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.component.ItemContainerContents.Slot.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.component.ItemContainerContents.Slot.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.component.ItemContainerContents.Slot.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.component.ItemContainerContents.Slot.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.item.component.ItemContainerContents.Slot.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.component.ItemContainerContents.Slot.equals(java.lang.Object):boolean");
        }

        private Slot(int index, ItemStackTemplate item) {
            this.index = index;
            this.item = item;
        }

        public int index() {
            return this.index;
        }

        public ItemStackTemplate item() {
            return this.item;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/component/ItemContainerContents$Mutable.class */
    public static class Mutable extends GrowableMutableContainer<ItemContainerContents> {
        private Mutable(final List<ItemStack> items) {
            super(items);
        }

        @Override // net.minecraft.world.item.component.GrowableMutableContainer
        public boolean canInsertNewSlots() {
            return this.items.size() < 256;
        }

        @Override // net.minecraft.world.item.component.ContainerComponent.Mutable
        public ItemContainerContents toImmutable() {
            return ItemContainerContents.fromItems(this.items);
        }
    }
}
