package net.minecraft.world.entity;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.SulfurCubeArchetype;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.enchantment.effects.ReplaceDisk;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;

/* loaded from: client (1).jar:net/minecraft/world/entity/SulfurCubeArchetypes.class */
public class SulfurCubeArchetypes {
    public static final ResourceKey<SulfurCubeArchetype> REGULAR = createKey(Identifier.withDefaultNamespace("regular"));
    public static final ResourceKey<SulfurCubeArchetype> BOUNCY = createKey(Identifier.withDefaultNamespace("bouncy"));
    public static final ResourceKey<SulfurCubeArchetype> SLOW_BOUNCY = createKey(Identifier.withDefaultNamespace("slow_bouncy"));
    public static final ResourceKey<SulfurCubeArchetype> SLOW_FLAT = createKey(Identifier.withDefaultNamespace("slow_flat"));
    public static final ResourceKey<SulfurCubeArchetype> FAST_FLAT = createKey(Identifier.withDefaultNamespace("fast_flat"));
    public static final ResourceKey<SulfurCubeArchetype> LIGHT = createKey(Identifier.withDefaultNamespace("light"));
    public static final ResourceKey<SulfurCubeArchetype> FAST_SLIDING = createKey(Identifier.withDefaultNamespace("fast_sliding"));
    public static final ResourceKey<SulfurCubeArchetype> SLOW_SLIDING = createKey(Identifier.withDefaultNamespace("slow_sliding"));
    public static final ResourceKey<SulfurCubeArchetype> HIGH_RESISTANCE = createKey(Identifier.withDefaultNamespace("high_resistance"));
    public static final ResourceKey<SulfurCubeArchetype> STICKY = createKey(Identifier.withDefaultNamespace("sticky"));
    public static final ResourceKey<SulfurCubeArchetype> EXPLOSIVE = createKey(Identifier.withDefaultNamespace("explosive"));
    public static final ResourceKey<SulfurCubeArchetype> HOT = createKey(Identifier.withDefaultNamespace("hot"));
    public static final ResourceKey<SulfurCubeArchetype> COLD = createKey(Identifier.withDefaultNamespace("cold"));

