package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetBookCoverFunction.class */
public class SetBookCoverFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetBookCoverFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(Filterable.codec(Codec.string(0, 32)).optionalFieldOf("title").forGetter(f -> {
            return f.title;
        }), Codec.STRING.optionalFieldOf(StructureBlockEntity.AUTHOR_TAG).forGetter(f2 -> {
            return f2.author;
        }), ExtraCodecs.intRange(0, 3).optionalFieldOf("generation").forGetter(f3 -> {
            return f3.generation;
        }))).apply(i, SetBookCoverFunction::new);
    });
    private final Optional<String> author;
    private final Optional<Filterable<String>> title;
    private final Optional<Integer> generation;

    public SetBookCoverFunction(final Optional<Holder<LootItemCondition>> condition, final Optional<Filterable<String>> title, final Optional<String> author, final Optional<Integer> generation) {
        super(condition);
        this.author = author;
        this.title = title;
        this.generation = generation;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected ItemStack run(final ItemStack itemStack, final LootContext context) {
        itemStack.update(DataComponents.WRITTEN_BOOK_CONTENT, WrittenBookContent.EMPTY, this::apply);
        return itemStack;
    }

    private WrittenBookContent apply(final WrittenBookContent original) {
        Optional<Filterable<String>> optional = this.title;
        Objects.requireNonNull(original);
        Optional<String> optional2 = this.author;
        Objects.requireNonNull(original);
        Optional<Integer> optional3 = this.generation;
        Objects.requireNonNull(original);
        return new WrittenBookContent(optional.orElseGet(this::title), optional2.orElseGet(this::author), optional3.orElseGet(this::generation).intValue(), original.pages(), original.resolved());
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetBookCoverFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }
}
