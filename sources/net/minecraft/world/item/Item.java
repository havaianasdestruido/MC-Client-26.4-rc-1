package net.minecraft.world.item;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.DependantName;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.VillagerFood;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.component.BrewingFuel;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.MobVisibility;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/item/Item.class */
public class Item implements ItemLike, FeatureElement {
    public static final Codec<Holder<Item>> CODEC = BuiltInRegistries.ITEM.holderByNameCodec().validate(item -> {
        return item.is(Items.AIR.builtInRegistryHolder()) ? DataResult.error(() -> {
            return "Item must not be minecraft:air";
        }) : DataResult.success(item);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Item>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ITEM);
    public static final Codec<Holder<Item>> CODEC_WITH_BOUND_COMPONENTS = CODEC.validate(item -> {
        if (!item.areComponentsBound()) {
            return DataResult.error(() -> {
                return "Item " + item.getRegisteredName() + " does not have components yet";
            });
        }
        return DataResult.success(item);
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Map<Block, Item> BY_BLOCK = new HashMap();
    public static final Identifier BASE_ATTACK_DAMAGE_ID = Identifier.withDefaultNamespace("base_attack_damage");
    public static final Identifier BASE_ATTACK_SPEED_ID = Identifier.withDefaultNamespace("base_attack_speed");
    public static final int DEFAULT_MAX_STACK_SIZE = 64;
    public static final int ABSOLUTE_MAX_STACK_SIZE = 99;
    public static final int MAX_BAR_WIDTH = 13;
    protected static final int APPROXIMATELY_INFINITE_USE_DURATION = 72000;
    private final Holder.Reference<Item> builtInRegistryHolder = BuiltInRegistries.ITEM.createIntrusiveHolder(this);
    private final ItemStackTemplate craftingRemainingItem;
    protected final String descriptionId;
    private final FeatureFlagSet requiredFeatures;

    public static int getId(final Item item) {
        if (item == null) {
            return 0;
        }
        return BuiltInRegistries.ITEM.getId(item);
    }

    public static Item byId(final int id) {
        return BuiltInRegistries.ITEM.byId(id);
    }

    @Deprecated
    public static Item byBlock(final Block block) {
        return BY_BLOCK.getOrDefault(block, Items.AIR);
    }

    public Item(final Properties properties) {
        this.descriptionId = properties.descriptionId.get(properties.itemIdOrThrow());
        DataComponentInitializers.Initializer<Item> componentInitializer = properties.finalizeInitializer();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(properties.itemIdOrThrow(), componentInitializer);
        this.craftingRemainingItem = properties.craftingRemainingItem;
        this.requiredFeatures = properties.requiredFeatures;
        if (DevUtil.IS_RUNNING_IN_IDE) {
            String className = getClass().getSimpleName();
            if (!className.endsWith("Item")) {
                LOGGER.error("Item classes should end with Item and {} doesn't.", className);
            }
        }
    }

    @Deprecated
    public Holder.Reference<Item> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    public DataComponentMap components() {
        return this.builtInRegistryHolder.components();
    }

    public int getDefaultMaxStackSize() {
        return ((Integer) components().getOrDefault(DataComponents.MAX_STACK_SIZE, 1)).intValue();
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/Item$Properties.class */
    public static class Properties {
        private static final DependantName<Item, String> BLOCK_DESCRIPTION_ID = id -> {
            return Util.makeDescriptionId("block", id.identifier());
        };
        private static final DependantName<Item, String> ITEM_DESCRIPTION_ID = id -> {
            return Util.makeDescriptionId(DecoratedPotBlockEntity.TAG_ITEM, id.identifier());
        };
        private ItemStackTemplate craftingRemainingItem;
        private ResourceKey<Item> id;
        private DataComponentInitializers.Initializer<Item> componentInitializer = builder, context, resourceKey -> {
            initDefault(builder, context);
        };
        private FeatureFlagSet requiredFeatures = FeatureFlags.VANILLA_SET;
        private DependantName<Item, String> descriptionId = ITEM_DESCRIPTION_ID;
        private final DependantName<Item, Identifier> model = (v0) -> {
            return v0.identifier();
        };

        /* JADX INFO: Access modifiers changed from: private */
        public static void initDefault(final DataComponentMap.Builder builder, final HolderLookup.Provider context) {
            builder.addAll(DataComponents.COMMON_ITEM_COMPONENTS);
            builder.set(DataComponents.DISPENSE_BEHAVIOR, context.getOrThrow(DispenseBehaviorIds.DEFAULT));
        }

        public Properties food(final FoodProperties foodProperties) {
            return food(foodProperties, Consumables.DEFAULT_FOOD);
        }

        public Properties food(final FoodProperties foodProperties, final Consumable consumable) {
            return component(DataComponents.FOOD, foodProperties).component(DataComponents.CONSUMABLE, consumable);
        }

        public Properties villagerFood(final int nutrition) {
            return component(DataComponents.VILLAGER_FOOD, new VillagerFood(nutrition));
        }

        public Properties usingConvertsTo(final Item item) {
            return component(DataComponents.USE_REMAINDER, new UseRemainder(new ItemStackTemplate(item)));
        }

        public Properties useCooldown(final float seconds) {
            return component(DataComponents.USE_COOLDOWN, new UseCooldown(seconds));
        }

        public Properties stacksTo(final int max) {
            return component(DataComponents.MAX_STACK_SIZE, Integer.valueOf(max));
        }

        public Properties durability(final int maxDamage) {
            component(DataComponents.MAX_DAMAGE, Integer.valueOf(maxDamage));
            component(DataComponents.MAX_STACK_SIZE, 1);
            component(DataComponents.DAMAGE, 0);
            return this;
        }

        public Properties craftRemainder(final Item craftingRemainingItem) {
            return craftRemainder(new ItemStackTemplate(craftingRemainingItem));
        }

        public Properties craftRemainder(final ItemStackTemplate craftingRemainingItem) {
            this.craftingRemainingItem = craftingRemainingItem;
            return this;
        }

        public Properties rarity(final Rarity rarity) {
            return component(DataComponents.RARITY, rarity);
        }

        public Properties fireResistant() {
            return delayedComponent(DataComponents.DAMAGE_RESISTANT, context -> {
                return new DamageResistant(context.getOrThrow(DamageTypeTags.IS_FIRE));
            });
        }

        public Properties jukeboxPlayable(final ResourceKey<JukeboxSong> song) {
            return delayedComponent(DataComponents.JUKEBOX_PLAYABLE, context -> {
                return new JukeboxPlayable(context.getOrThrow(song));
            });
        }

        public Properties enchantable(final int value) {
            return component(DataComponents.ENCHANTABLE, new Enchantable(value));
        }

        public Properties potPattern(final ResourceKey<DecoratedPotPattern> pattern) {
            return delayedComponent(DataComponents.PROVIDES_POTTERY_PATTERN, context -> {
                return context.getOrThrow(pattern);
            });
        }

        public Properties repairable(final Item repairItem) {
            return component(DataComponents.REPAIRABLE, new Repairable(HolderSet.direct(repairItem.builtInRegistryHolder())));
        }

        public Properties repairable(final TagKey<Item> repairItems) {
            return delayedComponent(DataComponents.REPAIRABLE, context -> {
                return new Repairable(context.getOrThrow(repairItems));
            });
        }

        public Properties equippable(final EquipmentSlot slot) {
            return component(DataComponents.EQUIPPABLE, Equippable.builder(slot).build());
        }

        public Properties equippableUnswappable(final EquipmentSlot slot) {
            return component(DataComponents.EQUIPPABLE, Equippable.builder(slot).setSwappable(false).build());
        }

        public Properties tool(final ToolMaterial material, final TagKey<Block> minesEfficiently, final float attackDamageBaseline, final float attackSpeedBaseline, final float disableBlockingSeconds) {
            return material.applyToolProperties(this, minesEfficiently, attackDamageBaseline, attackSpeedBaseline, disableBlockingSeconds);
        }

        public Properties pickaxe(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
            return tool(material, BlockTags.MINEABLE_WITH_PICKAXE, attackDamageBaseline, attackSpeedBaseline, 0.0f);
        }

        public Properties axe(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
            return tool(material, BlockTags.MINEABLE_WITH_AXE, attackDamageBaseline, attackSpeedBaseline, 5.0f).delayedComponent(DataComponents.BLOCK_TRANSFORMER, context -> {
                return context.getOrThrow(BlockTransformers.AXE);
            });
        }

        public Properties hoe(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
            return tool(material, BlockTags.MINEABLE_WITH_HOE, attackDamageBaseline, attackSpeedBaseline, 0.0f).delayedComponent(DataComponents.BLOCK_TRANSFORMER, context -> {
                return context.getOrThrow(BlockTransformers.HOE);
            });
        }

        public Properties shovel(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
            return tool(material, BlockTags.MINEABLE_WITH_SHOVEL, attackDamageBaseline, attackSpeedBaseline, 0.0f).delayedComponent(DataComponents.BLOCK_TRANSFORMER, context -> {
                return context.getOrThrow(BlockTransformers.SHOVEL);
            });
        }

        public Properties sword(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
            return material.applySwordProperties(this, attackDamageBaseline, attackSpeedBaseline);
        }

        public Properties spear(final ToolMaterial material, final float attackDuration, final float damageMultiplier, final float delay, final float dismountTime, final float dismountThreshold, final float knockbackTime, final float knockbackThreshold, final float damageTime, final float damageThreshold) {
            return durability(material.durability()).repairable(material.repairItems()).enchantable(material.enchantmentValue()).delayedHolderComponent(DataComponents.DAMAGE_TYPE, DamageTypes.SPEAR).component(DataComponents.KINETIC_WEAPON, new KineticWeapon(10, (int) (delay * 20.0f), KineticWeapon.Condition.ofAttackerSpeed((int) (dismountTime * 20.0f), dismountThreshold), KineticWeapon.Condition.ofAttackerSpeed((int) (knockbackTime * 20.0f), knockbackThreshold), KineticWeapon.Condition.ofRelativeSpeed((int) (damageTime * 20.0f), damageThreshold), 0.38f, damageMultiplier, Optional.of(material == ToolMaterial.WOOD ? SoundEvents.SPEAR_WOOD_USE : SoundEvents.SPEAR_USE), Optional.of(material == ToolMaterial.WOOD ? SoundEvents.SPEAR_WOOD_HIT : SoundEvents.SPEAR_HIT))).component(DataComponents.PIERCING_WEAPON, new PiercingWeapon(true, false, Optional.of(material == ToolMaterial.WOOD ? SoundEvents.SPEAR_WOOD_ATTACK : SoundEvents.SPEAR_ATTACK), Optional.of(material == ToolMaterial.WOOD ? SoundEvents.SPEAR_WOOD_HIT : SoundEvents.SPEAR_HIT))).component(DataComponents.ATTACK_RANGE, new AttackRange(2.0f, 4.5f, 2.0f, 6.5f, 0.125f, 0.5f)).component(DataComponents.MINIMUM_ATTACK_CHARGE, Float.valueOf(1.0f)).component(DataComponents.ATTACK_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, (int) (attackDuration * 20.0f))).attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 0.0f + material.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, (1.0f / attackDuration) - 4.0d, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()).component(DataComponents.USE_EFFECTS, new UseEffects(true, false, 1.0f)).component(DataComponents.WEAPON, new Weapon(1));
        }

        public Properties spawns(final EntityType<?> type) {
            return component(DataComponents.ENTITY_DATA, TypedEntityData.of(type, new CompoundTag())).requiredFeatures(type.requiredFeatures());
        }

        public Properties humanoidArmor(final ArmorMaterial material, final ArmorType type) {
            return durability(type.getDurability(material.durability())).attributes(material.createAttributes(type)).enchantable(material.enchantmentValue()).component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot()).setEquipSound(material.equipSound()).setAsset(material.assetId()).build()).dispensed(DispenseBehaviorIds.EQUIPMENT).repairable(material.repairIngredient());
        }

        public Properties wolfArmor(final ArmorMaterial material) {
            return durability(ArmorType.BODY.getDurability(material.durability())).attributes(material.createAttributes(ArmorType.BODY)).repairable(material.repairIngredient()).delayedComponent(DataComponents.EQUIPPABLE, context -> {
                return Equippable.builder(EquipmentSlot.BODY).setEquipSound(material.equipSound()).setAsset(material.assetId()).setAllowedEntities(HolderSet.direct(context.getOrThrow(EntityTypeIds.WOLF))).setCanBeSheared(true).setShearingSound(SoundEvents.ARMOR_UNEQUIP_WOLF).build();
            }).dispensed(DispenseBehaviorIds.EQUIPMENT).component(DataComponents.BREAK_SOUND, SoundEvents.WOLF_ARMOR_BREAK).stacksTo(1);
        }

        public Properties horseArmor(final ArmorMaterial material) {
            return attributes(material.createAttributes(ArmorType.BODY)).delayedComponent(DataComponents.EQUIPPABLE, context -> {
                return Equippable.builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.HORSE_ARMOR).setAsset(material.assetId()).setAllowedEntities(context.getOrThrow(EntityTypeTags.CAN_WEAR_HORSE_ARMOR)).setDamageOnHurt(false).setCanBeSheared(true).setShearingSound(SoundEvents.HORSE_ARMOR_UNEQUIP).build();
            }).dispensed(DispenseBehaviorIds.EQUIPMENT).stacksTo(1);
        }

