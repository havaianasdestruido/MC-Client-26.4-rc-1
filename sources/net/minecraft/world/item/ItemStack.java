package net.minecraft.world.item;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.NullOps;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gameevent.GameEvent;
import org.apache.commons.lang3.function.TriConsumer;
import org.apache.commons.lang3.math.Fraction;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/item/ItemStack.class */
public final class ItemStack implements DataComponentHolder, ItemInstance {
    private static final List<Component> OP_NBT_WARNING = List.of(Component.translatable("item.op_warning.line1").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), Component.translatable("item.op_warning.line2").withStyle(ChatFormatting.RED), Component.translatable("item.op_warning.line3").withStyle(ChatFormatting.RED));
    private static final Component UNBREAKABLE_TOOLTIP = Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE);
    private static final Component INTANGIBLE_TOOLTIP = Component.translatable("item.intangible").withStyle(ChatFormatting.GRAY);
    public static final MapCodec<ItemStack> MAP_CODEC = MapCodec.recursive("ItemStack", subCodec -> {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(Item.CODEC_WITH_BOUND_COMPONENTS.fieldOf("id").forGetter((v0) -> {
                return v0.typeHolder();
            }), ExtraCodecs.optionalAlwaysPresentFieldOf(ExtraCodecs.intRange(1, 99), ItemInstance.FIELD_COUNT, 1).forGetter((v0) -> {
                return v0.getCount();
            }), DataComponentPatch.CODEC.optionalFieldOf(ItemInstance.FIELD_COMPONENTS, DataComponentPatch.EMPTY).forGetter(s -> {
                return s.components.asPatch();
            })).apply(i, (v1, v2, v3) -> {
                return new ItemStack(v1, v2, v3);
            });
        });
    });
    public static final Codec<ItemStack> CODEC;
    public static final Codec<ItemStack> OPTIONAL_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_UNTRUSTED_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> OPTIONAL_LIST_STREAM_CODEC;
    private static final Logger LOGGER;
    public static final ItemStack EMPTY;
    private static final Component DISABLED_ITEM_TOOLTIP;
    private int count;
    private int popTime;
    @Deprecated
    private final Holder<Item> item;
    private final PatchedDataComponentMap components;

    static {
        MapCodec<ItemStack> mapCodec = MAP_CODEC;
        Objects.requireNonNull(mapCodec);
        CODEC = Codec.lazyInitialized(this::codec);
        OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(itemStack -> {
            return (ItemStack) itemStack.orElse(EMPTY);
        }, itemStack2 -> {
            return itemStack2.isEmpty() ? Optional.empty() : Optional.of(itemStack2);
        });
        OPTIONAL_STREAM_CODEC = createOptionalStreamCodec(DataComponentPatch.STREAM_CODEC);
        OPTIONAL_UNTRUSTED_STREAM_CODEC = createOptionalStreamCodec(DataComponentPatch.DELIMITED_STREAM_CODEC);
        STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() { // from class: net.minecraft.world.item.ItemStack.2
            @Override // net.minecraft.network.codec.StreamDecoder
            public ItemStack decode(final RegistryFriendlyByteBuf input) {
                ItemStack itemStack3 = ItemStack.OPTIONAL_STREAM_CODEC.decode(input);
                if (itemStack3.isEmpty()) {
                    throw new DecoderException("Empty ItemStack not allowed");
                }
                return itemStack3;
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final RegistryFriendlyByteBuf output, final ItemStack itemStack3) {
                if (itemStack3.isEmpty()) {
                    throw new EncoderException("Empty ItemStack not allowed");
                }
                ItemStack.OPTIONAL_STREAM_CODEC.encode(output, itemStack3);
            }
        };
        OPTIONAL_LIST_STREAM_CODEC = OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.collection(NonNullList::createWithCapacity));
        LOGGER = LogUtils.getLogger();
        EMPTY = new ItemStack((Void) null);
        DISABLED_ITEM_TOOLTIP = Component.translatable("item.disabled").withStyle(ChatFormatting.RED);
    }

    public static DataResult<ItemStack> validateStrict(final ItemStack itemStack) {
        DataResult<?> result = validateComponents(itemStack.getComponents());
        if (result.isError()) {
            return result.map(unit -> {
                return itemStack;
            });
        }
        if (itemStack.getCount() > itemStack.getMaxStackSize()) {
            return DataResult.error(() -> {
                return "Item stack with stack size of " + itemStack.getCount() + " was larger than maximum: " + itemStack.getMaxStackSize();
            });
        }
        if (itemStack.isBroken()) {
            return DataResult.error(() -> {
                return "Item stack damage " + itemStack.getDamageValue() + " was equal to or greater than maximum: " + itemStack.getMaxDamage();
            });
        }
        return DataResult.success(itemStack);
    }

    private static StreamCodec<RegistryFriendlyByteBuf, ItemStack> createOptionalStreamCodec(final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> patchCodec) {
        return new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() { // from class: net.minecraft.world.item.ItemStack.1
            @Override // net.minecraft.network.codec.StreamDecoder
            public ItemStack decode(final RegistryFriendlyByteBuf input) {
                int count = input.readVarInt();
                if (count <= 0) {
                    return ItemStack.EMPTY;
                }
                Holder<Item> item = Item.STREAM_CODEC.decode(input);
                DataComponentPatch patch = (DataComponentPatch) StreamCodec.this.decode(input);
                return new ItemStack(item, count, patch);
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final RegistryFriendlyByteBuf output, final ItemStack itemStack) {
                if (itemStack.isEmpty()) {
                    output.writeVarInt(0);
                    return;
                }
                output.writeVarInt(itemStack.getCount());
                Item.STREAM_CODEC.encode(output, itemStack.typeHolder());
                StreamCodec.this.encode(output, itemStack.components.asPatch());
            }
        };
    }

    public static StreamCodec<RegistryFriendlyByteBuf, ItemStack> validatedStreamCodec(final StreamCodec<RegistryFriendlyByteBuf, ItemStack> codec) {
        return new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() { // from class: net.minecraft.world.item.ItemStack.3
            @Override // net.minecraft.network.codec.StreamDecoder
            public ItemStack decode(final RegistryFriendlyByteBuf input) {
                ItemStack itemStack = (ItemStack) StreamCodec.this.decode(input);
                if (!itemStack.isEmpty()) {
                    RegistryOps<Unit> ops = input.registries().createSerializationContext(NullOps.INSTANCE);
                    ItemStack.CODEC.encodeStart(ops, itemStack).getOrThrow(DecoderException::new);
                }
                return itemStack;
            }

            @Override // net.minecraft.network.codec.StreamEncoder
            public void encode(final RegistryFriendlyByteBuf output, final ItemStack value) {
                StreamCodec.this.encode(output, value);
            }
        };
    }

    public Optional<TooltipComponent> getTooltipImage() {
        return getItem().getTooltipImage(this);
    }

    @Override // net.minecraft.core.component.DataComponentHolder
    public DataComponentMap getComponents() {
        return !isEmpty() ? this.components : DataComponentMap.EMPTY;
    }

    public DataComponentMap getPrototype() {
        return !isEmpty() ? typeHolder().components() : DataComponentMap.EMPTY;
    }

    public DataComponentPatch getComponentsPatch() {
        return !isEmpty() ? this.components.asPatch() : DataComponentPatch.EMPTY;
    }

    public DataComponentMap immutableComponents() {
        return !isEmpty() ? this.components.toImmutableMap() : DataComponentMap.EMPTY;
    }

    public boolean hasNonDefault(final DataComponentType<?> type) {
        return !isEmpty() && this.components.hasNonDefault(type);
    }

    public ItemStack(final ItemLike item, final int count) {
        this(item.asItem().builtInRegistryHolder(), count);
    }

    public ItemStack(final ItemLike item) {
        this(item.asItem().builtInRegistryHolder(), 1);
    }

    public ItemStack(final Holder<Item> item, final int count) {
        this(item, count, new PatchedDataComponentMap(item.components()));
    }

    public ItemStack(final Holder<Item> item) {
        this(item, 1);
    }

    public ItemStack(final Holder<Item> item, final int count, final DataComponentPatch components) {
        this(item, count, PatchedDataComponentMap.fromPatch(item.components(), components));
    }

    private ItemStack(final Holder<Item> item, final int count, final PatchedDataComponentMap components) {
        this.item = item;
        this.count = count;
        this.components = components;
    }

    private ItemStack(final Void nullMarker) {
        this.item = null;
        this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
    }

    private static DataResult<?> validateComponents(final DataComponentMap components) {
        if (components.has(DataComponents.MAX_DAMAGE) && ((Integer) components.getOrDefault(DataComponents.MAX_STACK_SIZE, 1)).intValue() > 1) {
            return DataResult.error(() -> {
                return "Item cannot be both damageable and stackable";
            });
        }
        ItemContainerContents container = (ItemContainerContents) components.get(DataComponents.CONTAINER);
        if (container != null) {
            DataResult<?> validationContents = validateContainedItemSizes(container.nonEmptyItems());
            if (validationContents.isError()) {
                return validationContents;
            }
        }
        BundleContents bundle = (BundleContents) components.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            DataResult<?> validationResult = validateContainedItemSizes(bundle.items());
            if (validationResult.isError()) {
                return validationResult;
            }
            DataResult<Fraction> weight = bundle.weight();
            if (weight.isError()) {
                return weight;
            }
        }
        ChargedProjectiles chargedProjectiles = (ChargedProjectiles) components.get(DataComponents.CHARGED_PROJECTILES);
        if (chargedProjectiles != null) {
            DataResult<?> validationResult2 = validateContainedItemSizes(chargedProjectiles.items());
            if (validationResult2.isError()) {
                return validationResult2;
            }
        }
        return DataResult.success(Unit.INSTANCE);
    }

    private static DataResult<?> validateContainedItemSizes(final Iterable<? extends ItemInstance> items) {
        for (ItemInstance item : items) {
            int itemCount = item.count();
            int maxStackSize = item.getMaxStackSize();
            if (itemCount > maxStackSize) {
                return DataResult.error(() -> {
                    return "Item stack with count of " + itemCount + " was larger than maximum: " + maxStackSize;
                });
            }
        }
        return DataResult.success(Unit.INSTANCE);
    }

    public boolean isEmpty() {
        return this == EMPTY || this.item.value() == Items.AIR || this.count <= 0;
    }

    public boolean isItemEnabled(final FeatureFlagSet enabledFeatures) {
        return isEmpty() || getItem().isEnabled(enabledFeatures);
    }

    public ItemStack split(final int amount) {
        int realAmount = Math.min(amount, getCount());
        ItemStack result = copyWithCount(realAmount);
        shrink(realAmount);
        return result;
    }

    public ItemStack copyAndClear() {
        if (isEmpty()) {
            return EMPTY;
        }
        ItemStack result = copy();
        setCount(0);
        return result;
    }

    public Item getItem() {
        return typeHolder().value();
    }

    @Override // net.minecraft.core.TypedInstance
    public Holder<Item> typeHolder() {
        return isEmpty() ? Items.AIR.builtInRegistryHolder() : this.item;
    }

    public boolean is(final Predicate<Holder<Item>> item) {
        return item.test(typeHolder());
    }

    public InteractionResult useOn(final UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player != null && !player.getAbilities().mayBuild && !canPlaceOnBlockInAdventureMode(new BlockInWorld(context.getLevel(), pos, false))) {
            return InteractionResult.PASS;
        }
        ItemStack stackBeforeUse = copy();
        Item usedItem = getItem();
        InteractionResult result = usedItem.useOn(context);
        if (player != null && (result instanceof InteractionResult.Success)) {
            InteractionResult.Success success = (InteractionResult.Success) result;
            if (success.wasItemInteraction()) {
                player.awardStat(Stats.ITEM_USED.get(usedItem));
                return transformAfterSuccessfulInteraction(success, player, stackBeforeUse);
            }
        }
        return result;
    }

    public InteractionResult.Success transformAfterSuccessfulInteraction(final InteractionResult.Success success, final Player player, final ItemStack stackBeforeUse) {
        ItemStack transformTo = success.heldItemTransformedTo() == null ? this : success.heldItemTransformedTo();
        ItemStack resultItemStack = transformTo.applyAfterUseComponentSideEffects(player, stackBeforeUse);
        return success.heldItemTransformedTo(resultItemStack);
    }

    public float getDestroySpeed(final BlockState state) {
        return getItem().getDestroySpeed(this, state);
    }

    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack stackBeforeUse = copy();
        boolean isInstantlyUsed = getUseDuration(player) <= 0;
        InteractionResult result = getItem().use(level, player, hand);
        if (isInstantlyUsed && (result instanceof InteractionResult.Success)) {
            InteractionResult.Success success = (InteractionResult.Success) result;
            return transformAfterSuccessfulInteraction(success, player, stackBeforeUse);
        }
        return result;
    }

    public ItemStack finishUsingItem(final Level level, final LivingEntity livingEntity) {
        ItemStack stackBeforeUse = copy();
        ItemStack result = getItem().finishUsingItem(this, level, livingEntity);
        return result.applyAfterUseComponentSideEffects(livingEntity, stackBeforeUse);
    }

    private ItemStack applyAfterUseComponentSideEffects(final LivingEntity user, final ItemStack stackBeforeUsing) {
        UseRemainder useRemainder = (UseRemainder) stackBeforeUsing.get(DataComponents.USE_REMAINDER);
        UseCooldown useCooldown = (UseCooldown) stackBeforeUsing.get(DataComponents.USE_COOLDOWN);
        int stackCountBeforeUsing = stackBeforeUsing.getCount();
        ItemStack result = this;
        if (useRemainder != null) {
            boolean hasInfiniteMaterials = user.hasInfiniteMaterials();
            Objects.requireNonNull(user);
            result = useRemainder.convertIntoRemainder(result, stackCountBeforeUsing, hasInfiniteMaterials, this::handleExtraItemsCreatedOnUse);
        }
        if (useCooldown != null) {
            useCooldown.apply(stackBeforeUsing, user);
        }
        return result;
    }

    public boolean isStackable() {
        return getMaxStackSize() > 1 && !(isDamageableItem() && isDamaged());
    }

    public boolean isDamageableItem() {
        return has(DataComponents.MAX_DAMAGE) && !has(DataComponents.UNBREAKABLE) && has(DataComponents.DAMAGE);
    }

    public boolean isDamaged() {
        return isDamageableItem() && getDamageValue() > 0;
    }

    public int getDamageValue() {
        return Math.clamp(((Integer) getOrDefault(DataComponents.DAMAGE, 0)).intValue(), 0, getMaxDamage());
    }

    public void setDamageValue(final int value) {
        set(DataComponents.DAMAGE, Integer.valueOf(Math.clamp(value, 0, getMaxDamage())));
    }

    public int getMaxDamage() {
        return ((Integer) getOrDefault(DataComponents.MAX_DAMAGE, 0)).intValue();
    }

    public boolean isBroken() {
        return isDamageableItem() && getDamageValue() >= getMaxDamage();
    }

    public boolean nextDamageWillBreak() {
        return isDamageableItem() && getDamageValue() >= getMaxDamage() - 1;
    }

    public void hurtAndBreak(final int amount, final ServerLevel level, final ServerPlayer player, final Consumer<ItemStack> onBreak) {
        int newAmount = processDurabilityChange(amount, level, player);
        if (newAmount != 0) {
            applyDamage(getDamageValue() + newAmount, player, onBreak);
        }
    }

    private int processDurabilityChange(final int amount, final ServerLevel level, final ServerPlayer player) {
        if (!isDamageableItem()) {
            return 0;
        }
        if (player != null && player.hasInfiniteMaterials()) {
            return 0;
        }
        if (amount > 0) {
            return EnchantmentHelper.processDurabilityChange(level, this, amount);
        }
        return amount;
    }

    private void applyDamage(final int newDamage, final ServerPlayer player, final Consumer<ItemStack> onBreak) {
        if (player != null) {
            CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(player, this, newDamage);
        }
        setDamageValue(newDamage);
        if (isBroken()) {
            ItemStack broken = copy();
            shrink(1);
            onBreak.accept(broken);
        }
    }

    public void hurtWithoutBreaking(final int amount, final Player player) {
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            int newAmount = processDurabilityChange(amount, serverPlayer.level(), serverPlayer);
            if (newAmount == 0) {
                return;
            }
            int newDamage = Math.min(getDamageValue() + newAmount, getMaxDamage() - 1);
            applyDamage(newDamage, serverPlayer, i -> {
            });
        }
    }

    public void hurtAndBreak(final int amount, final LivingEntity owner, final InteractionHand hand) {
        hurtAndBreak(amount, owner, hand.asEquipmentSlot());
    }

    public void hurtAndBreak(final int amount, final LivingEntity owner, final EquipmentSlot slot) {
        ServerPlayer serverPlayer;
        Level level = owner.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (owner instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) owner;
                serverPlayer = player;
            } else {
                serverPlayer = null;
            }
            hurtAndBreak(amount, serverLevel, serverPlayer, brokenItem -> {
                owner.onEquippedItemBroken(brokenItem, slot);
            });
        }
    }

    public ItemStack hurtAndConvertOnBreak(final int amount, final ItemLike newItem, final LivingEntity owner, final EquipmentSlot slot) {
        hurtAndBreak(amount, owner, slot);
        if (isEmpty()) {
            ItemStack replacement = transmuteCopyIgnoreEmpty(newItem, 1);
            if (replacement.isDamageableItem()) {
                replacement.setDamageValue(0);
            }
            return replacement;
        }
        return this;
    }

    public boolean isBarVisible() {
        return getItem().isBarVisible(this);
    }

    public int getBarWidth() {
        return getItem().getBarWidth(this);
    }

    public int getBarColor() {
        return getItem().getBarColor(this);
    }

    public boolean overrideStackedOnOther(final Slot slot, final ClickAction clickAction, final Player player) {
        return getItem().overrideStackedOnOther(this, slot, clickAction, player);
    }

    public boolean overrideOtherStackedOnMe(final ItemStack other, final Slot slot, final ClickAction clickAction, final Player player, final SlotAccess carriedItem) {
        return getItem().overrideOtherStackedOnMe(this, other, slot, clickAction, player, carriedItem);
    }

    public boolean hurtEnemy(final LivingEntity mob, final LivingEntity attacker) {
        Item usedItem = getItem();
        usedItem.hurtEnemy(this, mob, attacker);
        if (has(DataComponents.WEAPON)) {
            if (attacker instanceof Player) {
                Player player = (Player) attacker;
                player.awardStat(Stats.ITEM_USED.get(usedItem));
                return true;
            }
            return true;
        }
        return false;
    }

    public void postHurtEnemy(final LivingEntity mob, final LivingEntity attacker) {
        getItem().postHurtEnemy(this, mob, attacker);
        Weapon weapon = (Weapon) get(DataComponents.WEAPON);
        if (weapon != null) {
            hurtAndBreak(weapon.itemDamagePerAttack(), attacker, EquipmentSlot.MAINHAND);
        }
    }

    public void mineBlock(final Level level, final BlockState state, final BlockPos pos, final Player owner) {
        Item usedItem = getItem();
        if (usedItem.mineBlock(this, level, state, pos, owner)) {
            owner.awardStat(Stats.ITEM_USED.get(usedItem));
        }
    }

    public boolean isCorrectToolForDrops(final BlockState state) {
        return getItem().isCorrectToolForDrops(this, state);
    }

    public InteractionResult interactLivingEntity(final Player player, final LivingEntity target, final InteractionHand hand) {
        InteractionResult result;
        Equippable equippable = (Equippable) get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.equipOnInteract() && (result = equippable.equipOnTarget(player, target, this)) != InteractionResult.PASS) {
            return result;
        }
        return getItem().interactLivingEntity(this, player, target, hand);
    }

    public ItemStack copy() {
        if (isEmpty()) {
            return EMPTY;
        }
        ItemStack copy = new ItemStack(typeHolder(), this.count, this.components.copy());
        copy.setPopTime(getPopTime());
        return copy;
    }

    public ItemStack copyWithCount(final int count) {
        if (isEmpty()) {
            return EMPTY;
        }
        ItemStack copy = copy();
        copy.setCount(count);
        return copy;
    }

    public ItemStack transmuteCopy(final ItemLike newItem) {
        return transmuteCopy(newItem, getCount());
    }

    public ItemStack transmuteCopy(final ItemLike newItem, final int newCount) {
        if (isEmpty()) {
            return EMPTY;
        }
        return transmuteCopyIgnoreEmpty(newItem, newCount);
    }

    private ItemStack transmuteCopyIgnoreEmpty(final ItemLike newItem, final int newCount) {
        return new ItemStack(newItem.asItem().builtInRegistryHolder(), newCount, this.components.asPatch());
    }

    public static boolean matches(final ItemStack a, final ItemStack b) {
        if (a == b) {
            return true;
        }
        if (a.getCount() != b.getCount()) {
            return false;
        }
        return isSameItemSameComponents(a, b);
    }

    @Deprecated
    public static boolean listMatches(final List<ItemStack> left, final List<ItemStack> right) {
        if (left.size() != right.size()) {
            return false;
        }
        for (int i = 0; i < left.size(); i++) {
            if (!matches(left.get(i), right.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isSameItem(final ItemStack a, final ItemStack b) {
        return a.is((ItemStack) b.getItem());
    }

    public static boolean isSameItemSameComponents(final ItemStack a, final ItemStack b) {
        if (!a.is((ItemStack) b.getItem())) {
            return false;
        }
        if (a.isEmpty() && b.isEmpty()) {
            return true;
        }
        return Objects.equals(a.components, b.components);
    }

    public static boolean matchesIgnoringComponents(final ItemStack a, final ItemStack b, final Predicate<DataComponentType<?>> ignoredPredicate) {
        if (a == b) {
            return true;
        }
        if (a.getCount() != b.getCount() || !a.is((ItemStack) b.getItem())) {
            return false;
        }
        if (a.isEmpty() && b.isEmpty()) {
            return true;
        }
        if (a.components.size() != b.components.size()) {
            return false;
        }
        for (DataComponentType<?> type : a.components.keySet()) {
            Object componentA = a.components.get(type);
            Object componentB = b.components.get(type);
            if (componentA == null || componentB == null) {
                return false;
            }
            if (!Objects.equals(componentA, componentB) && !ignoredPredicate.test(type)) {
                return false;
            }
        }
        return true;
    }

    public static MapCodec<ItemStack> lenientOptionalFieldOf(final String name) {
        return CODEC.lenientOptionalFieldOf(name).xmap(itemStack -> {
            return (ItemStack) itemStack.orElse(EMPTY);
        }, itemStack2 -> {
            return itemStack2.isEmpty() ? Optional.empty() : Optional.of(itemStack2);
        });
    }

    public static int hashItemAndComponents(final ItemStack item) {
        if (item != null) {
            int result = 31 + item.getItem().hashCode();
            return (31 * result) + item.getComponents().hashCode();
        }
        return 0;
    }

    @Deprecated
    public static int hashStackList(final List<ItemStack> items) {
        int result = 0;
        for (ItemStack item : items) {
            result = (result * 31) + hashItemAndComponents(item);
        }
        return result;
    }

    public String toString() {
        return getCount() + " " + String.valueOf(getItem());
    }

    public void inventoryTick(final Level level, final Entity owner, final EquipmentSlot slot) {
        if (this.popTime > 0) {
            this.popTime--;
        }
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            getItem().inventoryTick(this, serverLevel, owner, slot);
        }
    }

    public void onCraftedBy(final Player player, final int craftCount) {
        player.awardStat(Stats.ITEM_CRAFTED.get(getItem()), craftCount);
        getItem().onCraftedBy(this, player);
    }

    public void onCraftedBySystem(final Level level) {
        getItem().onCraftedPostProcess(this, level);
    }

    public int getUseDuration(final LivingEntity user) {
        return getItem().getUseDuration(this, user);
    }

    public ItemUseAnimation getUseAnimation() {
        return getItem().getUseAnimation(this);
    }

    public void releaseUsing(final Level level, final LivingEntity entity, final int remainingTime) {
        ItemStack withSideEffects;
        ItemStack stackBeforeUsing = copy();
        if (getItem().releaseUsing(this, level, entity, remainingTime) && (withSideEffects = applyAfterUseComponentSideEffects(entity, stackBeforeUsing)) != this) {
            entity.setItemInHand(entity.getUsedItemHand(), withSideEffects);
        }
    }

    public void causeUseVibration(final Entity causer, final Holder.Reference<GameEvent> event) {
        UseEffects useEffects = (UseEffects) get(DataComponents.USE_EFFECTS);
        if (useEffects != null && useEffects.interactVibrations()) {
            causer.gameEvent(event);
        }
    }

    public boolean useOnRelease() {
        return getItem().useOnRelease(this);
    }

    public <T> T set(final DataComponentType<T> type, final T value) {
        return (T) this.components.set(type, value);
    }

    public <T> T set(final TypedDataComponent<T> value) {
        return (T) this.components.set(value);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> void copyFrom(final DataComponentType<T> type, final DataComponentGetter source) {
        set(type, source.get(type));
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T, U> T update(final DataComponentType<T> type, final T defaultValue, final U value, final BiFunction<T, U, T> combiner) {
        return (T) set(type, combiner.apply(getOrDefault(type, defaultValue), value));
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> T update(final DataComponentType<T> type, final T defaultValue, final UnaryOperator<T> function) {
        return (T) set(type, function.apply(getOrDefault(type, defaultValue)));
    }

    public <T> T remove(final DataComponentType<? extends T> type) {
        return (T) this.components.remove(type);
    }

    public void applyComponentsAndValidate(final DataComponentPatch patch) {
        DataComponentPatch oldPatch = this.components.asPatch();
        this.components.applyPatch(patch);
        Optional<DataResult.Error<ItemStack>> validationError = validateStrict(this).error();
        if (validationError.isPresent()) {
            LOGGER.error("Failed to apply component patch '{}' to item: '{}'", patch, validationError.get().message());
            this.components.restorePatch(oldPatch);
        }
    }

    public void applyComponents(final DataComponentPatch patch) {
        this.components.applyPatch(patch);
    }

    public void applyComponents(final DataComponentMap components) {
        this.components.setAll(components);
    }

    public Component getHoverName() {
        Component customName = getCustomName();
        if (customName != null) {
            return customName;
        }
        return getItemName();
    }

    public Component getCustomName() {
        Component customName = (Component) get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            return customName;
        }
        WrittenBookContent content = (WrittenBookContent) get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (content != null) {
            String title = content.title().raw();
            if (!StringUtil.isBlank(title)) {
                return Component.literal(title);
            }
            return null;
        }
        return null;
    }

    public Component getItemName() {
        return getItem().getName(this);
    }

    public Component getStyledHoverName() {
        MutableComponent hoverName = Component.empty().append(getHoverName()).withStyle(getRarity().color());
        if (has(DataComponents.CUSTOM_NAME)) {
            hoverName.withStyle(ChatFormatting.ITALIC);
        }
        return hoverName;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> void addToTooltip(final DataComponentType<T> type, final TooltipProvider.Getter<T> tooltipGetter, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> consumer, final TooltipFlag flag) {
        Object obj = get(type);
        if (obj != null && display.shows(type)) {
            tooltipGetter.get(obj).addToTooltip(context, consumer, flag, this.components);
        }
    }

    public <T extends TooltipProvider> void addToTooltip(final DataComponentType<T> type, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> consumer, final TooltipFlag flag) {
        addToTooltip(type, c -> {
            return c;
        }, context, display, consumer, flag);
    }

    public List<Component> getTooltipLines(final Item.TooltipContext context, final Player player, final TooltipFlag tooltipFlag) {
        TooltipDisplay display = (TooltipDisplay) getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!tooltipFlag.isCreative() && display.hideTooltip()) {
            boolean shouldPrintOpWarning = getItem().shouldPrintOpWarning(this, player);
            return shouldPrintOpWarning ? OP_NBT_WARNING : List.of();
        }
        List<Component> lines = new ArrayList<>();
        lines.add(getStyledHoverName());
        Objects.requireNonNull(lines);
        addDetailsToTooltip(context, display, player, tooltipFlag, (v1) -> {
            r5.add(v1);
        });
        return lines;
    }

    public void addDetailsToTooltip(final Item.TooltipContext context, final TooltipDisplay display, final Player player, final TooltipFlag tooltipFlag, final Consumer<Component> builder) {
        getItem().appendHoverText(this, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.TROPICAL_FISH_PATTERN, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.INSTRUMENT, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.MAP_ID, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.BEES, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.CONTAINER_LOOT, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.CONTAINER, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.BANNER_PATTERNS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.POT_DECORATIONS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.WRITTEN_BOOK_CONTENT, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.CHARGED_PROJECTILES, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.FIREWORKS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.FIREWORK_EXPLOSION, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.POTION_CONTENTS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.JUKEBOX_PLAYABLE, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.TRIM, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.STORED_ENCHANTMENTS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.ENCHANTMENTS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.DYED_COLOR, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.PROFILE, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.LORE, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.SULFUR_CUBE_CONTENT, context, display, builder, tooltipFlag);
        addAttributeTooltips(builder, display, player);
        addUnitComponentToTooltip(DataComponents.INTANGIBLE_PROJECTILE, INTANGIBLE_TOOLTIP, display, builder);
        addUnitComponentToTooltip(DataComponents.UNBREAKABLE, UNBREAKABLE_TOOLTIP, display, builder);
        addToTooltip(DataComponents.SIGN_TEXT_FRONT, SignText.FRONT_TEXT, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.SIGN_TEXT_BACK, SignText.BACK_TEXT, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.SUSPICIOUS_STEW_EFFECTS, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.BLOCK_STATE, context, display, builder, tooltipFlag);
        addToTooltip(DataComponents.ENTITY_DATA, context, display, builder, tooltipFlag);
        if ((is((ItemStack) Items.SPAWNER) || is((ItemStack) Items.TRIAL_SPAWNER)) && display.shows(DataComponents.BLOCK_ENTITY_DATA)) {
            TypedEntityData<BlockEntityType<?>> blockEntityData = (TypedEntityData) get(DataComponents.BLOCK_ENTITY_DATA);
            Spawner.appendHoverText(blockEntityData, builder, BaseSpawner.SPAWN_DATA_TAG);
        }
        AdventureModePredicate canBreak = (AdventureModePredicate) get(DataComponents.CAN_BREAK);
        if (canBreak != null && display.shows(DataComponents.CAN_BREAK)) {
            builder.accept(CommonComponents.EMPTY);
            builder.accept(AdventureModePredicate.CAN_BREAK_HEADER);
            canBreak.addToTooltip(builder);
        }
        AdventureModePredicate canPlaceOn = (AdventureModePredicate) get(DataComponents.CAN_PLACE_ON);
        if (canPlaceOn != null && display.shows(DataComponents.CAN_PLACE_ON)) {
            builder.accept(CommonComponents.EMPTY);
            builder.accept(AdventureModePredicate.CAN_PLACE_HEADER);
            canPlaceOn.addToTooltip(builder);
        }
        if (tooltipFlag.isAdvanced()) {
            if (isDamaged() && display.shows(DataComponents.DAMAGE)) {
                builder.accept(Component.translatable("item.durability", Integer.valueOf(getMaxDamage() - getDamageValue()), Integer.valueOf(getMaxDamage())));
            }
            builder.accept(Component.literal(BuiltInRegistries.ITEM.getKey(getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY));
            int count = this.components.size();
            if (count > 0) {
                builder.accept(Component.translatable("item.components", Integer.valueOf(count)).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (player != null && !getItem().isEnabled(player.level().enabledFeatures())) {
            builder.accept(DISABLED_ITEM_TOOLTIP);
        }
        boolean shouldPrintOpWarning = getItem().shouldPrintOpWarning(this, player);
        if (shouldPrintOpWarning) {
            OP_NBT_WARNING.forEach(builder);
        }
    }

    private void addUnitComponentToTooltip(final DataComponentType<?> dataComponentType, final Component component, final TooltipDisplay display, final Consumer<Component> builder) {
        if (has(dataComponentType) && display.shows(dataComponentType)) {
            builder.accept(component);
        }
    }

    private void addAttributeTooltips(final Consumer<Component> consumer, final TooltipDisplay display, final Player player) {
        EquipmentSlotGroup[] values;
        if (!display.shows(DataComponents.ATTRIBUTE_MODIFIERS)) {
            return;
        }
        for (EquipmentSlotGroup slot : EquipmentSlotGroup.values()) {
            MutableBoolean first = new MutableBoolean(true);
            forEachModifier(slot, attribute, modifier, tooltip -> {
                if (tooltip == ItemAttributeModifiers.Display.hidden()) {
                    return;
                }
                if (first.isTrue()) {
                    consumer.accept(CommonComponents.EMPTY);
                    consumer.accept(Component.translatable("item.modifiers." + slot.getSerializedName()).withStyle(ChatFormatting.GRAY));
                    first.setFalse();
                }
                tooltip.apply(consumer, player, attribute, modifier);
            });
        }
    }

    public boolean hasFoil() {
        Boolean enchantmentGlintOverride = (Boolean) get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        if (enchantmentGlintOverride != null) {
            return enchantmentGlintOverride.booleanValue();
        }
        return getItem().isFoil(this);
    }

    public Rarity getRarity() {
        Rarity baseRarity = (Rarity) getOrDefault(DataComponents.RARITY, Rarity.COMMON);
        if (!isEnchanted()) {
            return baseRarity;
        }
        switch (baseRarity) {
            case COMMON:
            case UNCOMMON:
                return Rarity.RARE;
            case RARE:
                return Rarity.EPIC;
            default:
                return baseRarity;
        }
    }

    public boolean isEnchantable() {
        ItemEnchantments enchantments;
        return has(DataComponents.ENCHANTABLE) && (enchantments = (ItemEnchantments) get(DataComponents.ENCHANTMENTS)) != null && enchantments.isEmpty();
    }

    public void enchant(final Holder<Enchantment> enchantment, final int level) {
        EnchantmentHelper.updateEnchantments(this, enchantments -> {
            enchantments.upgrade(enchantment, level);
        });
    }

    public boolean isEnchanted() {
        return !((ItemEnchantments) getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)).isEmpty();
    }

    public ItemEnchantments getEnchantments() {
        return (ItemEnchantments) getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    public void forEachModifier(final EquipmentSlotGroup slot, final TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer) {
        ItemAttributeModifiers modifiers = (ItemAttributeModifiers) getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        modifiers.forEach(slot, consumer);
        EnchantmentHelper.forEachModifier(this, slot, a, b -> {
            consumer.accept(a, b, ItemAttributeModifiers.Display.attributeModifiers());
        });
    }

    public void forEachModifier(final EquipmentSlot slot, final BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        ItemAttributeModifiers modifiers = (ItemAttributeModifiers) getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        modifiers.forEach(slot, consumer);
        EnchantmentHelper.forEachModifier(this, slot, consumer);
    }

    public Component getDisplayName() {
        MutableComponent hoverName = Component.empty().append(getHoverName());
        if (has(DataComponents.CUSTOM_NAME)) {
            hoverName.withStyle(ChatFormatting.ITALIC);
        }
        MutableComponent result = ComponentUtils.wrapInSquareBrackets(hoverName);
        if (!isEmpty()) {
            result.withStyle(getRarity().color()).withStyle(s -> {
                return s.withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(this)));
            });
        }
        return result;
    }

    public SwingAnimation getAttackAnimation() {
        return (SwingAnimation) getOrDefault(DataComponents.ATTACK_ANIMATION, SwingAnimation.DEFAULT);
    }

    public SwingAnimation getInteractAnimation() {
        return (SwingAnimation) getOrDefault(DataComponents.INTERACT_ANIMATION, SwingAnimation.DEFAULT);
    }

    public boolean canPlaceOnBlockInAdventureMode(final BlockInWorld blockInWorld) {
        AdventureModePredicate canPlaceOn = (AdventureModePredicate) get(DataComponents.CAN_PLACE_ON);
        return canPlaceOn != null && canPlaceOn.test(blockInWorld);
    }

    public boolean canBreakBlockInAdventureMode(final BlockInWorld blockInWorld) {
        AdventureModePredicate canBreak = (AdventureModePredicate) get(DataComponents.CAN_BREAK);
        return canBreak != null && canBreak.test(blockInWorld);
    }

    public int getPopTime() {
        return this.popTime;
    }

    public void setPopTime(final int popTime) {
        this.popTime = popTime;
    }

    public int getCount() {
        if (isEmpty()) {
            return 0;
        }
        return this.count;
    }

    @Override // net.minecraft.world.item.ItemInstance
    public int count() {
        return getCount();
    }

    public void setCount(final int count) {
        this.count = count;
    }

    public void limitSize(final int maxStackSize) {
        if (!isEmpty() && getCount() > maxStackSize) {
            setCount(maxStackSize);
        }
    }

    public void grow(final int amount) {
        setCount(getCount() + amount);
    }

    public void shrink(final int amount) {
        grow(-amount);
    }

    public void consume(final int amount, final LivingEntity owner) {
        if (owner == null || !owner.hasInfiniteMaterials()) {
            shrink(amount);
        }
    }

    public ItemStack consumeAndReturn(final int amount, final LivingEntity owner) {
        ItemStack split = copyWithCount(amount);
        consume(amount, owner);
        return split;
    }

    public void onUseTick(final Level level, final LivingEntity livingEntity, final int ticksRemaining) {
        Consumable consumable = (Consumable) get(DataComponents.CONSUMABLE);
        if (consumable != null && consumable.shouldEmitParticlesAndSounds(ticksRemaining)) {
            consumable.emitParticlesAndSounds(livingEntity.getRandom(), livingEntity, this, 5);
        }
        KineticWeapon kineticWeapon = (KineticWeapon) get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon != null && !level.isClientSide()) {
            kineticWeapon.damageEntities(this, ticksRemaining, livingEntity, livingEntity.getUsedItemHand().asEquipmentSlot());
        } else {
            getItem().onUseTick(level, livingEntity, this, ticksRemaining);
        }
    }

    public void onDestroyed(final ItemEntity itemEntity) {
        getItem().onDestroyed(itemEntity);
    }

    public boolean canBeHurtBy(final DamageSource source) {
        DamageResistant damageResistant = (DamageResistant) get(DataComponents.DAMAGE_RESISTANT);
        return damageResistant == null || !damageResistant.isResistantTo(source);
    }

    public boolean isValidRepairItem(final ItemStack repairItem) {
        Repairable repairable = (Repairable) get(DataComponents.REPAIRABLE);
        return repairable != null && repairable.isValidRepairItem(repairItem);
    }

    public boolean canDestroyBlock(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        return getItem().canDestroyBlock(this, state, level, pos, player);
    }

    public DamageSource getDamageSource(final LivingEntity attacker) {
        Optional or = Optional.ofNullable((Holder) get(DataComponents.DAMAGE_TYPE)).map(type -> {
            return new DamageSource(type, attacker);
        }).or(() -> {
            return Optional.ofNullable(getItem().getItemDamageSource(attacker));
        });
        Objects.requireNonNull(attacker);
        return (DamageSource) or.orElseGet(this::createDamageSource);
    }
}
