package net.minecraft.network.chat.contents.data;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;

/* loaded from: client (1).jar:net/minecraft/network/chat/contents/data/DataSource.class */
public interface DataSource {
    Stream<CompoundTag> getData(final CommandSourceStack sender) throws CommandSyntaxException;

    MapCodec<? extends DataSource> codec();
}
