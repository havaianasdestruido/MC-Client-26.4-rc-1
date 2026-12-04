package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetBannerPatternFunction.class */
public class SetBannerPatternFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetBannerPatternFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(BannerPatternLayers.CODEC.fieldOf("patterns").forGetter(f -> {
            return f.patterns;
        }), Codec.BOOL.fieldOf("append").forGetter(f2 -> {
            return Boolean.valueOf(f2.append);
        }))).apply(i, (v1, v2, v3) -> {
            return new SetBannerPatternFunction(v1, v2, v3);
        });
    });
    private final BannerPatternLayers patterns;
    private final boolean append;

    private SetBannerPatternFunction(final Optional<Holder<LootItemCondition>> condition, final BannerPatternLayers patterns, final boolean append) {
        super(condition);
        this.patterns = patterns;
        this.append = append;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (this.append) {
            itemStack.update(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY, this.patterns, base, appended -> {
                return new BannerPatternLayers.Builder().addAll(base).addAll(appended).build();
            });
        } else {
            itemStack.set(DataComponents.BANNER_PATTERNS, this.patterns);
        }
        return itemStack;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetBannerPatternFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetBannerPatternFunction$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final BannerPatternLayers.Builder patterns = new BannerPatternLayers.Builder();
        private final boolean append;

        private Builder(final boolean append) {
            this.append = append;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new SetBannerPatternFunction(getCondition(), this.patterns.build(), this.append);
        }

        public Builder addPattern(final Holder<BannerPattern> pattern, final DyeColor color) {
            this.patterns.add(pattern, color);
            return this;
        }
    }

    public static Builder setBannerPattern(final boolean append) {
        return new Builder(append);
    }
}