    public static void bootstrap(final BootstrapContext<SulfurCubeArchetype> context) {
        register(context, REGULAR, ItemTags.SULFUR_CUBE_ARCHETYPE_REGULAR, archetype(1.0f, 0.5f, 0.3f, 0.1f), true, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_REGULAR_HIT, SoundEvents.SULFUR_CUBE_REGULAR_PUSH, 0.2f, 0.5f));
        register(context, BOUNCY, ItemTags.SULFUR_CUBE_ARCHETYPE_BOUNCY, archetype(2.0f, 0.9f, 0.3f, 0.01f), true, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.105f), soundSettings(SoundEvents.SULFUR_CUBE_BOUNCY_HIT, SoundEvents.SULFUR_CUBE_BOUNCY_PUSH, 0.3f, 0.7f));
        register(context, SLOW_BOUNCY, ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY, archetype(-0.4f, 0.6f, 0.3f, 0.05f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.24f), soundSettings(SoundEvents.SULFUR_CUBE_SLOW_BOUNCY_HIT, SoundEvents.SULFUR_CUBE_SLOW_BOUNCY_PUSH, 0.05f, 0.5f));
        register(context, SLOW_FLAT, ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_FLAT, archetype(-0.5f, 0.4f, 0.4f, 0.1f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.105f), soundSettings(SoundEvents.SULFUR_CUBE_SLOW_FLAT_HIT, SoundEvents.SULFUR_CUBE_SLOW_FLAT_PUSH, 0.03f, 0.9f));
        register(context, FAST_FLAT, ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_FLAT, archetype(1.0f, 0.5f, 0.2f, 0.01f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.9125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_FAST_FLAT_HIT, SoundEvents.SULFUR_CUBE_FAST_FLAT_PUSH, 0.03f, 0.9f));
        register(context, LIGHT, ItemTags.SULFUR_CUBE_ARCHETYPE_LIGHT, archetype(1.0f, 1.0f, 0.3f, 1.8f), true, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.18f), soundSettings(SoundEvents.SULFUR_CUBE_LIGHT_HIT, SoundEvents.SULFUR_CUBE_LIGHT_PUSH, 0.2f, 0.7f));
        register(context, FAST_SLIDING, ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_SLIDING, archetype(-0.5f, 0.1f, 0.05f, 0.01f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.6625f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_FAST_SLIDING_HIT, SoundEvents.SULFUR_CUBE_FAST_SLIDING_PUSH, 0.05f, 1.0f));
        register(context, SLOW_SLIDING, ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_SLIDING, archetype(-0.8f, 0.1f, 0.05f, 0.01f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_SLOW_SLIDING_HIT, SoundEvents.SULFUR_CUBE_SLOW_SLIDING_PUSH, 0.02f, 1.0f));
        register(context, STICKY, ItemTags.SULFUR_CUBE_ARCHETYPE_STICKY, archetype(2.0f, 0.0f, 2.0f, 0.01f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_STICKY_HIT, SoundEvents.SULFUR_CUBE_STICKY_PUSH, 0.05f, 0.5f));
        register(context, HIGH_RESISTANCE, ItemTags.SULFUR_CUBE_ARCHETYPE_HIGH_RESISTANCE, archetype(-0.7f, 0.2f, 1.0f, 0.01f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.4125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_HIGH_RESISTANCE_HIT, SoundEvents.SULFUR_CUBE_HIGH_RESISTANCE_PUSH, 0.03f, 0.7f));
        register(context, EXPLOSIVE, ItemTags.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE, archetype(1.0f, 0.5f, 0.3f, 0.3f), true, Optional.of(new SulfurCubeArchetype.ExplosionData(3, false, 120)), Optional.empty(), knockBackHitScale(0.4125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_EXPLOSIVE_HIT, SoundEvents.SULFUR_CUBE_EXPLOSIVE_PUSH, 0.1f, 0.7f));
        register(context, HOT, ItemTags.SULFUR_CUBE_ARCHETYPE_HOT, archetype(1.0f, 0.5f, 0.3f, 0.1f), true, Optional.empty(), Optional.of(contactDamage(context, DamageTypes.SULFUR_CUBE_HOT, ConstantFloat.of(1.0f), false)), knockBackHitScale(0.4125f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_HOT_HIT, SoundEvents.SULFUR_CUBE_HOT_PUSH, 0.2f, 0.7f));
        register(context, COLD, ItemTags.SULFUR_CUBE_ARCHETYPE_COLD, archetype(-0.5f, 0.1f, 0.05f, 0.01f), false, Optional.empty(), Optional.empty(), knockBackHitScale(0.6625f, 0.09f), soundSettings(SoundEvents.SULFUR_CUBE_FAST_SLIDING_HIT, SoundEvents.SULFUR_CUBE_FAST_SLIDING_PUSH, 0.05f, 1.0f), List.of(new ConditionalEffect(new ReplaceDisk(LevelBasedValue.constant(3.0f), LevelBasedValue.constant(1.0f), new Vec3i(0, -1, 0), Optional.of(BlockPredicate.allOf(BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR), BlockPredicate.matchesBlocks(Blocks.WATER), BlockPredicate.matchesSourceFluids(Fluids.WATER), BlockPredicate.unobstructed())), BlockStateProvider.holderOf(Blocks.FROSTED_ICE), Optional.of(GameEvent.BLOCK_PLACE)), Optional.of(Holder.direct(AllOfCondition.allOf(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setOnGround(true))), InvertedLootItemCondition.invert(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().vehicle(EntityPredicate.Builder.entity())))).build())))));
    }

    private static ResourceKey<SulfurCubeArchetype> createKey(final Identifier id) {
        return ResourceKey.create(Registries.SULFUR_CUBE_ARCHETYPE, id);
    }

    private static Function<ResourceKey<SulfurCubeArchetype>, SulfurCubeArchetype.AttributeEntry> add(final Holder<Attribute> attribute, final double amount) {
        return key -> {
            return SulfurCubeArchetype.AttributeEntry.add(attribute, amount, key);
        };
    }

    private static Function<ResourceKey<SulfurCubeArchetype>, SulfurCubeArchetype.AttributeEntry> multiply(final Holder<Attribute> attribute, final double amount) {
        return key -> {
            return SulfurCubeArchetype.AttributeEntry.multiply(attribute, amount, key);
        };
    }

    private static List<Function<ResourceKey<SulfurCubeArchetype>, SulfurCubeArchetype.AttributeEntry>> archetype(final float speed, final float bounce, final float friction, final float drag) {
        return List.of(add(Attributes.KNOCKBACK_RESISTANCE, -speed), add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, -speed), add(Attributes.BOUNCINESS, bounce), multiply(Attributes.FRICTION_MODIFIER, friction), multiply(Attributes.AIR_DRAG_MODIFIER, drag));
    }

    private static SulfurCubeArchetype.ContactDamage contactDamage(final BootstrapContext<SulfurCubeArchetype> context, final ResourceKey<DamageType> damageType, final FloatProvider amount, final boolean attributeToSource) {
        return new SulfurCubeArchetype.ContactDamage(context.lookup(Registries.DAMAGE_TYPE).getOrThrow((ResourceKey<S>) damageType), amount, attributeToSource);
    }

    private static SulfurCubeArchetype.KnockbackModifiers knockBackHitScale(final float horizontalPower, final float verticalPower) {
        return new SulfurCubeArchetype.KnockbackModifiers(horizontalPower, verticalPower);
    }

    private static SulfurCubeArchetype.SoundSettings soundSettings(final Holder<SoundEvent> hitSound, final Holder<SoundEvent> pushSound, final float threshold, final float cooldown) {
        return new SulfurCubeArchetype.SoundSettings(Optional.of(hitSound), Optional.of(pushSound), threshold, cooldown);
    }

    private static void register(final BootstrapContext<SulfurCubeArchetype> context, final ResourceKey<SulfurCubeArchetype> name, final TagKey<Item> blocks, final List<Function<ResourceKey<SulfurCubeArchetype>, SulfurCubeArchetype.AttributeEntry>> modifiers, final boolean floats, final Optional<SulfurCubeArchetype.ExplosionData> maxFuse, final Optional<SulfurCubeArchetype.ContactDamage> contactDamage, final SulfurCubeArchetype.KnockbackModifiers knockbackModifiers, final SulfurCubeArchetype.SoundSettings soundSettings, final List<ConditionalEffect<EnchantmentLocationBasedEffect>> locationBasedEffects) {
        context.register(name, new SulfurCubeArchetype(context.lookup(Registries.ITEM).getOrThrow((TagKey<S>) blocks), modifiers.stream().map(f -> {
            return (SulfurCubeArchetype.AttributeEntry) f.apply(name);
        }).toList(), floats, maxFuse, contactDamage, knockbackModifiers, soundSettings, locationBasedEffects));
    }

    private static void register(final BootstrapContext<SulfurCubeArchetype> context, final ResourceKey<SulfurCubeArchetype> name, final TagKey<Item> blocks, final List<Function<ResourceKey<SulfurCubeArchetype>, SulfurCubeArchetype.AttributeEntry>> modifiers, final boolean floats, final Optional<SulfurCubeArchetype.ExplosionData> maxFuse, final Optional<SulfurCubeArchetype.ContactDamage> contactDamage, final SulfurCubeArchetype.KnockbackModifiers knockbackModifiers, final SulfurCubeArchetype.SoundSettings soundSettings) {
        register(context, name, blocks, modifiers, floats, maxFuse, contactDamage, knockbackModifiers, soundSettings, List.of());
    }
}
