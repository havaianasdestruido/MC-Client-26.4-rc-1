package net.minecraft.network.chat.contents.objects;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.FontDescription;

/* loaded from: client (1).jar:net/minecraft/network/chat/contents/objects/ObjectInfo.class */
public interface ObjectInfo {
    FontDescription fontDescription();

    String defaultFallback();

    MapCodec<? extends ObjectInfo> codec();
}
