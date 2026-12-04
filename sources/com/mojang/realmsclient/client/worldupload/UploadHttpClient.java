package com.mojang.realmsclient.client.worldupload;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/UploadHttpClient.class */
interface UploadHttpClient extends AutoCloseable {
    <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request, HttpResponse.BodyHandler<T> handler);

    @Override // java.lang.AutoCloseable
    void close();

    static UploadHttpClient create(final Proxy proxy) {
        Duration connectTimeout = Duration.ofSeconds(15L);
        if (proxy != null && proxy.type() == Proxy.Type.SOCKS) {
            return new SocksUploadHttpClient(proxy, connectTimeout);
        }
        HttpClient.Builder builder = HttpClient.newBuilder().executor(Util.nonCriticalIoPool()).connectTimeout(connectTimeout).followRedirects(HttpClient.Redirect.NEVER);
        if (proxy != null) {
            builder.proxy(ProxySelector.of(proxy.type() == Proxy.Type.HTTP ? (InetSocketAddress) proxy.address() : null));
        }
        final HttpClient client = builder.build();
        return new UploadHttpClient() { // from class: com.mojang.realmsclient.client.worldupload.UploadHttpClient.1
            @Override // com.mojang.realmsclient.client.worldupload.UploadHttpClient
            public <T> CompletableFuture<HttpResponse<T>> sendAsync(final HttpRequest request, final HttpResponse.BodyHandler<T> handler) {
                return client.sendAsync(request, handler);
            }

            @Override // com.mojang.realmsclient.client.worldupload.UploadHttpClient, java.lang.AutoCloseable
            public void close() {
                client.close();
            }
        };
    }
}
