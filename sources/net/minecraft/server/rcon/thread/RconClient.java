package net.minecraft.server.rcon.thread;

import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.rcon.PktUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/rcon/thread/RconClient.class */
public class RconClient extends GenericThread {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SERVERDATA_AUTH = 3;
    private static final int SERVERDATA_EXECCOMMAND = 2;
    private static final int SERVERDATA_RESPONSE_VALUE = 0;
    private static final int SERVERDATA_AUTH_RESPONSE = 2;
    private static final int SERVERDATA_AUTH_FAILURE = -1;
    private boolean authed;
    private final Socket client;
    private final byte[] buf;
    private final String rconPassword;
    private final ServerInterface serverInterface;

    public RconClient(final ServerInterface serverInterface, final String rconPassword, final Socket socket) {
        super("RCON Client " + String.valueOf(socket.getInetAddress()));
        this.buf = new byte[PktUtils.MAX_PACKET_SIZE];
        this.serverInterface = serverInterface;
        this.client = socket;
        try {
            this.client.setSoTimeout(0);
        } catch (Exception e) {
            this.running = false;
        }
        this.rconPassword = rconPassword;
    }

    @Override // java.lang.Runnable
    public void run() {
        while (this.running) {
            try {
                try {
                    BufferedInputStream inputStream = new BufferedInputStream(this.client.getInputStream());
                    int read = inputStream.read(this.buf, 0, PktUtils.MAX_PACKET_SIZE);
                    if (10 <= read) {
                        int pktsize = PktUtils.intFromByteArray(this.buf, 0, read);
                        if (pktsize == read - 4) {
                            int offset = 0 + 4;
                            int requestid = PktUtils.intFromByteArray(this.buf, offset, read);
                            int offset2 = offset + 4;
                            int cmd = PktUtils.intFromByteArray(this.buf, offset2);
                            int offset3 = offset2 + 4;
                            switch (cmd) {
                                case 2:
                                    if (!this.authed) {
                                        sendAuthFailure();
                                        break;
                                    } else {
                                        String command = PktUtils.stringFromByteArray(this.buf, offset3, read);
                                        try {
                                            sendCmdResponse(requestid, this.serverInterface.runCommand(command));
                                        } catch (Exception e) {
                                            sendCmdResponse(requestid, "Error executing: " + command + " (" + e.getMessage() + ")");
                                        }
                                        break;
                                    }
                                case 3:
                                    String password = PktUtils.stringFromByteArray(this.buf, offset3, read);
                                    int length = offset3 + password.length();
                                    if (password.isEmpty() || !password.equals(this.rconPassword)) {
                                        this.authed = false;
                                        sendAuthFailure();
                                    } else {
                                        this.authed = true;
                                        send(requestid, 2, LocalTime.ROOT_LOCALE);
                                    }
                                    break;
                                default:
                                    sendCmdResponse(requestid, String.format(Locale.ROOT, "Unknown request %s", Integer.toHexString(cmd)));
                                    break;
                            }
                        } else {
                            closeSocket();
                            LOGGER.info("Thread {} shutting down", this.name);
                            this.running = false;
                            return;
                        }
                    } else {
                        closeSocket();
                        LOGGER.info("Thread {} shutting down", this.name);
                        this.running = false;
                        return;
                    }
                } catch (IOException e2) {
                    closeSocket();
                    LOGGER.info("Thread {} shutting down", this.name);
                    this.running = false;
                    return;
                } catch (Exception e3) {
                    LOGGER.error("Exception whilst parsing RCON input", e3);
                    closeSocket();
                    LOGGER.info("Thread {} shutting down", this.name);
                    this.running = false;
                    return;
                }
            } catch (Throwable th) {
                closeSocket();
                LOGGER.info("Thread {} shutting down", this.name);
                this.running = false;
                throw th;
            }
        }
        closeSocket();
        LOGGER.info("Thread {} shutting down", this.name);
        this.running = false;
    }

    private void send(final int requestid, final int cmd, final String str) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(1248);
        DataOutputStream dataOutputStream = new DataOutputStream(outputStream);
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        dataOutputStream.writeInt(Integer.reverseBytes(bytes.length + 10));
        dataOutputStream.writeInt(Integer.reverseBytes(requestid));
        dataOutputStream.writeInt(Integer.reverseBytes(cmd));
        dataOutputStream.write(bytes);
        dataOutputStream.write(0);
        dataOutputStream.write(0);
        this.client.getOutputStream().write(outputStream.toByteArray());
    }

    private void sendAuthFailure() throws IOException {
        send(-1, 2, LocalTime.ROOT_LOCALE);
    }

    private void sendCmdResponse(final int requestid, String response) throws IOException {
        int len = response.length();
        do {
            int dataLen = 4096 <= len ? 4096 : len;
            send(requestid, 0, response.substring(0, dataLen));
            response = response.substring(dataLen);
            len = response.length();
        } while (0 != len);
    }

    @Override // net.minecraft.server.rcon.thread.GenericThread
    public void stop() {
        this.running = false;
        closeSocket();
        super.stop();
    }

    private void closeSocket() {
        try {
            this.client.close();
        } catch (IOException e) {
            LOGGER.warn("Failed to close socket", e);
        }
    }
}
