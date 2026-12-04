package net.minecraft.util;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.ListBuilder;
import java.util.function.UnaryOperator;

/* loaded from: client (1).jar:net/minecraft/util/AbstractListBuilder.class */
public abstract class AbstractListBuilder<T, B> implements ListBuilder<T> {
    private final DynamicOps<T> ops;
    protected DataResult<B> builder = DataResult.success(initBuilder(), Lifecycle.stable());

    protected abstract B initBuilder();

    protected abstract B append(B builder, T value);

    protected abstract DataResult<T> build(B builder, T prefix);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractListBuilder(final DynamicOps<T> ops) {
        this.ops = ops;
    }

    public DynamicOps<T> ops() {
        return this.ops;
    }

    public ListBuilder<T> add(final T value) {
        this.builder = this.builder.map(b -> {
            return append(b, value);
        });
        return this;
    }

    public ListBuilder<T> add(final DataResult<T> value) {
        this.builder = this.builder.apply2stable(this::append, value);
        return this;
    }

    public ListBuilder<T> withErrorsFrom(final DataResult<?> result) {
        this.builder = this.builder.flatMap(r -> {
            return result.map(v -> {
                return r;
            });
        });
        return this;
    }

    public ListBuilder<T> mapError(final UnaryOperator<String> onError) {
        this.builder = this.builder.mapError(onError);
        return this;
    }

    public DataResult<T> build(final T prefix) {
        DataResult<T> result = this.builder.flatMap(b -> {
            return build(b, prefix);
        });
        this.builder = DataResult.success(initBuilder(), Lifecycle.stable());
        return result;
    }
}
