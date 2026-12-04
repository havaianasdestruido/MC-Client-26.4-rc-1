package net.minecraft.util;

import com.google.common.base.Ticker;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import com.google.common.util.concurrent.MoreExecutors;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceImmutableList;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.CharPredicate;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SuppressForbidden;
import net.minecraft.TracingExecutor;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.core.Registry;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.util.TimeSource;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.level.block.state.properties.Property;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/Util.class */
public class Util {
    private static final int DEFAULT_MAX_THREADS = 255;
    private static final int DEFAULT_SAFE_FILE_OPERATION_RETRIES = 10;
    private static final String MAX_THREADS_SYSTEM_PROPERTY = "max.bg.threads";
    public static final int LINEAR_LOOKUP_THRESHOLD = 8;
    public static final long NANOS_PER_MILLI = 1000000;
    public static final long MILLIS_PER_SECOND = 1000;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TracingExecutor BACKGROUND_EXECUTOR = makeExecutor("Main");
    private static final TracingExecutor IO_POOL = makeIoExecutor("IO-Worker-", false);
    private static final TracingExecutor DOWNLOAD_POOL = makeIoExecutor("Download-", true);
    private static final DateTimeFormatter FILENAME_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss", Locale.ROOT);
    private static final Set<String> ALLOWED_UNTRUSTED_LINK_PROTOCOLS = Set.of("http", "https");
    private static TimeSource.NanoTimeSource timeSource = System::nanoTime;
    private static final TimeSource.NanoTimeSource INDIRECT_TIME_SOURCE = () -> {
        return timeSource.getAsLong();
    };
    public static final Ticker TICKER = new Ticker() { // from class: net.minecraft.util.Util.1
        public long read() {
            return Util.timeSource.getAsLong();
        }
    };
    public static final UUID NIL_UUID = new UUID(0, 0);
    public static final FileSystemProvider ZIP_FILE_SYSTEM_PROVIDER = FileSystemProvider.installedProviders().stream().filter(p -> {
        return p.getScheme().equalsIgnoreCase("jar");
    }).findFirst().orElseThrow(() -> {
        return new IllegalStateException("No jar file system provider found");
    });
    public static final Escaper CONTROL_CHARACTER_ESCAPER = ((Escapers.Builder) make(Escapers.builder(), escaper -> {
        String str;
        HexFormat hexFormat = HexFormat.of().withUpperCase();
        char c = 0;
        while (true) {
            char c2 = c;
            if (c2 <= 255) {
                if (Character.isISOControl(c2)) {
                    switch (c2) {
                        case 7:
                            str = "\\a";
                            break;
                        case '\b':
                            str = "\\b";
                            break;
                        case '\t':
                            str = "\\t";
                            break;
                        case '\n':
                            str = "\\n";
                            break;
                        case 11:
                            str = "\\v";
                            break;
                        case '\f':
                            str = "\\f";
                            break;
                        case '\r':
                            str = "\\r";
                            break;
                        default:
                            str = "\\x" + hexFormat.toHexDigits(c2, 2);
                            break;
                    }
                    String replacement = str;
                    escaper.addEscape(c2, replacement);
                }
                c = (char) (c2 + 1);
            } else {
                escaper.addEscape('\\', "\\\\");
                return;
            }
        }
    })).build();

    public static <K, V> Collector<Map.Entry<? extends K, ? extends V>, ?, Map<K, V>> toMap() {
        return Collectors.toMap((v0) -> {
            return v0.getKey();
        }, (v0) -> {
            return v0.getValue();
        });
    }

