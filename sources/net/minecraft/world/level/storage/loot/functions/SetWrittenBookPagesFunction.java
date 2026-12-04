package net.minecraft.world.level.storage.loot.functions;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetWrittenBookPagesFunction.class */
public class SetWrittenBookPagesFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetWrittenBookPagesFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(WrittenBookContent.PAGES_CODEC.fieldOf("pages").forGetter(f -> {
            return f.pages;
        }), ListOperation.UNLIMITED_CODEC.forGetter(f2 -> {
            return f2.pageOperation;
        }))).apply(i, SetWrittenBookPagesFunction::new);
    });
    private final List<Filterable<Component>> pages;
    private final ListOperation pageOperation;

    protected SetWrittenBookPagesFunction(final Optional<Holder<LootItemCondition>> condition, final List<Filterable<Component>> pages, final ListOperation pageOperation) {
        super(condition);
        this.pages = pages;
        this.pageOperation = pageOperation;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected ItemStack run(final ItemStack itemStack, final LootContext context) {
        itemStack.update(DataComponents.WRITTEN_BOOK_CONTENT, WrittenBookContent.EMPTY, this::apply);
        return itemStack;
    }

    @VisibleForTesting
    public WrittenBookContent apply(final WrittenBookContent original) {
        List<Filterable<Component>> newPages = this.pageOperation.apply(original.pages(), this.pages);
        return original.withReplacedPages(newPages);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetWrittenBookPagesFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }
}
