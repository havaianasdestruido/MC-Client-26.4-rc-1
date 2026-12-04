package net.minecraft.server.commands.item;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.slot.SlotCollection;
import net.minecraft.world.item.slot.SlotSource;

/* loaded from: client (1).jar:net/minecraft/server/commands/item/ItemAccessor.class */
public interface ItemAccessor<Target> {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/item/ItemAccessor$SetterFunction.class */
    public interface SetterFunction<Target> {
        int apply(Target target, SlotCollection slots);
    }

    void setItems(CommandSourceStack source, ValidationWrapper<SlotSource> slotSource, SetterFunction<Target> function) throws CommandSyntaxException;

    SlotCollection getSlots(CommandSourceStack source, ValidationWrapper<SlotSource> slotSource) throws CommandSyntaxException;

    int getReplaceSuccess(CommandSourceStack source, CommandResponseTracker<Target> tracker, ItemStack knownItem) throws CommandSyntaxException;

    int getModifySuccess(CommandSourceStack source, CommandResponseTracker<Target> tracker) throws CommandSyntaxException;
}
