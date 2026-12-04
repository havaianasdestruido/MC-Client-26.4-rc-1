package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetFireworkExplosionFunction.class */
public class SetFireworkExplosionFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetFireworkExplosionFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(FireworkExplosion.Shape.CODEC.optionalFieldOf("shape").forGetter(f -> {
            return f.shape;
        }), FireworkExplosion.COLOR_LIST_CODEC.optionalFieldOf("colors").forGetter(f2 -> {
            return f2.colors;
        }), FireworkExplosion.COLOR_LIST_CODEC.optionalFieldOf("fade_colors").forGetter(f3 -> {
            return f3.fadeColors;
        }), Codec.BOOL.optionalFieldOf("trail").forGetter(f4 -> {
            return f4.trail;
        }), Codec.BOOL.optionalFieldOf("twinkle").forGetter(f5 -> {
            return f5.twinkle;
        }))).apply(i, SetFireworkExplosionFunction::new);
    });
    public static final FireworkExplosion DEFAULT_VALUE = new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL, IntList.of(), IntList.of(), false, false);
    private final Optional<FireworkExplosion.Shape> shape;
    private final Optional<IntList> colors;
    private final Optional<IntList> fadeColors;
    private final Optional<Boolean> trail;
    private final Optional<Boolean> twinkle;

    public SetFireworkExplosionFunction(final Optional<Holder<LootItemCondition>> condition, final Optional<FireworkExplosion.Shape> shape, final Optional<IntList> colors, final Optional<IntList> fadeColors, final Optional<Boolean> hasTrail, final Optional<Boolean> hasTwinkle) {
        super(condition);
        this.shape = shape;
        this.colors = colors;
        this.fadeColors = fadeColors;
        this.trail = hasTrail;
        this.twinkle = hasTwinkle;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected ItemStack run(final ItemStack itemStack, final LootContext context) {
        itemStack.update(DataComponents.FIREWORK_EXPLOSION, DEFAULT_VALUE, this::apply);
        return itemStack;
    }

    private FireworkExplosion apply(final FireworkExplosion original) {
        Optional<FireworkExplosion.Shape> optional = this.shape;
        Objects.requireNonNull(original);
        Optional<IntList> optional2 = this.colors;
        Objects.requireNonNull(original);
        Optional<IntList> optional3 = this.fadeColors;
        Objects.requireNonNull(original);
        Optional<Boolean> optional4 = this.trail;
        Objects.requireNonNull(original);
        boolean booleanValue = optional4.orElseGet(this::hasTrail).booleanValue();
        Optional<Boolean> optional5 = this.twinkle;
        Objects.requireNonNull(original);
        return new FireworkExplosion(optional.orElseGet(this::shape), optional2.orElseGet(this::colors), optional3.orElseGet(this::fadeColors), booleanValue, optional5.orElseGet(this::hasTwinkle).booleanValue());
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetFireworkExplosionFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }
}
