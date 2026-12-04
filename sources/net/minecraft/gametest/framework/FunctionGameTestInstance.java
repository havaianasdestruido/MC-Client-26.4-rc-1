package net.minecraft.gametest.framework;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/FunctionGameTestInstance.class */
public class FunctionGameTestInstance extends GameTestInstance {
    public static final MapCodec<FunctionGameTestInstance> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(ResourceKey.codec(Registries.TEST_FUNCTION).fieldOf("function").forGetter((v0) -> {
            return v0.function();
        }), TestData.CODEC.forGetter((v0) -> {
            return v0.info();
        })).apply(i, FunctionGameTestInstance::new);
    });
    private final ResourceKey<Consumer<GameTestHelper>> function;

    public FunctionGameTestInstance(final ResourceKey<Consumer<GameTestHelper>> function, final TestData<Holder<TestEnvironmentDefinition<?>>> info) {
        super(info);
        this.function = function;
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    public void run(final GameTestHelper helper) {
        ((Consumer) helper.getLevel().registryAccess().get(this.function).map((v0) -> {
            return v0.value();
        }).orElseThrow(() -> {
            return new IllegalStateException("Trying to access missing test function: " + String.valueOf(this.function.identifier()));
        })).accept(helper);
    }

    private ResourceKey<Consumer<GameTestHelper>> function() {
        return this.function;
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    public MapCodec<FunctionGameTestInstance> codec() {
        return CODEC;
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    protected MutableComponent typeDescription() {
        return Component.translatable("test_instance.type.function");
    }

    @Override // net.minecraft.gametest.framework.GameTestInstance
    public Component describe() {
        return describeType().append(descriptionRow("test_instance.description.function", this.function.identifier().toString())).append(describeInfo());
    }
}
