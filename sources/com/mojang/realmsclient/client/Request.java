package com.mojang.realmsclient.client;

import com.mojang.realmsclient.client.Request;
import com.mojang.realmsclient.exception.RealmsHttpException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.TracingExecutor;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/Request.class */
public abstract class Request<T extends Request<T>> {
    protected HttpURLConnection connection;
    private boolean connected;
    private final AtomicBoolean cancelled = new AtomicBoolean();
    protected String url;
    private static final int DEFAULT_READ_TIMEOUT = 60000;
    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
    private static final String NETWORK_PROTOCOL_KEY = "X-NetworkProtocolVersion";
    private static final String CLIENT_REF_KEY = "Client-Ref";
    private static final String IS_SNAPSHOT_KEY = "Is-Prerelease";
    private static final String COOKIE_KEY = "Cookie";

    protected abstract T doConnect();

    public Request(final String url, final int connectTimeout, final int readTimeout) {
        try {
            this.url = url;
            Proxy proxy = RealmsClientConfig.getProxy();
            if (proxy != null) {
                this.connection = (HttpURLConnection) new URL(url).openConnection(proxy);
            } else {
                this.connection = (HttpURLConnection) new URL(url).openConnection();
            }
            this.connection.setConnectTimeout(connectTimeout);
            this.connection.setReadTimeout(readTimeout);
        } catch (MalformedURLException e) {
            throw new RealmsHttpException(e.getMessage(), e);
        } catch (IOException e2) {
            throw new RealmsHttpException(e2.getMessage(), e2);
        }
    }

    public void cookie(final String key, final String value) {
        cookie(this.connection, key, value);
    }

    public static void cookie(final HttpURLConnection connection, final String key, final String value) {
        String cookie = connection.getRequestProperty(COOKIE_KEY);
        if (cookie == null) {
            connection.setRequestProperty(COOKIE_KEY, key + "=" + value);
        } else {
            connection.setRequestProperty(COOKIE_KEY, cookie + ";" + key + "=" + value);
        }
    }

    public void addVersionHeaders(final String id, final int networkProtocol, final boolean isSnapshot) {
        this.connection.addRequestProperty(CLIENT_REF_KEY, id);
        this.connection.addRequestProperty(NETWORK_PROTOCOL_KEY, String.valueOf(networkProtocol));
        this.connection.addRequestProperty(IS_SNAPSHOT_KEY, String.valueOf(isSnapshot));
    }

    public int getRetryAfterHeader() {
        return getRetryAfterHeader(this.connection);
    }

    public static int getRetryAfterHeader(final HttpURLConnection connection) {
        String pauseTime = connection.getHeaderField("Retry-After");
        try {
            return Integer.valueOf(pauseTime).intValue();
        } catch (Exception e) {
            return 5;
        }
    }

    public int responseCode() {
        try {
            connect();
            return this.connection.getResponseCode();
        } catch (Exception e) {
            throw new RealmsHttpException(e.getMessage(), e);
        }
    }

    public String text() {
        String result;
        try {
            connect();
            if (responseCode() >= 400) {
                result = read(this.connection.getErrorStream());
            } else {
                result = read(this.connection.getInputStream());
            }
            dispose();
            return result;
        } catch (IOException e) {
            throw new RealmsHttpException(e.getMessage(), e);
        }
    }

