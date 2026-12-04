package net.minecraft;

import com.mojang.logging.LogUtils;
import java.io.FileNotFoundException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.CrashReportCategory;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import org.slf4j.Logger;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.PhysicalMemory;
import oshi.hardware.VirtualMemory;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;
import oshi.spi.SystemInfoFactory;
import oshi.spi.SystemInfoProvider;

/* loaded from: client (1).jar:net/minecraft/SystemReport.class */
public class SystemReport {
    public static final long BYTES_PER_MEBIBYTE = 1048576;
    private static final long ONE_GIGA = 1000000000;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static String versionName = "Unknown";
    private static String versionId = "Unknown";
    private static String debugFlagPrefix = SharedConstants.DEBUG_FLAG_PREFIX;
    private static final String OPERATING_SYSTEM = System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
    private static final String JAVA_VERSION = System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
    private static final String JAVA_VM_VERSION = System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    private final List<CrashReportCategory.Entry> entries = new ArrayList();

    public static void setVersionDetails(final String name, final String id, final String debugPrefix) {
        versionName = name;
        versionId = id;
        debugFlagPrefix = debugPrefix;
    }

    public SystemReport() {
        setDetail("Minecraft Version", versionName);
        setDetail("Minecraft Version ID", versionId);
        setDetail("Operating System", OPERATING_SYSTEM);
        setDetail("Java Version", JAVA_VERSION);
        setDetail("Java VM Version", JAVA_VM_VERSION);
        setDetail("Memory", () -> {
            Runtime runtime = Runtime.getRuntime();
            long max = runtime.maxMemory();
            long total = runtime.totalMemory();
            long free = runtime.freeMemory();
            long j = max / BYTES_PER_MEBIBYTE;
            long j2 = total / BYTES_PER_MEBIBYTE;
            long freeMb = free / BYTES_PER_MEBIBYTE;
            return free + " bytes (" + free + " MiB) / " + freeMb + " bytes (" + free + " MiB) up to " + total + " bytes (" + free + " MiB)";
        });
        setDetail("Memory (heap)", () -> {
            return printMemoryUsage(ManagementFactory.getMemoryMXBean().getHeapMemoryUsage());
        });
        setDetail("Memory (non-heap)", () -> {
            return printMemoryUsage(ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage());
        });
        setDetail("CPUs", () -> {
            return String.valueOf(Runtime.getRuntime().availableProcessors());
        });
        ignoreErrors("hardware", () -> {
            putHardware(SystemInfoFactory.create());
        });
        ignoreErrors("software", () -> {
            putSoftware(SystemInfoFactory.create());
        });
        setDetail("JVM Flags", () -> {
            return printJvmFlags(arg -> {
                return arg.startsWith("-X");
            });
        });
        setDetail("Debug Flags", () -> {
            return printJvmFlags(arg -> {
                return arg.startsWith("-D" + debugFlagPrefix);
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String printMemoryUsage(final MemoryUsage memoryUsage) {
        return String.format(Locale.ROOT, "init: %03dMiB, used: %03dMiB, committed: %03dMiB, max: %03dMiB", Long.valueOf(memoryUsage.getInit() / BYTES_PER_MEBIBYTE), Long.valueOf(memoryUsage.getUsed() / BYTES_PER_MEBIBYTE), Long.valueOf(memoryUsage.getCommitted() / BYTES_PER_MEBIBYTE), Long.valueOf(memoryUsage.getMax() / BYTES_PER_MEBIBYTE));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String printJvmFlags(final Predicate<String> selector) {
        List<String> allArguments = ManagementFactory.getRuntimeMXBean().getInputArguments();
        List<String> selectedArguments = allArguments.stream().filter(selector).toList();
        return String.format(Locale.ROOT, "%d total; %s", Integer.valueOf(selectedArguments.size()), String.join(" ", selectedArguments));
    }

    public void setDetail(final String key, final String value) {
        this.entries.add(new CrashReportCategory.Entry(key, value));
    }

    public void setDetail(final String key, final CrashReportDetail<Object> valueSupplier) {
        try {
            this.entries.add(new CrashReportCategory.Entry(key, valueSupplier.call()));
        } catch (Throwable t) {
            LOGGER.warn("Failed to get system info for {}", key, t);
            this.entries.add(new CrashReportCategory.Entry(key, t));
        }
    }

    private void putHardware(final SystemInfoProvider systemInfo) {
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        ignoreErrors("processor", () -> {
            putProcessor(hardware.getProcessor());
        });
        ignoreErrors("graphics", () -> {
            putGraphics(hardware.getGraphicsCards());
        });
        ignoreErrors("memory", () -> {
            putMemory(hardware.getMemory());
        });
        ignoreErrors("storage", this::putStorage);
    }

    private void putSoftware(final SystemInfoProvider systemInfo) {
        OperatingSystem os = systemInfo.getOperatingSystem();
        Objects.requireNonNull(os);
        setDetail("Operating System Version", this::toString);
        Objects.requireNonNull(os);
        setDetail("Process Elevated", this::isElevated);
        ignoreErrors("process", () -> {
            putProcessDetails(os.getCurrentProcess());
        });
    }

    private void ignoreErrors(final String group, final Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            LOGGER.warn("Failed retrieving info for group {}", group, t);
            this.entries.add(new CrashReportCategory.Entry(group, t));
        }
    }

    public static float sizeInMiB(final long bytes) {
        return ((float) bytes) / 1048576.0f;
    }

    private void putPhysicalMemory(final List<PhysicalMemory> memoryPackages) {
        int memorySlot = 0;
        for (PhysicalMemory physicalMemory : memoryPackages) {
            int i = memorySlot;
            memorySlot++;
            String prefix = String.format(Locale.ROOT, "Memory slot #%d ", Integer.valueOf(i));
            setDetail(prefix + "capacity (MiB)", () -> {
                return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(physicalMemory.getCapacity())));
            });
            setDetail(prefix + "clockSpeed (GHz)", () -> {
                return String.format(Locale.ROOT, "%.2f", Float.valueOf(((float) physicalMemory.getClockSpeed()) / 1.0E9f));
            });
            Objects.requireNonNull(physicalMemory);
            setDetail(prefix + "type", this::getMemoryType);
        }
    }

    private void putVirtualMemory(final VirtualMemory virtualMemory) {
        setDetail("Virtual memory max (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(virtualMemory.getVirtualMax())));
        });
        setDetail("Virtual memory used (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(virtualMemory.getVirtualInUse())));
        });
        setDetail("Swap memory total (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(virtualMemory.getSwapTotal())));
        });
        setDetail("Swap memory used (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(virtualMemory.getSwapUsed())));
        });
    }

    private void putMemory(final GlobalMemory memory) {
        ignoreErrors("physical memory", () -> {
            putPhysicalMemory(memory.getPhysicalMemory());
        });
        ignoreErrors("virtual memory", () -> {
            putVirtualMemory(memory.getVirtualMemory());
        });
    }

    private void putGraphics(final List<GraphicsCard> graphicsCards) {
        int gpuIndex = 0;
        for (GraphicsCard graphicsCard : graphicsCards) {
            int i = gpuIndex;
            gpuIndex++;
            String prefix = String.format(Locale.ROOT, "Graphics card #%d ", Integer.valueOf(i));
            Objects.requireNonNull(graphicsCard);
            setDetail(prefix + "name", this::getName);
            Objects.requireNonNull(graphicsCard);
            setDetail(prefix + "vendor", this::getVendor);
            setDetail(prefix + "VRAM (MiB)", () -> {
                return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(graphicsCard.getVRam())));
            });
            Objects.requireNonNull(graphicsCard);
            setDetail(prefix + "deviceId", this::getDeviceId);
            Objects.requireNonNull(graphicsCard);
            setDetail(prefix + "versionInfo", this::getVersionInfo);
        }
    }

    private void putProcessor(final CentralProcessor processor) {
        CentralProcessor.ProcessorIdentifier processorIdentifier = processor.getProcessorIdentifier();
        Objects.requireNonNull(processorIdentifier);
        setDetail("Processor Vendor", this::getVendor);
        Objects.requireNonNull(processorIdentifier);
        setDetail("Processor Name", this::getName);
        Objects.requireNonNull(processorIdentifier);
        setDetail("Identifier", this::getIdentifier);
        Objects.requireNonNull(processorIdentifier);
        setDetail("Microarchitecture", this::getMicroarchitecture);
        setDetail("Frequency (GHz)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(((float) processorIdentifier.getVendorFreq()) / 1.0E9f));
        });
        setDetail("Number of physical packages", () -> {
            return String.valueOf(processor.getPhysicalPackageCount());
        });
        setDetail("Number of physical CPUs", () -> {
            return String.valueOf(processor.getPhysicalProcessorCount());
        });
        setDetail("Number of logical CPUs", () -> {
            return String.valueOf(processor.getLogicalProcessorCount());
        });
    }

    private void putStorage() {
        putSpaceForProperty("jna.tmpdir");
        putSpaceForProperty("org.lwjgl.system.SharedLibraryExtractPath");
        putSpaceForProperty("io.netty.native.workdir");
        putSpaceForProperty("java.io.tmpdir");
        putSpaceForPath("workdir", () -> {
            return LocalTime.ROOT_LOCALE;
        });
    }

    private void putProcessDetails(final OSProcess process) {
        setDetail("Process Loads", () -> {
            double userTimeSeconds = process.getUserTime() / 1000.0d;
            double kernelTimeSeconds = process.getKernelTime() / 1000.0d;
            double upTimeSeconds = process.getUpTime() / 1000.0d;
            double totalTimeSeconds = kernelTimeSeconds + userTimeSeconds;
            return String.format(Locale.ROOT, "Uptime: %.0fs, user: %.0fs (%.2f%%), kernel: %.0fs (%.2f%%), total: %.0fs (%.2f%%)", Double.valueOf(upTimeSeconds), Double.valueOf(userTimeSeconds), Double.valueOf((userTimeSeconds / upTimeSeconds) * 100.0d), Double.valueOf(kernelTimeSeconds), Double.valueOf((kernelTimeSeconds / upTimeSeconds) * 100.0d), Double.valueOf(totalTimeSeconds), Double.valueOf((totalTimeSeconds / upTimeSeconds) * 100.0d));
        });
        setDetail("Process Virtual Size (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(process.getVirtualSize())));
        });
        setDetail("Process Resident Size (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(process.getResidentMemory())));
        });
        setDetail("Process Resident Private Size (MiB)", () -> {
            return String.format(Locale.ROOT, "%.2f", Float.valueOf(sizeInMiB(process.getPrivateResidentMemory())));
        });
    }

    private void putSpaceForProperty(final String env) {
        putSpaceForPath(env, () -> {
            return System.getProperty(env);
        });
    }

    private void putSpaceForPath(final String id, final Supplier<String> pathSupplier) {
        String key = "Space in storage for " + id + " (MiB)";
        try {
            try {
                String path = pathSupplier.get();
                if (path == null) {
                    setDetail(key, "<path not set>");
                    return;
                }
                FileStore store = Files.getFileStore(Path.of(path, new String[0]));
                setDetail(key, () -> {
                    return String.format(Locale.ROOT, "available: %.2f, total: %.2f", Float.valueOf(sizeInMiB(store.getUsableSpace())), Float.valueOf(sizeInMiB(store.getTotalSpace())));
                });
            } catch (InvalidPathException e) {
                LOGGER.warn("{} is not a path", id, e);
                setDetail(key, "<invalid path>");
            } catch (Exception e2) {
                LOGGER.warn("Failed retrieving storage space for {}", id, e2);
                setDetail(key, "ERR");
            }
        } catch (FileNotFoundException | NoSuchFileException e3) {
            setDetail(key, "<no such file>");
        }
    }

    public void appendToCrashReportString(final StringBuilder sb) {
        sb.append("-- ").append("System Details").append(" --\n");
        sb.append("Details:");
        this.entries.forEach(entry -> {
            sb.append("\n\t");
            sb.append(entry.key());
            sb.append(": ");
            sb.append(entry.value());
        });
    }

    public String toLineSeparatedString() {
        return (String) this.entries.stream().map(e -> {
            return e.key() + ": " + e.value();
        }).collect(Collectors.joining(System.lineSeparator()));
    }
}
