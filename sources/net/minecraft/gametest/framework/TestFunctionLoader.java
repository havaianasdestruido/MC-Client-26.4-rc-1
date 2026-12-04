package net.minecraft.gametest.framework;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/TestFunctionLoader.class */
public interface TestFunctionLoader {
    public static final List<TestFunctionLoader> ALL_LOADERS = new ArrayList();

    void load(BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> register);

    static void registerLoader(final TestFunctionLoader loader) {
        ALL_LOADERS.add(loader);
    }

    static void runLoaders(final WritableRegistry<Consumer<GameTestHelper>> registry) {
        for (TestFunctionLoader loader : ALL_LOADERS) {
            loader.load(key, function -> {
                Registry.register(registry, key, function);
            });
        }
    }
}