    private String read(final InputStream in) throws IOException {
        if (in == null) {
            return LocalTime.ROOT_LOCALE;
        }
        InputStreamReader streamReader = new InputStreamReader(in, StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder();
        int read = streamReader.read();
        while (true) {
            int x = read;
            if (x != -1) {
                sb.append((char) x);
                read = streamReader.read();
            } else {
                return sb.toString();
            }
        }
    }

    private void dispose() {
        InputStream errorStream;
        HttpURLConnection httpURLConnection;
        byte[] bytes = new byte[1024];
        try {
            try {
                InputStream in = this.connection.getInputStream();
                while (in.read(bytes) > 0) {
                }
                in.close();
                if (this.connection != null) {
                    this.connection.disconnect();
                }
            } finally {
                if (this.connection != null) {
                    this.connection.disconnect();
                }
            }
        } catch (Exception e) {
            try {
                errorStream = this.connection.getErrorStream();
            } catch (IOException e2) {
            }
            if (errorStream == null) {
                if (httpURLConnection != null) {
                    return;
                }
                return;
            }
            while (errorStream.read(bytes) > 0) {
            }
            errorStream.close();
            if (this.connection != null) {
                this.connection.disconnect();
            }
        }
    }

    protected T connect() {
        checkCancelled();
        if (this.connected) {
            return this;
        }
        T t = doConnect();
        checkCancelled();
        this.connected = true;
        return t;
    }

    public static Request<?> get(final String url) {
        return new Get(url, 5000, DEFAULT_READ_TIMEOUT);
    }

    public static Request<?> get(final String url, final int connectTimeoutMillis, final int readTimeoutMillis) {
        return new Get(url, connectTimeoutMillis, readTimeoutMillis);
    }

    public static Request<?> post(final String uri, final String content) {
        return new Post(uri, content, 5000, DEFAULT_READ_TIMEOUT);
    }

    public static Request<?> post(final String uri, final String content, final int connectTimeoutMillis, final int readTimeoutMillis) {
        return new Post(uri, content, connectTimeoutMillis, readTimeoutMillis);
    }

    public static Request<?> delete(final String url) {
        return new Delete(url, 5000, DEFAULT_READ_TIMEOUT);
    }

    public static Request<?> put(final String url, final String content) {
        return new Put(url, content, 5000, DEFAULT_READ_TIMEOUT);
    }

    public static Request<?> put(final String url, final String content, final int connectTimeoutMillis, final int readTimeoutMillis) {
        return new Put(url, content, connectTimeoutMillis, readTimeoutMillis);
    }

    public void cancel() {
        if (this.cancelled.compareAndSet(false, true)) {
            TracingExecutor nonCriticalIoPool = Util.nonCriticalIoPool();
            HttpURLConnection httpURLConnection = this.connection;
            Objects.requireNonNull(httpURLConnection);
            nonCriticalIoPool.execute(this::disconnect);
        }
    }

    private void checkCancelled() {
        if (this.cancelled.get()) {
            this.connection.disconnect();
            throw new RealmsHttpException("Request canceled", new IOException("Request canceled"));
        }
    }

    public String getHeader(final String header) {
        return getHeader(this.connection, header);
    }

    public static String getHeader(final HttpURLConnection connection, final String header) {
        try {
            return connection.getHeaderField(header);
        } catch (Exception e) {
            return LocalTime.ROOT_LOCALE;
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/Request$Delete.class */
    public static class Delete extends Request<Delete> {
        public Delete(final String uri, final int connectTimeout, final int readTimeout) {
            super(uri, connectTimeout, readTimeout);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.mojang.realmsclient.client.Request
        public Delete doConnect() {
            try {
                this.connection.setDoOutput(true);
                this.connection.setRequestMethod("DELETE");
                this.connection.connect();
                return this;
            } catch (Exception e) {
                throw new RealmsHttpException(e.getMessage(), e);
            }
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/Request$Get.class */
    public static class Get extends Request<Get> {
        public Get(final String uri, final int connectTimeout, final int readTimeout) {
            super(uri, connectTimeout, readTimeout);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.mojang.realmsclient.client.Request
        public Get doConnect() {
            try {
                this.connection.setDoInput(true);
                this.connection.setDoOutput(true);
                this.connection.setUseCaches(false);
                this.connection.setRequestMethod("GET");
                return this;
            } catch (Exception e) {
                throw new RealmsHttpException(e.getMessage(), e);
            }
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/Request$Put.class */
    public static class Put extends Request<Put> {
        private final String content;

        public Put(final String uri, final String content, final int connectTimeout, final int readTimeout) {
            super(uri, connectTimeout, readTimeout);
            this.content = content;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.mojang.realmsclient.client.Request
        public Put doConnect() {
            try {
                if (this.content != null) {
                    this.connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                }
                this.connection.setDoOutput(true);
                this.connection.setDoInput(true);
                this.connection.setRequestMethod("PUT");
                OutputStream out = this.connection.getOutputStream();
                OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
                writer.write(this.content);
                writer.close();
                out.flush();
                return this;
            } catch (Exception e) {
                throw new RealmsHttpException(e.getMessage(), e);
            }
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/Request$Post.class */
    public static class Post extends Request<Post> {
        private final String content;

        public Post(final String uri, final String content, final int connectTimeout, final int readTimeout) {
            super(uri, connectTimeout, readTimeout);
            this.content = content;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.mojang.realmsclient.client.Request
        public Post doConnect() {
            try {
                if (this.content != null) {
                    this.connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                }
                this.connection.setDoInput(true);
                this.connection.setDoOutput(true);
                this.connection.setUseCaches(false);
                this.connection.setRequestMethod("POST");
                OutputStream out = this.connection.getOutputStream();
                OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
                writer.write(this.content);
                writer.close();
                out.flush();
                return this;
            } catch (Exception e) {
                throw new RealmsHttpException(e.getMessage(), e);
            }
        }
    }
}
