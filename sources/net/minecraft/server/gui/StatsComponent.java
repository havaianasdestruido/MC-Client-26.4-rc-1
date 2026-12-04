package net.minecraft.server.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.Timer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.TimeUtil;

/* loaded from: client (1).jar:net/minecraft/server/gui/StatsComponent.class */
public class StatsComponent extends JComponent {
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.000", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private int vp;
    private final MinecraftServer server;
    private final Timer timer;
    private final int[] values = new int[256];
    private final String[] msgs = new String[11];

    public StatsComponent(final MinecraftServer server) {
        this.server = server;
        setPreferredSize(new Dimension(456, 246));
        setMinimumSize(new Dimension(456, 246));
        setMaximumSize(new Dimension(456, 246));
        this.timer = new Timer(500, event -> {
            tick();
        });
        this.timer.start();
        setBackground(Color.BLACK);
    }

    private void tick() {
        long usedRam = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        String[] strArr = this.msgs;
        long freeMemory = (Runtime.getRuntime().freeMemory() * 100) / Runtime.getRuntime().maxMemory();
        strArr[0] = "Memory use: " + ((usedRam / 1024) / 1024) + " mb (" + strArr + "% free)";
        this.msgs[1] = "Avg tick: " + DECIMAL_FORMAT.format(this.server.getAverageTickTimeNanos() / TimeUtil.NANOSECONDS_PER_MILLISECOND) + " ms";
        int[] iArr = this.values;
        int i = this.vp;
        this.vp = i + 1;
        iArr[i & 255] = (int) ((usedRam * 100) / Runtime.getRuntime().maxMemory());
        repaint();
    }

    public void paint(final Graphics g) {
        g.setColor(new Color(16777215));
        g.fillRect(0, 0, 456, 246);
        for (int x = 0; x < 256; x++) {
            int v = this.values[(x + this.vp) & 255];
            g.setColor(new Color((v + 28) << 16));
            g.fillRect(x, 100 - v, 1, v);
        }
        g.setColor(Color.BLACK);
        for (int i = 0; i < this.msgs.length; i++) {
            String msg = this.msgs[i];
            if (msg != null) {
                g.drawString(msg, 32, 116 + (i * 16));
            }
        }
    }

    public void close() {
        this.timer.stop();
    }
}
