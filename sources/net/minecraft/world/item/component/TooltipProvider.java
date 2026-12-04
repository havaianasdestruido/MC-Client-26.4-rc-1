package net.minecraft.world.item.component;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

/* loaded from: client (1).jar:net/minecraft/world/item/component/TooltipProvider.class */
public interface TooltipProvider {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/component/TooltipProvider$Getter.class */
    public interface Getter<T> {
        TooltipProvider get(T component);
    }

    void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components);
}