    public static <T> Collector<T, ?, List<T>> toMutableList() {
        return Collectors.toCollection(ArrayList::new);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static <T extends Comparable<T>> String getPropertyName(final Property<T> key, final Object value) {
        return key.getName((Comparable) value);
    }

    public static String makeDescriptionId(final String prefix, final Identifier location) {
        if (location == null) {
            return prefix + ".unregistered_sadface";
        }
        return prefix + "." + location.getNamespace() + "." + location.getPath().replace('/', '.');
    }

    public static TimeSource.NanoTimeSource timeSource() {
        return INDIRECT_TIME_SOURCE;
    }

    public static void setTimeSource(final TimeSource.NanoTimeSource timeSource2) {
        timeSource = timeSource2;
    }

    public static void shutdownTimeSource() {
        long currentTime = timeSource.getAsLong();
        timeSource = TimeSource.constant(currentTime);
    }

    public static long getMillis() {
        return getNanos() / NANOS_PER_MILLI;
    }

    public static long getNanos() {
        return timeSource.getAsLong();
    }

    public static long getEpochMillis() {
        return Instant.now().toEpochMilli();
    }

    public static long toMillis(final double seconds) {
        return Mth.floor(seconds * 1000.0d);
    }

    public static String getFilenameFormattedDateTime() {
        return FILENAME_DATE_TIME_FORMATTER.format(ZonedDateTime.now());
    }

    private static TracingExecutor makeExecutor(final String name) {
        ExecutorService executor;
        int threads = maxAllowedExecutorThreads();
        if (threads <= 0) {
            executor = MoreExecutors.newDirectExecutorService();
        } else {
            AtomicInteger workerCount = new AtomicInteger(1);
            executor = new ForkJoinPool(threads, pool -> {
                final String threadName = "Worker-" + name + "-" + workerCount.getAndIncrement();
                ForkJoinWorkerThread thread = new ForkJoinWorkerThread(pool) { // from class: net.minecraft.util.Util.2
                    @Override // java.util.concurrent.ForkJoinWorkerThread
                    protected void onStart() {
                        TracyClient.setThreadName(threadName, name.hashCode());
                        super.onStart();
                    }

                    @Override // java.util.concurrent.ForkJoinWorkerThread
                    protected void onTermination(final Throwable exception) {
                        if (exception != null) {
                            Util.LOGGER.warn("{} died", getName(), exception);
                        } else {
                            Util.LOGGER.debug("{} shutdown", getName());
                        }
                        super.onTermination(exception);
                    }
                };
                thread.setName(threadName);
                return thread;
            }, Util::onThreadException, true);
        }
        return new TracingExecutor(executor);
    }

    public static int maxAllowedExecutorThreads() {
        return Math.clamp(Runtime.getRuntime().availableProcessors() - 1, 1, getMaxThreads());
    }

    private static int getMaxThreads() {
        String maxThreadsString = System.getProperty(MAX_THREADS_SYSTEM_PROPERTY);
        if (maxThreadsString != null) {
            try {
                int maxThreads = Integer.parseInt(maxThreadsString);
                if (maxThreads >= 1 && maxThreads <= 255) {
                    return maxThreads;
                }
                LOGGER.error("Wrong {} property value '{}'. Should be an integer value between 1 and {}.", new Object[]{MAX_THREADS_SYSTEM_PROPERTY, maxThreadsString, 255});
                return 255;
            } catch (NumberFormatException e) {
                LOGGER.error("Could not parse {} property value '{}'. Should be an integer value between 1 and {}.", new Object[]{MAX_THREADS_SYSTEM_PROPERTY, maxThreadsString, 255});
                return 255;
            }
        }
        return 255;
    }

    public static TracingExecutor backgroundExecutor() {
        return BACKGROUND_EXECUTOR;
    }

    public static TracingExecutor ioPool() {
        return IO_POOL;
    }

    public static TracingExecutor nonCriticalIoPool() {
        return DOWNLOAD_POOL;
    }

    public static void shutdownExecutors() {
        BACKGROUND_EXECUTOR.shutdownAndAwait(3L, TimeUnit.SECONDS);
        IO_POOL.shutdownAndAwait(3L, TimeUnit.SECONDS);
    }

    private static TracingExecutor makeIoExecutor(final String prefix, final boolean daemon) {
        AtomicInteger workerCount = new AtomicInteger(1);
        return new TracingExecutor(Executors.newCachedThreadPool(runnable -> {
            String name = prefix + workerCount.getAndIncrement();
            Thread thread = new Thread(runnable, name);
            TracyClient.setThreadName(name, prefix.hashCode());
            thread.setDaemon(daemon);
            thread.setUncaughtExceptionHandler(Util::onThreadException);
            return thread;
        }));
    }

    public static void throwAsRuntime(final Throwable throwable) {
        if (!(throwable instanceof RuntimeException)) {
            throw new RuntimeException(throwable);
        }
        RuntimeException runtimeException = (RuntimeException) throwable;
    }

    private static void onThreadException(final Thread thread, Throwable throwable) {
        CrashReport report;
        DevUtil.pauseInIde(throwable);
        if (throwable instanceof CompletionException) {
            throwable = throwable.getCause();
        }
        LOGGER.error("Caught exception in thread {}", thread, throwable);
        if (throwable instanceof ReportedException) {
            ReportedException reportedException = (ReportedException) throwable;
            report = reportedException.getReport();
        } else {
            report = CrashReport.forThrowable(throwable, "Exception on worker thread");
        }
        CrashReportCategory threadInfo = report.addCategory("ThreadInfo");
        threadInfo.setDetail(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, thread.getName());
        BlockableEventLoop.relayDelayCrash(report);
    }

    public static Type<?> fetchChoiceType(final DSL.TypeReference reference, final String name) {
        if (!SharedConstants.CHECK_DATA_FIXER_SCHEMA) {
            return null;
        }
        return doFetchChoiceType(reference, name);
    }

    private static Type<?> doFetchChoiceType(final DSL.TypeReference reference, final String name) {
        Type<?> dataType = null;
        try {
            dataType = DataFixers.getDataFixer().getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().dataVersion().version())).getChoiceType(reference, name);
        } catch (IllegalArgumentException e) {
            LOGGER.error("No data fixer registered for {}", name);
            if (DevUtil.IS_RUNNING_IN_IDE) {
                throw e;
            }
        }
        return dataType;
    }

    public static void runNamed(final Runnable runnable, final String name) {
        if (DevUtil.IS_RUNNING_IN_IDE) {
            Thread thread = Thread.currentThread();
            String oldName = thread.getName();
            thread.setName(name);
            try {
                Zone ignored = TracyClient.beginZone(name, DevUtil.IS_RUNNING_IN_IDE);
                runnable.run();
                if (ignored != null) {
                    ignored.close();
                }
                return;
            } finally {
                thread.setName(oldName);
            }
        }
        Zone ignored2 = TracyClient.beginZone(name, DevUtil.IS_RUNNING_IN_IDE);
        try {
            runnable.run();
            if (ignored2 != null) {
                ignored2.close();
            }
        } catch (Throwable th) {
            if (ignored2 != null) {
                try {
                    ignored2.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static <T> String getRegisteredName(final Registry<T> registry, final T entry) {
        Identifier key = registry.getKey(entry);
        if (key == null) {
            return "[unregistered]";
        }
        return key.toString();
    }

    public static <T> Predicate<T> allOf() {
        return context -> {
            return true;
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static <T> Predicate<T> allOf(final Predicate<? super T> condition) {
        return condition;
    }

    public static <T> Predicate<T> allOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2) {
        return context -> {
            return condition1.test(context) && condition2.test(context);
        };
    }

    public static <T> Predicate<T> allOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2, final Predicate<? super T> condition3) {
        return context -> {
            return condition1.test(context) && condition2.test(context) && condition3.test(context);
        };
    }

    public static <T> Predicate<T> allOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2, final Predicate<? super T> condition3, final Predicate<? super T> condition4) {
        return context -> {
            return condition1.test(context) && condition2.test(context) && condition3.test(context) && condition4.test(context);
        };
    }

    public static <T> Predicate<T> allOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2, final Predicate<? super T> condition3, final Predicate<? super T> condition4, final Predicate<? super T> condition5) {
        return context -> {
            return condition1.test(context) && condition2.test(context) && condition3.test(context) && condition4.test(context) && condition5.test(context);
        };
    }

    @SafeVarargs
    public static <T> Predicate<T> allOf(final Predicate<? super T>... conditions) {
        return context -> {
            for (Predicate predicate : conditions) {
                if (!predicate.test(context)) {
                    return false;
                }
            }
            return true;
        };
    }

    public static <T> Predicate<T> allOf(final List<? extends Predicate<? super T>> conditions) {
        switch (conditions.size()) {
            case 0:
                return allOf();
            case 1:
                return allOf(conditions.get(0));
            case 2:
                return allOf(conditions.get(0), conditions.get(1));
            case 3:
                return allOf(conditions.get(0), conditions.get(1), conditions.get(2));
            case 4:
                return allOf(conditions.get(0), conditions.get(1), conditions.get(2), conditions.get(3));
            case 5:
                return allOf(conditions.get(0), conditions.get(1), conditions.get(2), conditions.get(3), conditions.get(4));
            default:
                Predicate<? super T>[] conditionsCopy = (Predicate[]) conditions.toArray(x$0 -> {
                    return new Predicate[x$0];
                });
                return allOf(conditionsCopy);
        }
    }

    public static <T> Predicate<T> anyOf() {
        return context -> {
            return false;
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static <T> Predicate<T> anyOf(final Predicate<? super T> condition1) {
        return condition1;
    }

    public static <T> Predicate<T> anyOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2) {
        return context -> {
            return condition1.test(context) || condition2.test(context);
        };
    }

    public static <T> Predicate<T> anyOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2, final Predicate<? super T> condition3) {
        return context -> {
            return condition1.test(context) || condition2.test(context) || condition3.test(context);
        };
    }

    public static <T> Predicate<T> anyOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2, final Predicate<? super T> condition3, final Predicate<? super T> condition4) {
        return context -> {
            return condition1.test(context) || condition2.test(context) || condition3.test(context) || condition4.test(context);
        };
    }

    public static <T> Predicate<T> anyOf(final Predicate<? super T> condition1, final Predicate<? super T> condition2, final Predicate<? super T> condition3, final Predicate<? super T> condition4, final Predicate<? super T> condition5) {
        return context -> {
            return condition1.test(context) || condition2.test(context) || condition3.test(context) || condition4.test(context) || condition5.test(context);
        };
    }

    @SafeVarargs
    public static <T> Predicate<T> anyOf(final Predicate<? super T>... conditions) {
        return context -> {
            for (Predicate predicate : conditions) {
                if (predicate.test(context)) {
                    return true;
                }
            }
            return false;
        };
    }

    public static <T> Predicate<T> anyOf(final List<? extends Predicate<? super T>> conditions) {
        switch (conditions.size()) {
            case 0:
                return anyOf();
            case 1:
                return anyOf(conditions.get(0));
            case 2:
                return anyOf(conditions.get(0), conditions.get(1));
            case 3:
                return anyOf(conditions.get(0), conditions.get(1), conditions.get(2));
            case 4:
                return anyOf(conditions.get(0), conditions.get(1), conditions.get(2), conditions.get(3));
            case 5:
                return anyOf(conditions.get(0), conditions.get(1), conditions.get(2), conditions.get(3), conditions.get(4));
            default:
                Predicate<? super T>[] conditionsCopy = (Predicate[]) conditions.toArray(x$0 -> {
                    return new Predicate[x$0];
                });
                return anyOf(conditionsCopy);
        }
    }

    public static <T> boolean isSymmetrical(final int width, final int height, final List<T> ingredients) {
        if (width == 1) {
            return true;
        }
        int centerX = width / 2;
        for (int y = 0; y < height; y++) {
            for (int leftX = 0; leftX < centerX; leftX++) {
                int rightX = (width - 1) - leftX;
                T left = ingredients.get(leftX + (y * width));
                T right = ingredients.get(rightX + (y * width));
                if (!left.equals(right)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static int growByHalf(final int currentSize, final int minimalNewSize) {
        return (int) Math.max(Math.min(currentSize + (currentSize >> 1), 2147483639L), minimalNewSize);
    }

    @SuppressForbidden(reason = "Intentional use of default locale for user-visible date")
    public static DateTimeFormatter localizedDateFormatter(final FormatStyle formatStyle) {
        return DateTimeFormatter.ofLocalizedDateTime(formatStyle);
    }

    public static ThreadInfo[] dumpThreadInfo() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        return threadMXBean.dumpAllThreads(threadMXBean.isObjectMonitorUsageSupported(), threadMXBean.isSynchronizerUsageSupported());
    }

    /* loaded from: client (1).jar:net/minecraft/util/Util$OS.class */
    public enum OS {
        LINUX("linux"),
        SOLARIS("solaris"),
        WINDOWS("windows"),
        OSX("mac"),
        UNKNOWN("unknown");
        
        private final String telemetryName;

        OS(final String telemetryName) {
            this.telemetryName = telemetryName;
        }

        public String telemetryName() {
            return this.telemetryName;
        }
    }

    public static OS getPlatform() {
        String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (osName.contains("win")) {
            return OS.WINDOWS;
        }
        if (osName.contains("mac")) {
            return OS.OSX;
        }
        if (osName.contains("solaris")) {
            return OS.SOLARIS;
        }
        if (osName.contains("sunos")) {
            return OS.SOLARIS;
        }
        if (osName.contains("linux")) {
            return OS.LINUX;
        }
        if (osName.contains("unix")) {
            return OS.LINUX;
        }
        return OS.UNKNOWN;
    }

    public static URI parseAndValidateUntrustedUri(final String uri) throws URISyntaxException {
        URI parsedUri = new URI(uri);
        String scheme = parsedUri.getScheme();
        if (scheme == null) {
            throw new URISyntaxException(uri, "Missing protocol in URI: " + uri);
        }
        String protocol = scheme.toLowerCase(Locale.ROOT);
        if (!ALLOWED_UNTRUSTED_LINK_PROTOCOLS.contains(protocol)) {
            throw new URISyntaxException(uri, "Unsupported protocol in URI: " + uri);
        }
        return parsedUri;
    }

    public static <T> T findNextInIterable(final Iterable<T> collection, final T current) {
        Iterator<T> iterator = collection.iterator();
        T first = iterator.next();
        if (current != null) {
            T property = first;
            while (property != current) {
                if (iterator.hasNext()) {
                    property = iterator.next();
                }
            }
            if (iterator.hasNext()) {
                return iterator.next();
            }
        }
        return first;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static <T> T findPreviousInIterable(final Iterable<T> collection, final T current) {
        T last;
        Iterator<T> iterator = collection.iterator();
        T t = null;
        while (true) {
            last = t;
            if (!iterator.hasNext()) {
                break;
            }
            T next = iterator.next();
            if (next == current) {
                if (last == null) {
                    last = iterator.hasNext() ? Iterators.getLast(iterator) : current;
                }
            } else {
                t = next;
            }
        }
        return last;
    }

    public static <T> T make(final Supplier<T> factory) {
        return factory.get();
    }

    public static <T> T make(final T t, final Consumer<? super T> consumer) {
        consumer.accept(t);
        return t;
    }

    public static <K extends Enum<K>, V> Map<K, V> makeEnumMap(final Class<K> keyType, final Function<K, V> function) {
        K[] enumConstants;
        EnumMap<K, V> map = new EnumMap<>(keyType);
        for (K key : keyType.getEnumConstants()) {
            map.put((EnumMap<K, V>) key, (K) function.apply(key));
        }
        return map;
    }

    public static <K, V1, V2> Map<K, V2> mapValues(final Map<K, V1> map, final Function<? super V1, V2> valueMapper) {
        return (Map) map.entrySet().stream().collect(Collectors.toMap((v0) -> {
            return v0.getKey();
        }, e -> {
            return valueMapper.apply(e.getValue());
        }));
    }

    public static <K, V1, V2> Map<K, V2> mapValuesLazy(final Map<K, V1> map, final com.google.common.base.Function<V1, V2> valueMapper) {
        return Maps.transformValues(map, valueMapper);
    }

    public static <T extends Enum<T>> Set<T> allOfEnumExcept(final T value) {
        return EnumSet.complementOf(EnumSet.of(value));
    }

    public static <V> CompletableFuture<List<V>> sequence(final List<? extends CompletableFuture<V>> futures) {
        if (futures.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }
        if (futures.size() == 1) {
            return ((CompletableFuture) futures.getFirst()).thenApply(ObjectLists::singleton);
        }
        CompletableFuture<Void> all = CompletableFuture.allOf((CompletableFuture[]) futures.toArray(new CompletableFuture[0]));
        return (CompletableFuture<List<V>>) all.thenApply(ignored -> {
            return futures.stream().map((v0) -> {
                return v0.join();
            }).toList();
        });
    }

    public static <V> CompletableFuture<List<V>> sequenceFailFast(final List<? extends CompletableFuture<? extends V>> futures) {
        CompletableFuture<List<V>> failureFuture = new CompletableFuture<>();
        Objects.requireNonNull(failureFuture);
        return fallibleSequence(futures, this::completeExceptionally).applyToEither((CompletionStage) failureFuture, Function.identity());
    }

    public static <V> CompletableFuture<List<V>> sequenceFailFastAndCancel(final List<? extends CompletableFuture<? extends V>> futures) {
        CompletableFuture<List<V>> failureFuture = new CompletableFuture<>();
        return fallibleSequence(futures, exception -> {
            if (failureFuture.completeExceptionally(exception)) {
                Iterator i$ = futures.iterator();
                while (i$.hasNext()) {
                    ((CompletableFuture) i$.next()).cancel(true);
                }
            }
        }).applyToEither((CompletionStage) failureFuture, Function.identity());
    }

    private static <V> CompletableFuture<List<V>> fallibleSequence(final List<? extends CompletableFuture<? extends V>> futures, final Consumer<Throwable> failureHandler) {
        ObjectArrayList<V> results = new ObjectArrayList<>();
        results.size(futures.size());
        CompletableFuture<?>[] decoratedFutures = new CompletableFuture[futures.size()];
        for (int i = 0; i < futures.size(); i++) {
            int index = i;
            decoratedFutures[i] = futures.get(i).whenComplete(result, exception -> {
                if (exception != null) {
                    failureHandler.accept(exception);
                } else {
                    results.set(index, result);
                }
            });
        }
        return (CompletableFuture<List<V>>) CompletableFuture.allOf(decoratedFutures).thenApply(nothing -> {
            return results;
        });
    }

    public static <T> Optional<T> ifElse(final Optional<T> input, final Consumer<T> onTrue, final Runnable onFalse) {
        if (input.isPresent()) {
            onTrue.accept(input.get());
        } else {
            onFalse.run();
        }
        return input;
    }

    public static <T> Supplier<T> name(final Supplier<T> task, final Supplier<String> nameGetter) {
        if (SharedConstants.DEBUG_NAMED_RUNNABLES) {
            final String name = nameGetter.get();
            return new Supplier<T>() { // from class: net.minecraft.util.Util.3
                @Override // java.util.function.Supplier
                public T get() {
                    return (T) task.get();
                }

                public String toString() {
                    return name;
                }
            };
        }
        return task;
    }

    public static Runnable name(final Runnable task, final Supplier<String> nameGetter) {
        if (SharedConstants.DEBUG_NAMED_RUNNABLES) {
            final String name = nameGetter.get();
            return new Runnable() { // from class: net.minecraft.util.Util.4
                @Override // java.lang.Runnable
                public void run() {
                    task.run();
                }

                public String toString() {
                    return name;
                }
            };
        }
        return task;
    }

    public static String describeError(final Throwable err) {
        if (err.getCause() != null) {
            return describeError(err.getCause());
        }
        if (err.getMessage() != null) {
            return err.getMessage();
        }
        return err.toString();
    }

    public static <T> T getRandom(final T[] array, final RandomSource random) {
        return array[random.nextInt(array.length)];
    }

    public static int getRandom(final int[] array, final RandomSource random) {
        return array[random.nextInt(array.length)];
    }

    public static <T> T getRandom(final List<T> list, final RandomSource random) {
        return list.get(random.nextInt(list.size()));
    }

    public static <T> Optional<T> getRandomSafe(final List<T> list, final RandomSource random) {
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(getRandom(list, random));
    }

    private static BooleanSupplier createRenamer(final Path from, final Path to, final CopyOption... options) {
        return new BooleanSupplier() { // from class: net.minecraft.util.Util.5
            @Override // java.util.function.BooleanSupplier
            public boolean getAsBoolean() {
                try {
                    Files.move(from, to, options);
                    return true;
                } catch (IOException e) {
                    Util.LOGGER.error("Failed to rename", e);
                    return false;
                }
            }

            public String toString() {
                return "rename " + String.valueOf(from) + " to " + String.valueOf(to);
            }
        };
    }

    private static BooleanSupplier createDeleter(final Path target) {
        return new BooleanSupplier() { // from class: net.minecraft.util.Util.6
            @Override // java.util.function.BooleanSupplier
            public boolean getAsBoolean() {
                try {
                    Files.deleteIfExists(target);
                    return true;
                } catch (IOException e) {
                    Util.LOGGER.warn("Failed to delete", e);
                    return false;
                }
            }

            public String toString() {
                return "delete old " + String.valueOf(target);
            }
        };
    }

    private static BooleanSupplier createFileDeletedCheck(final Path target) {
        return new BooleanSupplier() { // from class: net.minecraft.util.Util.7
            @Override // java.util.function.BooleanSupplier
            public boolean getAsBoolean() {
                return !Files.exists(target, new LinkOption[0]);
            }

            public String toString() {
                return "verify that " + String.valueOf(target) + " is deleted";
            }
        };
    }

    private static BooleanSupplier createFileCreatedCheck(final Path target) {
        return new BooleanSupplier() { // from class: net.minecraft.util.Util.8
            @Override // java.util.function.BooleanSupplier
            public boolean getAsBoolean() {
                return Files.isRegularFile(target, new LinkOption[0]);
            }

            public String toString() {
                return "verify that " + String.valueOf(target) + " is present";
            }
        };
    }

    private static boolean executeInSequence(final BooleanSupplier... operations) {
        for (BooleanSupplier operation : operations) {
            if (!operation.getAsBoolean()) {
                LOGGER.warn("Failed to execute {}", operation);
                return false;
            }
        }
        return true;
    }

    private static boolean runWithRetries(final int numberOfRetries, final String description, final BooleanSupplier... operations) {
        for (int retry = 0; retry < numberOfRetries; retry++) {
            if (executeInSequence(operations)) {
                return true;
            }
            LOGGER.error("Failed to {}, retrying {}/{}", new Object[]{description, Integer.valueOf(retry), Integer.valueOf(numberOfRetries)});
        }
        LOGGER.error("Failed to {}, aborting, progress might be lost", description);
        return false;
    }

    public static boolean safeMoveFile(final Path fromPath, final Path toPath, final CopyOption... options) {
        return runWithRetries(10, "move from  " + String.valueOf(fromPath) + " to " + String.valueOf(toPath), createRenamer(fromPath, toPath, options), createFileCreatedCheck(toPath));
    }

    public static void safeReplaceFile(final Path targetPath, final Path newPath, final Path backupPath) {
        safeReplaceOrMoveFile(targetPath, newPath, backupPath, false);
    }

    public static boolean safeReplaceOrMoveFile(final Path targetPath, final Path newPath, final Path backupPath, final boolean noRollback) {
        if ((Files.exists(targetPath, new LinkOption[0]) && !runWithRetries(10, "create backup " + String.valueOf(backupPath), createDeleter(backupPath), createRenamer(targetPath, backupPath, new CopyOption[0]), createFileCreatedCheck(backupPath))) || !runWithRetries(10, "remove old " + String.valueOf(targetPath), createDeleter(targetPath), createFileDeletedCheck(targetPath))) {
            return false;
        }
        if (!runWithRetries(10, "replace " + String.valueOf(targetPath) + " with " + String.valueOf(newPath), createRenamer(newPath, targetPath, new CopyOption[0]), createFileCreatedCheck(targetPath)) && !noRollback) {
            runWithRetries(10, "restore " + String.valueOf(targetPath) + " from " + String.valueOf(backupPath), createRenamer(backupPath, targetPath, new CopyOption[0]), createFileCreatedCheck(targetPath));
            return false;
        }
        return true;
    }

    public static int offsetByCodepoints(final String input, int pos, final int offset) {
        int length = input.length();
        if (offset >= 0) {
            for (int i = 0; pos < length && i < offset; i++) {
                int i2 = pos;
                pos++;
                if (Character.isHighSurrogate(input.charAt(i2)) && pos < length && Character.isLowSurrogate(input.charAt(pos))) {
                    pos++;
                }
            }
        } else {
            for (int i3 = offset; pos > 0 && i3 < 0; i3++) {
                pos--;
                if (Character.isLowSurrogate(input.charAt(pos)) && pos > 0 && Character.isHighSurrogate(input.charAt(pos - 1))) {
                    pos--;
                }
            }
        }
        return pos;
    }

    public static Consumer<String> prefix(final String prefix, final Consumer<String> consumer) {
        return s -> {
            consumer.accept(prefix + s);
        };
    }

    public static DataResult<int[]> fixedSize(final IntStream stream, final int size) {
        int[] ints = stream.limit(size + 1).toArray();
        if (ints.length != size) {
            Supplier<String> message = () -> {
                return "Input is not a list of " + size + " ints";
            };
            if (ints.length >= size) {
                return DataResult.error(message, Arrays.copyOf(ints, size));
            }
            return DataResult.error(message);
        }
        return DataResult.success(ints);
    }

    public static DataResult<long[]> fixedSize(final LongStream stream, final int size) {
        long[] longs = stream.limit(size + 1).toArray();
        if (longs.length != size) {
            Supplier<String> message = () -> {
                return "Input is not a list of " + size + " longs";
            };
            if (longs.length >= size) {
                return DataResult.error(message, Arrays.copyOf(longs, size));
            }
            return DataResult.error(message);
        }
        return DataResult.success(longs);
    }

    public static <T> DataResult<List<T>> fixedSize(final List<T> list, final int size) {
        if (list.size() != size) {
            Supplier<String> message = () -> {
                return "Input is not a list of " + size + " elements";
            };
            if (list.size() >= size) {
                return DataResult.error(message, list.subList(0, size));
            }
            return DataResult.error(message);
        }
        return DataResult.success(list);
    }

    public static void startTimerHackThread() {
        Thread timerThread = new Thread("Timer hack thread") { // from class: net.minecraft.util.Util.9
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(2147483647L);
                    } catch (InterruptedException e) {
                        Util.LOGGER.warn("Timer hack thread interrupted, that really should not happen");
                        return;
                    }
                }
            }
        };
        timerThread.setDaemon(true);
        timerThread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
        timerThread.start();
    }

    public static void copyBetweenDirs(final Path sourceDir, final Path targetDir, final Path sourcePath) throws IOException {
        Path relative = sourceDir.relativize(sourcePath);
        Path target = targetDir.resolve(relative);
        Files.copy(sourcePath, target, new CopyOption[0]);
    }

    public static String sanitizeName(final String value, final CharPredicate isAllowedChar) {
        return (String) value.toLowerCase(Locale.ROOT).chars().mapToObj(c -> {
            return isAllowedChar.test((char) c) ? Character.toString((char) c) : PalettedPermutations.DEFAULT_SEPARATOR;
        }).collect(Collectors.joining());
    }

    public static <K, V> SingleKeyCache<K, V> singleKeyCache(final Function<K, V> computeValueFunction) {
        return new SingleKeyCache<>(computeValueFunction);
    }

    public static <T, R> Function<T, R> memoize(final Function<T, R> function) {
        return new Function<T, R>() { // from class: net.minecraft.util.Util.10
            private final Map<T, R> cache = new ConcurrentHashMap();

            @Override // java.util.function.Function
            public R apply(final T arg) {
                return this.cache.computeIfAbsent(arg, function);
            }

            public String toString() {
                return "memoize/1[function=" + String.valueOf(function) + ", size=" + this.cache.size() + "]";
            }
        };
    }

    public static <T, U, R> BiFunction<T, U, R> memoize(final BiFunction<T, U, R> function) {
        return new BiFunction<T, U, R>() { // from class: net.minecraft.util.Util.11
            private final Map<Pair<T, U>, R> cache = new ConcurrentHashMap();

            @Override // java.util.function.BiFunction
            public R apply(final T a, final U b) {
                Map<Pair<T, U>, R> map = this.cache;
                Pair<T, U> of = Pair.of(a, b);
                BiFunction biFunction = function;
                return map.computeIfAbsent(of, args -> {
                    return biFunction.apply(args.getFirst(), args.getSecond());
                });
            }

            public String toString() {
                return "memoize/2[function=" + String.valueOf(function) + ", size=" + this.cache.size() + "]";
            }
        };
    }

    public static <T> List<T> toShuffledList(final Stream<T> stream, final RandomSource random) {
        ObjectArrayList<T> result = (ObjectArrayList) stream.collect(ObjectArrayList.toList());
        shuffle(result, random);
        return result;
    }

    public static IntArrayList toShuffledList(final IntStream stream, final RandomSource random) {
        IntArrayList result = IntArrayList.wrap(stream.toArray());
        int size = result.size();
        for (int i = size; i > 1; i--) {
            int swapTo = random.nextInt(i);
            result.set(i - 1, result.set(swapTo, result.getInt(i - 1)));
        }
        return result;
    }

    public static <T> List<T> shuffledCopy(final T[] array, final RandomSource random) {
        ObjectArrayList<T> copy = new ObjectArrayList<>(array);
        shuffle(copy, random);
        return copy;
    }

    public static <T> List<T> shuffledCopy(final ObjectArrayList<T> list, final RandomSource random) {
        ObjectArrayList<T> copy = new ObjectArrayList<>(list);
        shuffle(copy, random);
        return copy;
    }

    public static <T> void shuffle(final List<T> list, final RandomSource random) {
        int size = list.size();
        for (int i = size; i > 1; i--) {
            int swapTo = random.nextInt(i);
            list.set(i - 1, list.set(swapTo, list.get(i - 1)));
        }
    }

    public static <T> CompletableFuture<T> blockUntilDone(final Function<Executor, CompletableFuture<T>> task) {
        return (CompletableFuture) blockUntilDone(task, (v0) -> {
            return v0.isDone();
        });
    }

    public static <T> T blockUntilDone(final Function<Executor, T> task, final Predicate<T> completionCheck) {
        BlockingQueue<Runnable> tasks = new LinkedBlockingQueue<>();
        Objects.requireNonNull(tasks);
        T result = task.apply((v1) -> {
            r1.add(v1);
        });
        while (!completionCheck.test(result)) {
            try {
                Runnable runnable = tasks.poll(100L, TimeUnit.MILLISECONDS);
                if (runnable != null) {
                    runnable.run();
                }
            } catch (InterruptedException e) {
                LOGGER.warn("Interrupted wait");
            }
        }
        int remainingSize = tasks.size();
        if (remainingSize > 0) {
            LOGGER.warn("Tasks left in queue: {}", Integer.valueOf(remainingSize));
        }
        return result;
    }

    public static <T> ToIntFunction<T> createIndexLookup(final List<T> values) {
        int size = values.size();
        if (size < 8) {
            Objects.requireNonNull(values);
            return this::indexOf;
        }
        Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap(size);
        object2IntOpenHashMap.defaultReturnValue(-1);
        for (int i = 0; i < size; i++) {
            object2IntOpenHashMap.put(values.get(i), i);
        }
        return object2IntOpenHashMap;
    }

    public static <T> ToIntFunction<T> createIndexIdentityLookup(final List<T> values) {
        int size = values.size();
        if (size < 8) {
            ReferenceImmutableList referenceImmutableList = new ReferenceImmutableList(values);
            Objects.requireNonNull(referenceImmutableList);
            return this::indexOf;
        }
        Reference2IntOpenHashMap reference2IntOpenHashMap = new Reference2IntOpenHashMap(size);
        reference2IntOpenHashMap.defaultReturnValue(-1);
        for (int i = 0; i < size; i++) {
            reference2IntOpenHashMap.put(values.get(i), i);
        }
        return reference2IntOpenHashMap;
    }

    public static <T> List<T> copyAndAdd(final List<T> list, final T element) {
        return ImmutableList.builderWithExpectedSize(list.size() + 1).addAll(list).add(element).build();
    }

    public static <T> List<T> copyAndAdd(final List<T> list, final T... elements) {
        return ImmutableList.builderWithExpectedSize(list.size() + elements.length).addAll(list).add(elements).build();
    }

    public static <T> List<T> copyAndAdd(final T element, final List<T> list) {
        return ImmutableList.builderWithExpectedSize(list.size() + 1).add(element).addAll(list).build();
    }

    public static <T> List<T> join(final Collection<T> first, final Collection<T> second) {
        ImmutableList.Builder<T> builder = ImmutableList.builderWithExpectedSize(first.size() + second.size());
        builder.addAll(first);
        builder.addAll(second);
        return builder.build();
    }

    public static <T> List<T> join(final Collection<T>... collections) {
        int size = 0;
        for (Collection<T> collection : collections) {
            size += collection.size();
        }
        ImmutableList.Builder<T> builder = ImmutableList.builderWithExpectedSize(size);
        for (Collection<T> collection2 : collections) {
            builder.addAll(collection2);
        }
        return builder.build();
    }

    public static <K, V> Map<K, V> copyAndPut(final Map<K, V> map, final K key, final V value) {
        return ImmutableMap.builderWithExpectedSize(map.size() + 1).putAll(map).put(key, value).buildKeepingLast();
    }
}
