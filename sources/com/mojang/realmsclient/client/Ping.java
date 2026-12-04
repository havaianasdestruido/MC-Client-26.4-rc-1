package com.mojang.realmsclient.client;

import com.mojang.realmsclient.dto.RegionPingResult;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.Util;
import org.apache.commons.io.IOUtils;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/Ping.class */
public class Ping {
    public static List<RegionPingResult> ping(final Region... regions) {
        for (Region region : regions) {
            ping(region.endpoint);
        }
        List<RegionPingResult> results = new ArrayList<>();
        for (Region region2 : regions) {
            results.add(new RegionPingResult(region2.name, ping(region2.endpoint)));
        }
        results.sort(Comparator.comparingInt((v0) -> {
            return v0.ping();
        }));
        return results;
    }

    private static int ping(final String host) {
        long sum = 0;
        Socket socket = null;
        for (int i = 0; i < 5; i++) {
            try {
                try {
                    SocketAddress sockAddr = new InetSocketAddress(host, 80);
                    socket = new Socket();
                    long t1 = now();
                    socket.connect(sockAddr, 700);
                    sum += now() - t1;
                    IOUtils.closeQuietly(socket);
                } catch (Exception e) {
                    sum += 700;
                    IOUtils.closeQuietly(socket);
                }
            } catch (Throwable th) {
                IOUtils.closeQuietly(socket);
                throw th;
            }
        }
        return (int) (sum / 5.0d);
    }

    private static long now() {
        return Util.getMillis();
    }

    public static List<RegionPingResult> pingAllRegions() {
        return ping(Region.values());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/client/Ping$Region.class */
    public enum Region {
        US_EAST_1("us-east-1", "ec2.us-east-1.amazonaws.com"),
        US_WEST_2("us-west-2", "ec2.us-west-2.amazonaws.com"),
        US_WEST_1("us-west-1", "ec2.us-west-1.amazonaws.com"),
        EU_WEST_1("eu-west-1", "ec2.eu-west-1.amazonaws.com"),
        AP_SOUTHEAST_1("ap-southeast-1", "ec2.ap-southeast-1.amazonaws.com"),
        AP_SOUTHEAST_2("ap-southeast-2", "ec2.ap-southeast-2.amazonaws.com"),
        AP_NORTHEAST_1("ap-northeast-1", "ec2.ap-northeast-1.amazonaws.com"),
        SA_EAST_1("sa-east-1", "ec2.sa-east-1.amazonaws.com");
        
        private final String name;
        private final String endpoint;

        Region(final String name, final String endpoint) {
            this.name = name;
            this.endpoint = endpoint;
        }
    }
}
