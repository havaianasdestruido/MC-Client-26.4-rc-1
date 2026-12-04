package net.minecraft.world.level.block;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.ItemLike;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SuspiciousEffectHolder.class */
public interface SuspiciousEffectHolder {
    SuspiciousStewEffects getSuspiciousEffects();

    static List<SuspiciousEffectHolder> getAllEffectHolders() {
        return (List) BuiltInRegistries.ITEM.stream().map((v0) -> {
            return tryGet(v0);
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        }).collect(Collectors.toList());
    }

    static SuspiciousEffectHolder tryGet(final ItemLike item) {
        Item asItem = item.asItem();
        if (asItem instanceof BlockItem) {
            BlockItem blockItem = (BlockItem) asItem;
            Block block = blockItem.getBlock();
            if (block instanceof SuspiciousEffectHolder) {
                SuspiciousEffectHolder effectHolder = (SuspiciousEffectHolder) block;
                return effectHolder;
            }
        }
        Item asItem2 = item.asItem();
        if (asItem2 instanceof SuspiciousEffectHolder) {
            SuspiciousEffectHolder effectHolder2 = (SuspiciousEffectHolder) asItem2;
            return effectHolder2;
        }
        return null;
    }
}
