package net.minecraft.gametest.framework;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestInstance.class */
public abstract class GameTestInstance {
    public static final Codec<GameTestInstance> DIRECT_CODEC = BuiltInRegistries.TEST_INSTANCE_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, i -> {
        return i;
    });
    private final TestData<Holder<TestEnvironmentDefinition<?>>> info;

    public abstract void run(GameTestHelper helper);

    public abstract MapCodec<? extends GameTestInstance> codec();

    protected abstract MutableComponent typeDescription();

    public static void bootstrap(final WritableRegistry<MapCodec<? extends GameTestInstance>> registry) {
        register(registry, "block_based", BlockBasedTestInstance.CODEC);
        register(registry, "function", FunctionGameTestInstance.CODEC);
    }

    private static void register(final WritableRegistry<MapCodec<? extends GameTestInstance>> registry, final String name, final MapCodec<? extends GameTestInstance> codec) {
        Registry.register((WritableRegistry) registry, ResourceKey.create(Registries.TEST_INSTANCE_TYPE, Identifier.withDefaultNamespace(name)), codec);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GameTestInstance(final TestData<Holder<TestEnvironmentDefinition<?>>> info) {
        this.info = info;
    }

    public Holder<TestEnvironmentDefinition<?>> batch() {
        return this.info.environment();
    }

    public ResourceKey<Level> dimension() {
        return this.info.dimension();
    }

    public Identifier structure() {
        return this.info.structure();
    }

    public int maxTicks() {
        return this.info.maxTicks();
    }

    public int setupTicks() {
        return this.info.setupTicks();
    }

    public boolean required() {
        return this.info.required();
    }

    public boolean manualOnly() {
        return this.info.manualOnly();
    }

    public int maxAttempts() {
        return this.info.maxAttempts();
    }

    public int requiredSuccesses() {
        return this.info.requiredSuccesses();
    }

    public boolean skyAccess() {
        return this.info.skyAccess();
    }

    public Rotation rotation() {
        return this.info.rotation();
    }

    public int padding() {
        return this.info.padding();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public TestData<Holder<TestEnvironmentDefinition<?>>> info() {
        return this.info;
    }

    public Component describe() {
        return describeType().append(describeInfo());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MutableComponent describeType() {
        return descriptionRow("test_instance.description.type", typeDescription());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Component describeInfo() {
        return descriptionRow("test_instance.description.structure", this.info.structure().toString()).append(descriptionRow("test_instance.description.batch", this.info.environment().getRegisteredName())).append(descriptionRow("test_instance.description.dimension", this.info.dimension().identifier().toString()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MutableComponent descriptionRow(final String translationKey, final String value) {
        return descriptionRow(translationKey, Component.literal(value));
    }

    protected MutableComponent descriptionRow(final String translationKey, final MutableComponent value) {
        return Component.translatable(translationKey, value.withStyle(ChatFormatting.BLUE)).append(Component.literal(SigningCryptoUtils.MIME_LINE_SEPARATOR));
    }
}
