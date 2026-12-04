package com.mojang.realmsclient.client;

import java.net.Proxy;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/RealmsClientConfig.class */
public class RealmsClientConfig {
    private static Proxy proxy;

    public static Proxy getProxy() {
        return proxy;
    }

    public static void setProxy(final Proxy proxy2) {
        if (proxy == null) {
            proxy = proxy2;
        }
    }
}