        public Properties nautilusArmor(final ArmorMaterial material) {
            return attributes(material.createAttributes(ArmorType.BODY)).delayedComponent(DataComponents.EQUIPPABLE, context -> {
                return Equippable.builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.ARMOR_EQUIP_NAUTILUS).setAsset(material.assetId()).setAllowedEntities(context.getOrThrow(EntityTypeTags.CAN_WEAR_NAUTILUS_ARMOR)).setDamageOnHurt(false).setEquipOnInteract(true).setCanBeSheared(true).setShearingSound(SoundEvents.ARMOR_UNEQUIP_NAUTILUS).build();
            }).dispensed(DispenseBehaviorIds.EQUIPMENT).stacksTo(1);
        }

        public Properties trimMaterial(final ResourceKey<TrimMaterial> material) {
            return delayedHolderComponent(DataComponents.PROVIDES_TRIM_MATERIAL, material);
        }

        public Properties signText() {
            return component(DataComponents.SIGN_TEXT_BACK, SignText.EMPTY).component(DataComponents.SIGN_TEXT_FRONT, SignText.EMPTY);
        }

        public Properties cookingFuel(final ResourceKey<ContextIntProvider> burnTime) {
            return component(DataComponents.COOKING_FUEL, new CookingFuel(burnTime, ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER));
        }

        public Properties brewingFuel(final ResourceKey<ContextIntProvider> uses) {
            return component(DataComponents.BREWING_FUEL, new BrewingFuel(uses, ContextFloatProviders.BREWING_DEFAULT_SPEED_MULTIPLIER));
        }

        public Properties requiredFeatures(final FeatureFlag... flags) {
            this.requiredFeatures = FeatureFlags.REGISTRY.subset(flags);
            return this;
        }

        public Properties requiredFeatures(final FeatureFlagSet flags) {
            if (!FeatureFlags.REGISTRY.isSubset(flags)) {
                throw new IllegalArgumentException("Mismatched flag sets");
            }
            this.requiredFeatures = flags;
            return this;
        }

        public Properties setId(final ResourceKey<Item> id) {
            this.id = id;
            return this;
        }

        public Properties overrideDescription(final String descriptionId) {
            this.descriptionId = DependantName.fixed(descriptionId);
            return this;
        }

        public Properties useBlockDescriptionPrefix() {
            this.descriptionId = BLOCK_DESCRIPTION_ID;
            return this;
        }

        public Properties useItemDescriptionPrefix() {
            this.descriptionId = ITEM_DESCRIPTION_ID;
            return this;
        }

        @Deprecated
        private ResourceKey<Item> itemIdOrThrow() {
            return (ResourceKey) Objects.requireNonNull(this.id, "Item id not set");
        }

        public <T> Properties component(final DataComponentType<T> type, final T value) {
            this.componentInitializer = this.componentInitializer.add(type, value);
            return this;
        }

        public <T> Properties delayedComponent(final DataComponentType<T> type, final DataComponentInitializers.SingleComponentInitializer<T> initializer) {
            this.componentInitializer = this.componentInitializer.andThen(initializer.asInitializer(type));
            return this;
        }

        public <T> Properties delayedHolderComponent(final DataComponentType<Holder<T>> type, final ResourceKey<T> valueKey) {
            this.componentInitializer = this.componentInitializer.andThen(components, context, resourceKey -> {
                components.set(type, context.getOrThrow(valueKey));
            });
            return this;
        }

        public Properties attributes(final ItemAttributeModifiers attributes) {
            return component(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
        }

        public Properties compostable(final ResourceKey<ContextIntProvider> layers) {
            return component(DataComponents.COMPOSTABLE, new Compostable(layers));
        }

        public Properties dispensed(final ResourceKey<List<DispenseBehavior>> behaviors) {
            return delayedComponent(DataComponents.DISPENSE_BEHAVIOR, context -> {
                return context.getOrThrow(behaviors);
            });
        }

        @SafeVarargs
        public final Properties loweredMobVisibility(final ResourceKey<EntityType<?>>... entityTypeIds) {
            return delayedComponent(DataComponents.MOB_VISIBILITY, context -> {
                HolderGetter<EntityType<?>> registry = context.lookupOrThrow((ResourceKey) Registries.ENTITY_TYPE);
                Stream stream = Arrays.stream(entityTypeIds);
                Objects.requireNonNull(registry);
                List<Holder.Reference<EntityType<?>>> entityTypes = stream.map(this::getOrThrow).toList();
                return new MobVisibility(HolderSet.direct(entityTypes), 0.5f);
            });
        }

        private DataComponentInitializers.Initializer<Item> finalizeInitializer() {
            return this.componentInitializer.andThen(components, provider, key -> {
                components.set(DataComponents.ITEM_NAME, Component.translatable(this.descriptionId.get(key))).set(DataComponents.ITEM_MODEL, this.model.get(key)).addValidator(c -> {
                    if (c.has(DataComponents.DAMAGE) && ((Integer) c.getOrDefault(DataComponents.MAX_STACK_SIZE, 1)).intValue() > 1) {
                        throw new IllegalStateException("Item cannot have both durability and be stackable");
                    }
                });
            });
        }
    }

    public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack itemStack, final int ticksRemaining) {
    }

    public void onDestroyed(final ItemEntity itemEntity) {
    }

    public boolean canDestroyBlock(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final LivingEntity user) {
        Tool tool = (Tool) itemStack.get(DataComponents.TOOL);
        if (tool != null && !tool.canDestroyBlocksInCreative() && (user instanceof Player)) {
            Player player = (Player) user;
            if (player.getAbilities().instabuild) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.level.ItemLike
    public Item asItem() {
        return this;
    }

    public InteractionResult useOn(final UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Holder<BlockTransformer> blockTransformer = (Holder) stack.get(DataComponents.BLOCK_TRANSFORMER);
        if (blockTransformer != null) {
            return blockTransformer.value().transformBlock(context);
        }
        return InteractionResult.PASS;
    }

    public float getDestroySpeed(final ItemStack itemStack, final BlockState state) {
        Tool tool = (Tool) itemStack.get(DataComponents.TOOL);
        if (tool != null) {
            return tool.getMiningSpeed(state);
        }
        return 1.0f;
    }

    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Consumable consumable = (Consumable) stack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.startConsuming(player, stack, hand);
        }
        Equippable equippable = (Equippable) stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.swappable()) {
            return equippable.swapWithEquipmentSlot(stack, player);
        }
        if (stack.has(DataComponents.BLOCKS_ATTACKS)) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        KineticWeapon kineticWeapon = (KineticWeapon) stack.get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon != null) {
            player.startUsingItem(hand);
            kineticWeapon.makeSound(player);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public ItemStack finishUsingItem(final ItemStack itemStack, final Level level, final LivingEntity entity) {
        Consumable consumable = (Consumable) itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.onConsume(level, entity, itemStack);
        }
        return itemStack;
    }

    public boolean isBarVisible(final ItemStack stack) {
        return stack.isDamaged();
    }

    public int getBarWidth(final ItemStack stack) {
        return Math.clamp(Math.round(13.0f - ((stack.getDamageValue() * 13.0f) / stack.getMaxDamage())), 0, 13);
    }

    public int getBarColor(final ItemStack stack) {
        int maxDamage = stack.getMaxDamage();
        float healthPercentage = Math.max(0.0f, (maxDamage - stack.getDamageValue()) / maxDamage);
        return Mth.hsvToRgb(healthPercentage / 3.0f, 1.0f, 1.0f);
    }

    public boolean overrideStackedOnOther(final ItemStack self, final Slot slot, final ClickAction clickAction, final Player player) {
        return false;
    }

    public boolean overrideOtherStackedOnMe(final ItemStack self, final ItemStack other, final Slot slot, final ClickAction clickAction, final Player player, final SlotAccess carriedItem) {
        return false;
    }

    public float getAttackDamageBonus(final Entity victim, final float damage, final DamageSource damageSource) {
        return 0.0f;
    }

    @Deprecated
    public DamageSource getItemDamageSource(final LivingEntity attacker) {
        return null;
    }

    public void hurtEnemy(final ItemStack itemStack, final LivingEntity mob, final LivingEntity attacker) {
    }

    public void postHurtEnemy(final ItemStack itemStack, final LivingEntity mob, final LivingEntity attacker) {
    }

    public boolean mineBlock(final ItemStack itemStack, final Level level, final BlockState state, final BlockPos pos, final LivingEntity owner) {
        Tool tool = (Tool) itemStack.get(DataComponents.TOOL);
        if (tool == null) {
            return false;
        }
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0f && tool.damagePerBlock() > 0) {
            itemStack.hurtAndBreak(tool.damagePerBlock(), owner, EquipmentSlot.MAINHAND);
            return true;
        }
        return true;
    }

    public boolean isCorrectToolForDrops(final ItemStack itemStack, final BlockState state) {
        Tool tool = (Tool) itemStack.get(DataComponents.TOOL);
        return tool != null && tool.isCorrectForDrops(state);
    }

    public InteractionResult interactLivingEntity(final ItemStack itemStack, final Player player, final LivingEntity target, final InteractionHand type) {
        return InteractionResult.PASS;
    }

    public String toString() {
        return BuiltInRegistries.ITEM.wrapAsHolder(this).getRegisteredName();
    }

    public final ItemStackTemplate getCraftingRemainder() {
        return this.craftingRemainingItem;
    }

    public void inventoryTick(final ItemStack itemStack, final ServerLevel level, final Entity owner, final EquipmentSlot slot) {
    }

    public void onCraftedBy(final ItemStack itemStack, final Player player) {
        onCraftedPostProcess(itemStack, player.level());
    }

    public void onCraftedPostProcess(final ItemStack itemStack, final Level level) {
    }

    public ItemUseAnimation getUseAnimation(final ItemStack itemStack) {
        Consumable consumable = (Consumable) itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.animation();
        }
        if (itemStack.has(DataComponents.BLOCKS_ATTACKS)) {
            return ItemUseAnimation.BLOCK;
        }
        if (itemStack.has(DataComponents.KINETIC_WEAPON)) {
            return ItemUseAnimation.SPEAR;
        }
        return ItemUseAnimation.NONE;
    }

    public int getUseDuration(final ItemStack itemStack, final LivingEntity user) {
        Consumable consumable = (Consumable) itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.consumeTicks();
        }
        if (itemStack.has(DataComponents.BLOCKS_ATTACKS) || itemStack.has(DataComponents.KINETIC_WEAPON)) {
            return APPROXIMATELY_INFINITE_USE_DURATION;
        }
        return 0;
    }

    public boolean releaseUsing(final ItemStack itemStack, final Level level, final LivingEntity entity, final int remainingTime) {
        return false;
    }

    @Deprecated
    public void appendHoverText(final ItemStack itemStack, final TooltipContext context, final TooltipDisplay display, final Consumer<Component> builder, final TooltipFlag tooltipFlag) {
    }

    public Optional<TooltipComponent> getTooltipImage(final ItemStack itemStack) {
        return Optional.empty();
    }

    @VisibleForTesting
    public final String getDescriptionId() {
        return this.descriptionId;
    }

    public Component getName(final ItemStack itemStack) {
        return (Component) itemStack.getComponents().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
    }

    public boolean isFoil(final ItemStack itemStack) {
        return itemStack.isEnchanted();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static BlockHitResult getPlayerPOVHitResult(final Level level, final Player player, final ClipContext.Fluid fluid) {
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(Player.calculateViewVector(player.getXRot(), player.getYRot()).scale(player.blockInteractionRange()));
        return level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, fluid, player));
    }

    public boolean useOnRelease(final ItemStack itemStack) {
        return false;
    }

    public ItemStack getDefaultInstance() {
        return new ItemStack(this);
    }

    public boolean canFitInsideContainerItems() {
        return true;
    }

    @Override // net.minecraft.world.flag.FeatureElement
    public final FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }

    public boolean shouldPrintOpWarning(final ItemStack stack, final Player player) {
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/Item$TooltipContext.class */
    public interface TooltipContext {
        public static final TooltipContext EMPTY = new TooltipContext() { // from class: net.minecraft.world.item.Item.TooltipContext.1
            @Override // net.minecraft.world.item.Item.TooltipContext
            public HolderLookup.Provider registries() {
                return null;
            }

            @Override // net.minecraft.world.item.Item.TooltipContext
            public float tickRate() {
                return 20.0f;
            }

            @Override // net.minecraft.world.item.Item.TooltipContext
            public MapItemSavedData mapData(final MapId id) {
                return null;
            }

            @Override // net.minecraft.world.item.Item.TooltipContext
            public boolean isPeaceful() {
                return false;
            }
        };

        HolderLookup.Provider registries();

        float tickRate();

        MapItemSavedData mapData(MapId id);

        boolean isPeaceful();

        static TooltipContext of(final Level level) {
            if (level == null) {
                return EMPTY;
            }
            return new TooltipContext() { // from class: net.minecraft.world.item.Item.TooltipContext.2
                @Override // net.minecraft.world.item.Item.TooltipContext
                public HolderLookup.Provider registries() {
                    return Level.this.registryAccess();
                }

                @Override // net.minecraft.world.item.Item.TooltipContext
                public float tickRate() {
                    return Level.this.tickRateManager().tickrate();
                }

                @Override // net.minecraft.world.item.Item.TooltipContext
                public MapItemSavedData mapData(final MapId id) {
                    return Level.this.getMapData(id);
                }

                @Override // net.minecraft.world.item.Item.TooltipContext
                public boolean isPeaceful() {
                    return Level.this.getDifficulty() == Difficulty.PEACEFUL;
                }
            };
        }

        static TooltipContext of(final HolderLookup.Provider registries) {
            return new TooltipContext() { // from class: net.minecraft.world.item.Item.TooltipContext.3
                @Override // net.minecraft.world.item.Item.TooltipContext
                public HolderLookup.Provider registries() {
                    return HolderLookup.Provider.this;
                }

                @Override // net.minecraft.world.item.Item.TooltipContext
                public float tickRate() {
                    return 20.0f;
                }

                @Override // net.minecraft.world.item.Item.TooltipContext
                public MapItemSavedData mapData(final MapId id) {
                    return null;
                }

                @Override // net.minecraft.world.item.Item.TooltipContext
                public boolean isPeaceful() {
                    return false;
                }
            };
        }
    }
}
