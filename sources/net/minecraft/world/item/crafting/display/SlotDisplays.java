package net.minecraft.world.item.crafting.display;

import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/display/SlotDisplays.class */
public class SlotDisplays {
    public static void bootstrap(final WritableRegistry<SlotDisplay.Type<?>> registry) {
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.Empty>>) registry, "empty", SlotDisplay.Empty.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.AnyFuel>>) registry, "any_fuel", SlotDisplay.AnyFuel.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.WithAnyPotion>>) registry, "with_any_potion", SlotDisplay.WithAnyPotion.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.OnlyWithComponent>>) registry, "only_with_component", SlotDisplay.OnlyWithComponent.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.ItemSlotDisplay>>) registry, DecoratedPotBlockEntity.TAG_ITEM, SlotDisplay.ItemSlotDisplay.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.ItemStackSlotDisplay>>) registry, "item_stack", SlotDisplay.ItemStackSlotDisplay.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.TagSlotDisplay>>) registry, "tag", SlotDisplay.TagSlotDisplay.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.DyedSlotDemo>>) registry, "dyed", SlotDisplay.DyedSlotDemo.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.SmithingTrimDemoSlotDisplay>>) registry, "smithing_trim", SlotDisplay.SmithingTrimDemoSlotDisplay.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.WithRemainder>>) registry, "with_remainder", SlotDisplay.WithRemainder.TYPE);
        Registry.register((WritableRegistry<? super SlotDisplay.Type<SlotDisplay.Composite>>) registry, "composite", SlotDisplay.Composite.TYPE);
    }
}
