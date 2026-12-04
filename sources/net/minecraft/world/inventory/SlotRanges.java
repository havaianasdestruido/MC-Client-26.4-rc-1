package net.minecraft.world.inventory;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.commands.ParserUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;

/* loaded from: client (1).jar:net/minecraft/world/inventory/SlotRanges.class */
public class SlotRanges {
    public static final int MOB_INVENTORY_SLOT_OFFSET = 300;
    public static final int MOB_INVENTORY_SIZE = 8;
    private static final List<SlotRange> SLOTS = (List) Util.make(new ArrayList(), values -> {
        addSingleSlot(values, "contents", 0);
        addSlotRange(values, "container.", 0, 54);
        addSlotRange(values, "hotbar.", 0, 9);
        addSlotRange(values, "inventory.", 9, 27);
        addSlotRange(values, "enderchest.", 200, 27);
        addSlotRange(values, "mob.inventory.", 300, 8);
        addSlotRange(values, "horse.", 500, 15);
        int mainhand = EquipmentSlot.MAINHAND.getIndex(98);
        int offhand = EquipmentSlot.OFFHAND.getIndex(98);
        addSingleSlot(values, "weapon", mainhand);
        addSingleSlot(values, "weapon.mainhand", mainhand);
        addSingleSlot(values, "weapon.offhand", offhand);
        addSlots(values, "weapon.*", mainhand, offhand);
        int head = EquipmentSlot.HEAD.getIndex(100);
        int chest = EquipmentSlot.CHEST.getIndex(100);
        int legs = EquipmentSlot.LEGS.getIndex(100);
        int feet = EquipmentSlot.FEET.getIndex(100);
        int body = EquipmentSlot.BODY.getIndex(105);
        addSingleSlot(values, "armor.head", head);
        addSingleSlot(values, "armor.chest", chest);
        addSingleSlot(values, "armor.legs", legs);
        addSingleSlot(values, "armor.feet", feet);
        addSingleSlot(values, "armor.body", body);
        addSlots(values, "armor.*", head, chest, legs, feet, body);
        addSingleSlot(values, "saddle", EquipmentSlot.SADDLE.getIndex(106));
        addSingleSlot(values, "horse.chest", 499);
        addSingleSlot(values, "player.cursor", 499);
        addSlotRange(values, "player.crafting.", 500, 4);
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("slot.unknown", id);
    });
    public static final Codec<SlotRange> CODEC = StringRepresentable.fromValues(() -> {
        return (SlotRange[]) SLOTS.toArray(x$0 -> {
            return new SlotRange[x$0];
        });
    });
    private static final Function<String, SlotRange> NAME_LOOKUP = StringRepresentable.createNameLookup((SlotRange[]) SLOTS.toArray(x$0 -> {
        return new SlotRange[x$0];
    }));

    private static SlotRange create(final String name, final int id) {
        return SlotRange.of(name, IntLists.singleton(id));
    }

    private static SlotRange create(final String name, final IntList ids) {
        return SlotRange.of(name, IntLists.unmodifiable(ids));
    }

    private static SlotRange create(final String name, final int... ids) {
        return SlotRange.of(name, IntList.of(ids));
    }

    private static void addSingleSlot(final List<SlotRange> output, final String name, final int id) {
        output.add(create(name, id));
    }

    private static void addSlotRange(final List<SlotRange> output, final String prefix, final int offset, final int size) {
        IntArrayList intArrayList = new IntArrayList(size);
        for (int i = 0; i < size; i++) {
            int slotId = offset + i;
            output.add(create(prefix + i, slotId));
            intArrayList.add(slotId);
        }
        output.add(create(prefix + "*", (IntList) intArrayList));
    }

    private static void addSlots(final List<SlotRange> output, final String name, final int... values) {
        output.add(create(name, values));
    }

    public static SlotRange nameToIds(final String name) {
        return NAME_LOOKUP.apply(name);
    }

    public static Stream<String> allNames() {
        return SLOTS.stream().map((v0) -> {
            return v0.getSerializedName();
        });
    }

    public static Stream<String> singleSlotNames() {
        return SLOTS.stream().filter(e -> {
            return e.size() == 1;
        }).map((v0) -> {
            return v0.getSerializedName();
        });
    }

    public static SlotRange tryRead(final StringReader reader) {
        String name = ParserUtils.readWhile(reader, c -> {
            return c != ' ';
        });
        return nameToIds(name);
    }

    public static SlotRange read(final StringReader reader) throws CommandSyntaxException {
        String name = ParserUtils.readWhile(reader, c -> {
            return c != ' ';
        });
        SlotRange result = nameToIds(name);
        if (result == null) {
            throw ERROR_UNKNOWN.createWithContext(reader, name);
        }
        return result;
    }
}
