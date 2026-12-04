package net.minecraft.gametest.framework;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestInstances.class */
public interface GameTestInstances {
    public static final ResourceKey<GameTestInstance> ALWAYS_PASS = create("always_pass");

    static void bootstrap(final BootstrapContext<GameTestInstance> context) {
        context.lookup(Registries.TEST_FUNCTION);
        context.register(ALWAYS_PASS, new FunctionGameTestInstance(BuiltinTestFunctions.ALWAYS_PASS, new TestData(context.lookup(Registries.TEST_ENVIRONMENT).getOrThrow((ResourceKey<S>) GameTestEnvironments.DEFAULT_KEY), Identifier.withDefaultNamespace("empty"), 1, 1, false)));
    }

    private static ResourceKey<GameTestInstance> create(final String id) {
        return ResourceKey.create(Registries.TEST_INSTANCE, Identifier.withDefaultNamespace(id));
    }
}
