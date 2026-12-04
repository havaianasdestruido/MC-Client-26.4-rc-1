package net.minecraft.commands;

import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerFunctionManager;

/* loaded from: client (1).jar:net/minecraft/commands/CacheableFunction.class */
public class CacheableFunction {
    public static final Codec<CacheableFunction> CODEC = Identifier.CODEC.xmap(CacheableFunction::new, (v0) -> {
        return v0.getId();
    });
    private final Identifier id;
    private boolean resolved;
    private Optional<CommandFunction<CommandSourceStack>> function = Optional.empty();

    public CacheableFunction(final Identifier id) {
        this.id = id;
    }

    public Optional<CommandFunction<CommandSourceStack>> get(final ServerFunctionManager manager) {
        if (!this.resolved) {
            this.function = manager.get(this.id);
            this.resolved = true;
        }
        return this.function;
    }

    public Identifier getId() {
        return this.id;
    }

    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof CacheableFunction) {
            CacheableFunction cacheableFunction = (CacheableFunction) obj;
            if (getId().equals(cacheableFunction.getId())) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(this.id);
    }
}
