package net.minecraft.client.server;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.DefaultUncaughtExceptionHandler;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/server/LanServerDetection.class */
public class LanServerDetection {
    private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogUtils.getLogger();

    /* loaded from: client (1).jar:net/minecraft/client/server/LanServerDetection$LanServerList.class */
    public static class LanServerList {
        private final List<LanServer> servers = new ArrayList();
        private boolean isDirty;

        public synchronized List<LanServer> takeDirtyServers() {
            if (this.isDirty) {
                List<LanServer> newServers = List.copyOf(this.servers);
                this.isDirty = false;
                return newServers;
            }
            return null;
        }

        public synchronized void addServer(final String pingData, final InetAddress socketAddress) {
            String motd = LanServerPinger.parseMotd(pingData);
            String address = LanServerPinger.parseAddress(pingData);
            if (address == null) {
                return;
            }
            String address2 = socketAddress.getHostAddress() + ":" + address;
            boolean found = false;
            Iterator<LanServer> it = this.servers.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                LanServer server = it.next();
                if (server.getAddress().equals(address2)) {
                    server.updatePingTime();
                    found = true;
                    break;
                }
            }
            if (!found) {
                this.servers.add(new LanServer(motd, address2));
                this.isDirty = true;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/server/LanServerDetection$LanServerDetector.class */
    public static class LanServerDetector extends Thread {
        private final LanServerList serverList;
        private final InetAddress pingGroup;
        private final MulticastSocket socket;

        public LanServerDetector(final LanServerList serverList) throws IOException {
            super("LanServerDetector #" + LanServerDetection.UNIQUE_THREAD_ID.incrementAndGet());
            this.serverList = serverList;
            setDaemon(true);
            setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LanServerDetection.LOGGER));
            this.socket = new MulticastSocket((int) LanServerPinger.PING_PORT);
            this.pingGroup = InetAddress.getByName(LanServerPinger.MULTICAST_GROUP);
            this.socket.setSoTimeout(5000);
            this.socket.joinGroup(this.pingGroup);
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            byte[] buf = new byte[1024];
            while (!isInterrupted()) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                try {
                    this.socket.receive(packet);
                    String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), StandardCharsets.UTF_8);
                    LanServerDetection.LOGGER.debug("{}: {}", packet.getAddress(), received);
                    this.serverList.addServer(received, packet.getAddress());
                } catch (SocketTimeoutException e) {
                } catch (IOException e2) {
                    LanServerDetection.LOGGER.error("Couldn't ping server", e2);
                }
            }
            try {
                this.socket.leaveGroup(this.pingGroup);
            } catch (IOException e3) {
            }
            this.socket.close();
        }
    }
}
