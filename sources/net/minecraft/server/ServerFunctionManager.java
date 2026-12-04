package net.minecraft.server;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/ServerFunctionManager.class */
public class ServerFunctionManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier TICK_FUNCTION_TAG = Identifier.withDefaultNamespace("tick");
    private static final Identifier LOAD_FUNCTION_TAG = Identifier.withDefaultNamespace("load");
    private final MinecraftServer server;
    private List<CommandFunction<CommandSourceStack>> ticking = ImmutableList.of();
    private boolean postReload;
    private ServerFunctionLibrary library;

    public ServerFunctionManager(final MinecraftServer server, final ServerFunctionLibrary library) {
        this.server = server;
        this.library = library;
        postReload(library);
    }

    public void tick() {
        if (!this.server.tickRateManager().runsNormally()) {
            return;
        }
        if (this.postReload) {
            this.postReload = false;
            Collection<CommandFunction<CommandSourceStack>> functions = this.library.getTag(LOAD_FUNCTION_TAG).orElse(List.of());
            executeTagFunctions(functions, LOAD_FUNCTION_TAG);
        }
        executeTagFunctions(this.ticking, TICK_FUNCTION_TAG);
    }

    private void executeTagFunctions(final Collection<CommandFunction<CommandSourceStack>> functions, final Identifier loadFunctionTag) {
        ProfilerFiller profilerFiller = Profiler.get();
        Objects.requireNonNull(loadFunctionTag);
        profilerFiller.push(this::toString);
        for (CommandFunction<CommandSourceStack> function : functions) {
            execute(function, getGameLoopSender());
        }
        Profiler.get().pop();
    }

    public static void execute(final CommandFunction<CommandSourceStack> functionIn, final CommandSourceStack sender) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push(() -> {
            return "function " + String.valueOf(functionIn.id());
        });
        try {
            try {
                InstantiatedFunction<CommandSourceStack> function = functionIn.instantiate(null);
                Commands.executeCommandInContext(sender, context -> {
                    ExecutionContext.queueInitialFunctionCall(context, function, sender, CommandResultCallback.EMPTY);
                });
                profiler.pop();
            } catch (FunctionInstantiationException e) {
                profiler.pop();
            } catch (Exception e2) {
                LOGGER.warn("Failed to execute function {}", functionIn.id(), e2);
                profiler.pop();
            }
        } catch (Throwable th) {
            profiler.pop();
            throw th;
        }
    }

    public void replaceLibrary(final ServerFunctionLibrary library) {
        this.library = library;
        postReload(library);
    }

    private void postReload(final ServerFunctionLibrary library) {
        this.ticking = (List) library.getTag(TICK_FUNCTION_TAG).map((v0) -> {
            return List.copyOf(v0);
        }).orElse(List.of());
        this.postReload = true;
    }

    public CommandSourceStack getGameLoopSender() {
        return ((CommandSourceStack) Objects.requireNonNull(this.server.createCommandSourceStack(), "server not started")).withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput();
    }

    public Optional<CommandFunction<CommandSourceStack>> get(final Identifier id) {
        return this.library.getFunction(id);
    }

    public Optional<List<CommandFunction<CommandSourceStack>>> getTag(final Identifier id) {
        return this.library.getTag(id);
    }

    public Iterable<Identifier> getFunctionNames() {
        return this.library.getFunctions().keySet();
    }

    public Iterable<Identifier> getTagNames() {
        return this.library.getAvailableTags();
    }
}
