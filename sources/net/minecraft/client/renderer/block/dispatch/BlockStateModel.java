package net.minecraft.client.renderer.block.dispatch;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/BlockStateModel.class */
public interface BlockStateModel {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/BlockStateModel$UnbakedRoot.class */
    public interface UnbakedRoot extends ResolvableModel {
        BlockStateModel bake(BlockState blockState, ModelBaker modelBakery);

        Object visualEqualityGroup(BlockState blockState);
    }

    void collectParts(RandomSource random, List<BlockStateModelPart> output);

    Material.Baked particleMaterial();

    int materialFlags();

    default boolean hasMaterialFlag(final int flag) {
        return (materialFlags() & flag) != 0;
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/BlockStateModel$Unbaked.class */
    public interface Unbaked extends ResolvableModel {
        public static final Codec<Weighted<Variant>> ELEMENT_CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Variant.MAP_CODEC.forGetter((v0) -> {
                return v0.value();
            }), ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter((v0) -> {
                return v0.weight();
            })).apply(i, (v1, v2) -> {
                return new Weighted(v1, v2);
            });
        });
        public static final Codec<WeightedVariants.Unbaked> HARDCODED_WEIGHTED_CODEC = ExtraCodecs.nonEmptyList(ELEMENT_CODEC.listOf()).flatComapMap(w -> {
            return new WeightedVariants.Unbaked(WeightedList.of(Lists.transform(w, e -> {
                return e.map(SingleVariant.Unbaked::new);
            })));
        }, unbaked -> {
            List<Weighted<Unbaked>> entries = unbaked.entries().unwrap();
            List<Weighted<Variant>> result = new ArrayList<>(entries.size());
            for (Weighted<Unbaked> entry : entries) {
                Object patt0$temp = entry.value();
                if (patt0$temp instanceof SingleVariant.Unbaked) {
                    SingleVariant.Unbaked singleVariant = (SingleVariant.Unbaked) patt0$temp;
                    result.add(new Weighted<>(singleVariant.variant(), entry.weight()));
                } else {
                    return DataResult.error(() -> {
                        return "Only single variants are supported";
                    });
                }
            }
            return DataResult.success(result);
        });
        public static final Codec<Unbaked> CODEC = Codec.either(HARDCODED_WEIGHTED_CODEC, SingleVariant.Unbaked.CODEC).flatComapMap(v -> {
            return (Unbaked) v.map(l -> {
                return l;
            }, r -> {
                return r;
            });
        }, ;

        BlockStateModel bake(ModelBaker modelBakery);

        default UnbakedRoot asRoot() {
            return new SimpleCachedUnbakedRoot(this);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/BlockStateModel$SimpleCachedUnbakedRoot.class */
    public static class SimpleCachedUnbakedRoot implements UnbakedRoot {
        private final Unbaked contents;
        private final ModelBaker.SharedOperationKey<BlockStateModel> bakingKey = new ModelBaker.SharedOperationKey<BlockStateModel>(this) { // from class: net.minecraft.client.renderer.block.dispatch.BlockStateModel.SimpleCachedUnbakedRoot.1
            final /* synthetic */ SimpleCachedUnbakedRoot this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // net.minecraft.client.resources.model.ModelBaker.SharedOperationKey
            public BlockStateModel compute(final ModelBaker modelBakery) {
                return this.this$0.contents.bake(modelBakery);
            }
        };

        public SimpleCachedUnbakedRoot(final Unbaked contents) {
            this.contents = contents;
        }

        @Override // net.minecraft.client.resources.model.ResolvableModel
        public void resolveDependencies(final ResolvableModel.Resolver resolver) {
            this.contents.resolveDependencies(resolver);
        }

        @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot
        public BlockStateModel bake(final BlockState blockState, final ModelBaker modelBakery) {
            return (BlockStateModel) modelBakery.compute(this.bakingKey);
        }

        @Override // net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot
        public Object visualEqualityGroup(final BlockState blockState) {
            return this;
        }
    }
}
