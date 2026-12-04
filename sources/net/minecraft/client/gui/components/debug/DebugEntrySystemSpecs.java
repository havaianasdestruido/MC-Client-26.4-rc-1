package net.minecraft.client.gui.components.debug;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.DeviceType;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import oshi.hardware.CentralProcessor;
import oshi.spi.SystemInfoFactory;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntrySystemSpecs.class */
public class DebugEntrySystemSpecs implements DebugScreenEntry {
    private static String cpuInfo;

    public static String getCpuInfo() {
        if (cpuInfo == null) {
            cpuInfo = "<unknown>";
            try {
                CentralProcessor processor = SystemInfoFactory.create().getHardware().getProcessor();
                cpuInfo = String.format(Locale.ROOT, "%dx %s", Integer.valueOf(processor.getLogicalProcessorCount()), processor.getProcessorIdentifier().getName()).replaceAll("\\s+", " ");
            } catch (Throwable th) {
            }
        }
        return cpuInfo;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        DeviceInfo deviceInfo = RenderSystem.getDevice().getDeviceInfo();
        Window window = Minecraft.getInstance().getWindow();
        displayer.addFactToGroup(DebugGroups.SYSTEM_SPECS, "Java", fact -> {
            fact.value(System.getProperty("java.version"));
        });
        displayer.addFactToGroup(DebugGroups.SYSTEM_SPECS, "CPU", fact2 -> {
            fact2.value(getCpuInfo());
        });
        displayer.addFactToGroup(DebugGroups.SYSTEM_SPECS, "Display", fact3 -> {
            fact3.value(window.getWidth()).text("x").value(window.getHeight()).text(" (").value(deviceInfo.vendorName()).text(")");
        });
        displayer.addFactToGroup(DebugGroups.SYSTEM_SPECS, "Window", fact4 -> {
            fact4.value(window.getScreenWidth()).text("x").value(window.getScreenHeight()).text(" (").formattedValue("%.2f", Float.valueOf(window.getPixelDensity())).text("x pixel density)");
        });
        if (Util.getPlatform() == Util.OS.WINDOWS) {
            displayer.addFactToGroup(DebugGroups.SYSTEM_SPECS, "DXGI", fact5 -> {
                fact5.value(Minecraft.getInstance().windowSurface().isDXGI() ? "On" : "Off");
            });
        }
        displayer.addToGroup(DebugGroups.SYSTEM_SPECS, List.of(String.format(Locale.ROOT, "%s%s", deviceInfo.name(), typeName(deviceInfo.type())), String.format(Locale.ROOT, "%s %s", deviceInfo.backendName(), firstLine(deviceInfo.driverInfo()))));
    }

    private String firstLine(final String value) {
        return (String) value.lines().findFirst().orElse(value);
    }

    private String typeName(final DeviceType type) {
        switch (type) {
            case OTHER:
                return LocalTime.ROOT_LOCALE;
            case INTEGRATED:
                return " (iGPU)";
            case DISCRETE:
                return " (dGPU)";
            case VIRTUAL:
                return " (vGPU)";
            case CPU:
                return " (software)";
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
