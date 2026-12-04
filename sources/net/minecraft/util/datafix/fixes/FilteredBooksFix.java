package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/FilteredBooksFix.class */
public class FilteredBooksFix extends ItemStackTagFix {
    public FilteredBooksFix(final Schema outputSchema) {
        super(outputSchema, "Remove filtered text from books", id -> {
            return id.equals("minecraft:writable_book") || id.equals("minecraft:written_book");
        });
    }

    @Override // net.minecraft.util.datafix.fixes.ItemStackTagFix
    protected Typed<?> fixItemStackTag(final Typed<?> tag) {
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(tag, tag.getType(), dynamic -> {
            return dynamic.remove("filtered_title").remove("filtered_pages");
        });
    }
}
