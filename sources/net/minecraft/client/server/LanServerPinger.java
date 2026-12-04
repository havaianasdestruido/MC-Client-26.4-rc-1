package net.minecraft.client.server;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.DefaultUncaughtExceptionHandler;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/server/LanServerPinger.class */
public class LanServerPinger extends Thread {
    private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String MULTICAST_GROUP = "224.0.2.60";
    public static final int PING_PORT = 4445;
    private static final long PING_INTERVAL = 1500;
    private final String motd;
    private final DatagramSocket socket;
    private boolean isRunning;
    private final String serverAddress;

    public LanServerPinger(final String motd, final String serverAddress) throws IOException {
        super("LanServerPinger #" + UNIQUE_THREAD_ID.incrementAndGet());
        this.isRunning = true;
        this.motd = motd;
        this.serverAddress = serverAddress;
        setDaemon(true);
        setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
        this.socket = new DatagramSocket();
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        String pingString = createPingString(this.motd, this.serverAddress);
        byte[] ping = pingString.getBytes(StandardCharsets.UTF_8);
        while (!isInterrupted() && this.isRunning) {
            try {
                InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
                DatagramPacket packet = new DatagramPacket(ping, ping.length, group, (int) PING_PORT);
                this.socket.send(packet);
                try {
                    sleep(PING_INTERVAL);
                } catch (InterruptedException e) {
                }
            } catch (IOException e2) {
                LOGGER.warn("LanServerPinger failed to run", e2);
                return;
            }
        }
    }

    @Override // java.lang.Thread
    public void interrupt() {
        super.interrupt();
        this.isRunning = false;
    }

    public static String createPingString(final String motd, final String address) {
        return "[MOTD]" + motd + "[/MOTD][AD]" + address + "[/AD]";
    }

    public static String parseMotd(final String pingString) {
        int endIndex;
        int startIndex = pingString.indexOf("[MOTD]");
        if (startIndex < 0 || (endIndex = pingString.indexOf("[/MOTD]", startIndex + "[MOTD]".length())) < startIndex) {
            return "missing no";
        }
        return pingString.substring(startIndex + "[MOTD]".length(), endIndex);
    }

    public static String parseAddress(final String pingString) {
        int startIndex;
        int endIndex;
        int endMotdIndex = pingString.indexOf("[/MOTD]");
        if (endMotdIndex < 0) {
            return null;
        }
        int secondEndMotdIndex = pingString.indexOf("[/MOTD]", endMotdIndex + "[/MOTD]".length());
        if (secondEndMotdIndex >= 0 || (startIndex = pingString.indexOf("[AD]", endMotdIndex + "[/MOTD]".length())) < 0 || (endIndex = pingString.indexOf("[/AD]", startIndex + "[AD]".length())) < startIndex) {
            return null;
        }
        return pingString.substring(startIndex + "[AD]".length(), endIndex);
    }
}
