package net.minecraft.world.level.timers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/world/level/timers/TimerCallbacks.class */
public class TimerCallbacks<C> {
    public static final TimerCallbacks<MinecraftServer> SERVER_CALLBACKS = (TimerCallbacks<C>) new TimerCallbacks().register(Identifier.withDefaultNamespace("function"), FunctionCallback.CODEC).register(Identifier.withDefaultNamespace("function_tag"), FunctionTagCallback.CODEC);
    private final ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends TimerCallback<C>>> idMapper = new ExtraCodecs.LateBoundIdMapper<>();
    private final Codec<TimerCallback<C>> codec = this.idMapper.codec(Identifier.CODEC).dispatch((v0) -> {
        return v0.codec();
    }, Function.identity());

    public TimerCallbacks<C> register(final Identifier id, final MapCodec<? extends TimerCallback<C>> codec) {
        this.idMapper.put(id, codec);
        return this;
    }

    public Codec<TimerCallback<C>> codec() {
        return this.codec;
    }
}
