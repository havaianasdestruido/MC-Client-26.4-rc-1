package net.minecraft.client.gui.components.debug;

import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.renderpearl.api.device.GpuSurface;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.runtime.SwitchBootstraps;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryFps.class */
public class DebugEntryFps implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        int framerateLimit = minecraft.getFramerateLimitTracker().getFramerateLimit();
        Optional<GpuSurface.Configuration> surfaceConfiguration = minecraft.windowSurface().currentConfiguration();
        VideoMode activeMode = minecraft.getWindow().getActiveVideoMode();
        Locale locale = Locale.ROOT;
        Object[] objArr = new Object[4];
        objArr[0] = Integer.valueOf(minecraft.getFps());
        objArr[1] = framerateLimit == 260 ? "inf" : Integer.valueOf(framerateLimit);
        objArr[2] = presentModeName((GpuSurface.PresentMode) surfaceConfiguration.map((v0) -> {
            return v0.presentMode();
        }).orElse(null));
        objArr[3] = activeMode == null ? "0" : activeMode.refreshRateLabel();
        displayer.addPriorityLine(String.format(locale, "%d fps T: %s%s @%sHz", objArr));
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }

    private static String presentModeName(final GpuSurface.PresentMode mode) {
        switch ((int) SwitchBootstraps.enumSwitch(MethodHandles.lookup(), "enumSwitch", MethodType.methodType(Integer.TYPE, GpuSurface.PresentMode.class, Integer.TYPE), "IMMEDIATE", "MAILBOX", "FIFO", "FIFO_RELAXED").dynamicInvoker().invoke(mode, 0) /* invoke-custom */) {
            case -1:
                return LocalTime.ROOT_LOCALE;
            case 0:
                return " (immediate)";
            case 1:
                return " (mailbox)";
            case 2:
                return " (fifo)";
            case 3:
                return " (fifo relaxed)";
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
