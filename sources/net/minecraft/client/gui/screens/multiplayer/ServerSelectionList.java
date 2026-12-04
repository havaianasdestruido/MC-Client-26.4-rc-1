package net.minecraft.client.gui.screens.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.minecraft.ChatFormatting;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.SelectableEntry;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.server.LanServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/multiplayer/ServerSelectionList.class */
public class ServerSelectionList extends ObjectSelectionList<Entry> {
    private static final Identifier INCOMPATIBLE_SPRITE = Identifier.withDefaultNamespace("server_list/incompatible");
    private static final Identifier UNREACHABLE_SPRITE = Identifier.withDefaultNamespace("server_list/unreachable");
    private static final Identifier PING_1_SPRITE = Identifier.withDefaultNamespace("server_list/ping_1");
    private static final Identifier PING_2_SPRITE = Identifier.withDefaultNamespace("server_list/ping_2");
    private static final Identifier PING_3_SPRITE = Identifier.withDefaultNamespace("server_list/ping_3");
    private static final Identifier PING_4_SPRITE = Identifier.withDefaultNamespace("server_list/ping_4");
    private static final Identifier PING_5_SPRITE = Identifier.withDefaultNamespace("server_list/ping_5");
    private static final Identifier PINGING_1_SPRITE = Identifier.withDefaultNamespace("server_list/pinging_1");
    private static final Identifier PINGING_2_SPRITE = Identifier.withDefaultNamespace("server_list/pinging_2");
    private static final Identifier PINGING_3_SPRITE = Identifier.withDefaultNamespace("server_list/pinging_3");
    private static final Identifier PINGING_4_SPRITE = Identifier.withDefaultNamespace("server_list/pinging_4");
    private static final Identifier PINGING_5_SPRITE = Identifier.withDefaultNamespace("server_list/pinging_5");
    private static final Identifier JOIN_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("server_list/join_highlighted");
    private static final Identifier JOIN_SPRITE = Identifier.withDefaultNamespace("server_list/join");
    private static final Identifier MOVE_UP_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("server_list/move_up_highlighted");
    private static final Identifier MOVE_UP_SPRITE = Identifier.withDefaultNamespace("server_list/move_up");
    private static final Identifier MOVE_DOWN_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("server_list/move_down_highlighted");
    private static final Identifier MOVE_DOWN_SPRITE = Identifier.withDefaultNamespace("server_list/move_down");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ThreadPoolExecutor THREAD_POOL = new ScheduledThreadPoolExecutor(5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER)).build());
    private static final Component SCANNING_LABEL = Component.translatable("lanServer.scanning");
    private static final Component CANT_RESOLVE_TEXT = Component.translatable("multiplayer.status.cannot_resolve").withColor(CommonColors.RED);
    private static final Component CANT_CONNECT_TEXT = Component.translatable("multiplayer.status.cannot_connect").withColor(CommonColors.RED);
    private static final Component INCOMPATIBLE_STATUS = Component.translatable("multiplayer.status.incompatible");
    private static final Component NO_CONNECTION_STATUS = Component.translatable("multiplayer.status.no_connection");
    private static final Component PINGING_STATUS = Component.translatable("multiplayer.status.pinging");
    private static final Component ONLINE_STATUS = Component.translatable("multiplayer.status.online");
    private final JoinMultiplayerScreen screen;
    private final List<OnlineServerEntry> onlineServers;
    private final Entry lanHeader;
    private final List<NetworkServerEntry> networkServers;

    public ServerSelectionList(final JoinMultiplayerScreen screen, final Minecraft minecraft, final int width, final int height, final int y, final int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
        this.onlineServers = new ArrayList();
        this.lanHeader = new LANHeader();
        this.networkServers = new ArrayList();
        this.screen = screen;
    }

    private void refreshEntries() {
        Entry previouslySelected = (Entry) getSelected();
        ArrayList<Entry> arrayList = new ArrayList(this.onlineServers);
        arrayList.add(this.lanHeader);
        arrayList.addAll(this.networkServers);
        replaceEntries(arrayList);
        if (previouslySelected != null) {
            for (Entry entry : arrayList) {
                if (entry.matches(previouslySelected)) {
                    setSelected(entry);
                    return;
                }
            }
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public void setSelected(final Entry selected) {
        super.setSelected((ServerSelectionList) selected);
        this.screen.onSelectedChange();
    }

    public void updateOnlineServers(final ServerList servers) {
        this.onlineServers.forEach((v0) -> {
            v0.close();
        });
        this.onlineServers.clear();
        for (int i = 0; i < servers.size(); i++) {
            this.onlineServers.add(new OnlineServerEntry(this, this.screen, servers.get(i)));
        }
        refreshEntries();
    }

    public void updateNetworkServers(final List<LanServer> servers) {
        int newServerCount = servers.size() - this.networkServers.size();
        this.networkServers.clear();
        for (LanServer server : servers) {
            this.networkServers.add(new NetworkServerEntry(this.screen, server));
        }
        refreshEntries();
        for (int i = this.networkServers.size() - newServerCount; i < this.networkServers.size(); i++) {
            NetworkServerEntry newServer = this.networkServers.get(i);
            int entryIndex = (i - this.networkServers.size()) + children().size();
            int rowTop = getRowTop(entryIndex);
            int rowBottom = getRowBottom(entryIndex);
            if (rowBottom >= getY() && rowTop <= getBottom()) {
                this.minecraft.getNarrator().saySystemQueued(Component.translatable("multiplayer.lan.server_found", newServer.getServerNarration()));
            }
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public int getRowWidth() {
        return 305;
    }

    public void added() {
        this.onlineServers.forEach((v0) -> {
            v0.reopen();
        });
    }

    public void pingVisibleServers() {
        for (OnlineServerEntry entry : this.onlineServers) {
            boolean isVisible = entry.getY() + entry.getHeight() >= getY() && entry.getY() <= getBottom();
            if (isVisible) {
                entry.pingIfNeeded();
            }
        }
    }

    public void removed() {
        this.onlineServers.forEach((v0) -> {
            v0.close();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/multiplayer/ServerSelectionList$Entry.class */
    public static abstract class Entry extends ObjectSelectionList.Entry<Entry> implements AutoCloseable {
        protected abstract boolean matches(final Entry other);

        public abstract void join();

        @Override // java.lang.AutoCloseable
        public void close() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/multiplayer/ServerSelectionList$LANHeader.class */
    public static class LANHeader extends Entry {
        private final Minecraft minecraft = Minecraft.getInstance();
        private final LoadingDotsWidget loadingDotsWidget = new LoadingDotsWidget(this.minecraft.font, ServerSelectionList.SCANNING_LABEL);

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.loadingDotsWidget.setPosition(getContentXMiddle() - (this.minecraft.font.width(ServerSelectionList.SCANNING_LABEL) / 2), getContentY());
            this.loadingDotsWidget.extractRenderState(graphics);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return ServerSelectionList.SCANNING_LABEL;
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry
        protected boolean matches(final Entry other) {
            return other instanceof LANHeader;
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry
        public void join() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/multiplayer/ServerSelectionList$NetworkServerEntry.class */
    public static class NetworkServerEntry extends Entry {
        private static final int ICON_WIDTH = 32;
        private static final Component LAN_SERVER_HEADER = Component.translatable("lanServer.title");
        private static final Component HIDDEN_ADDRESS_TEXT = Component.translatable("selectServer.hiddenAddress");
        private final JoinMultiplayerScreen screen;
        protected final Minecraft minecraft = Minecraft.getInstance();
        protected final LanServer serverData;

        protected NetworkServerEntry(final JoinMultiplayerScreen screen, final LanServer serverData) {
            this.screen = screen;
            this.serverData = serverData;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            graphics.text(this.minecraft.font, LAN_SERVER_HEADER, getContentX() + 32 + 3, getContentY() + 1, -1);
            graphics.text(this.minecraft.font, this.serverData.getMotd(), getContentX() + 32 + 3, getContentY() + 12, CommonColors.GRAY);
            if (this.minecraft.options.hideServerAddress) {
                graphics.text(this.minecraft.font, HIDDEN_ADDRESS_TEXT, getContentX() + 32 + 3, getContentY() + 12 + 11, CommonColors.GRAY);
            } else {
                graphics.text(this.minecraft.font, this.serverData.getAddress(), getContentX() + 32 + 3, getContentY() + 12 + 11, CommonColors.GRAY);
            }
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                if (doubleClick) {
                    join();
                    return true;
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (event.isSelection()) {
                join();
                return true;
            }
            return super.keyPressed(event);
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry
        public void join() {
            this.screen.join(new ServerData(this.serverData.getMotd(), this.serverData.getAddress(), ServerData.Type.LAN));
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return Component.translatable("narrator.select", getServerNarration());
        }

        public Component getServerNarration() {
            return Component.empty().append(LAN_SERVER_HEADER).append(CommonComponents.SPACE).append(this.serverData.getMotd());
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry
        protected boolean matches(final Entry other) {
            if (other instanceof NetworkServerEntry) {
                NetworkServerEntry networkServerEntry = (NetworkServerEntry) other;
                if (networkServerEntry.serverData == this.serverData) {
                    return true;
                }
            }
            return false;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/multiplayer/ServerSelectionList$OnlineServerEntry.class */
    public class OnlineServerEntry extends Entry implements SelectableEntry {
        private static final int ICON_SIZE = 32;
        private static final int SPACING = 5;
        private static final int STATUS_ICON_WIDTH = 10;
        private static final int STATUS_ICON_HEIGHT = 8;
        private final JoinMultiplayerScreen screen;
        private final Minecraft minecraft;
        private final ServerData serverData;
        private FaviconTexture icon;
        private byte[] lastIconBytes;
        private List<Component> onlinePlayersTooltip;
        private Identifier statusIcon;
        private Component statusIconTooltip;
        final /* synthetic */ ServerSelectionList this$0;

        protected OnlineServerEntry(final ServerSelectionList this$0, final JoinMultiplayerScreen screen, final ServerData serverData) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.screen = screen;
            this.serverData = serverData;
            this.minecraft = Minecraft.getInstance();
            this.icon = FaviconTexture.forServer(this.minecraft.getTextureManager(), serverData.ip);
            refreshStatus();
            refreshIcon();
        }

        private void pingIfNeeded() {
            if (this.serverData.state() != ServerData.State.INITIAL) {
                return;
            }
            this.serverData.setState(ServerData.State.PINGING);
            this.serverData.motd = CommonComponents.EMPTY;
            this.serverData.status = CommonComponents.EMPTY;
            ServerSelectionList.THREAD_POOL.submit(() -> {
                try {
                    this.screen.getPinger().pingServer(this.serverData, () -> {
                        this.minecraft.execute(this::onPersistentDataChanged);
                    }, () -> {
                        this.serverData.setState(this.serverData.protocol == SharedConstants.getCurrentVersion().protocolVersion() ? ServerData.State.SUCCESSFUL : ServerData.State.INCOMPATIBLE);
                        this.minecraft.execute(this::refreshStatus);
                    }, EventLoopGroupHolder.remote(this.minecraft.options.useNativeTransport()));
                } catch (UnknownHostException e) {
                    this.serverData.setState(ServerData.State.UNREACHABLE);
                    this.serverData.motd = ServerSelectionList.CANT_RESOLVE_TEXT;
                    this.minecraft.execute(this::refreshStatus);
                } catch (Exception e2) {
                    this.serverData.setState(ServerData.State.UNREACHABLE);
                    this.serverData.motd = ServerSelectionList.CANT_CONNECT_TEXT;
                    this.minecraft.execute(this::refreshStatus);
                }
            });
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            Identifier identifier;
            graphics.text(this.minecraft.font, this.serverData.name, getContentX() + 32 + 3, getContentY() + 1, -1);
            if (this.serverData.motd != null) {
                List<FormattedCharSequence> lines = this.minecraft.font.split(this.serverData.motd, (getContentWidth() - 32) - 2);
                for (int i = 0; i < Math.min(lines.size(), 2); i++) {
                    Objects.requireNonNull(this.minecraft.font);
                    graphics.text(this.minecraft.font, lines.get(i), getContentX() + 32 + 3, getContentY() + 12 + (9 * i), CommonColors.GRAY);
                }
            }
            extractIcon(graphics, getContentX(), getContentY(), this.icon.textureLocation());
            int index = this.this$0.children().indexOf(this);
            if (this.serverData.state() == ServerData.State.PINGING) {
                int iconIndex = (int) (((Util.getMillis() / 100) + (index * 2)) & 7);
                if (iconIndex > 4) {
                    iconIndex = 8 - iconIndex;
                }
                switch (iconIndex) {
                    case 1:
                        identifier = ServerSelectionList.PINGING_2_SPRITE;
                        break;
                    case 2:
                        identifier = ServerSelectionList.PINGING_3_SPRITE;
                        break;
                    case 3:
                        identifier = ServerSelectionList.PINGING_4_SPRITE;
                        break;
                    case 4:
                        identifier = ServerSelectionList.PINGING_5_SPRITE;
                        break;
                    default:
                        identifier = ServerSelectionList.PINGING_1_SPRITE;
                        break;
                }
                this.statusIcon = identifier;
            }
            int statusIconX = (getContentRight() - 10) - 5;
            if (this.statusIcon != null) {
                graphics.blitSprite(GuiPipeline.TEXTURED, this.statusIcon, statusIconX, getContentY(), 10, 8);
            }
            Component status = this.serverData.state() == ServerData.State.INCOMPATIBLE ? this.serverData.version.copy().withStyle(ChatFormatting.RED) : this.serverData.status;
            if (status != null) {
                int statusWidth = this.minecraft.font.width(status);
                int statusX = (statusIconX - statusWidth) - 5;
                graphics.text(this.minecraft.font, status, statusX, getContentY() + 1, CommonColors.GRAY);
                if (this.statusIconTooltip != null && graphics.mouseX() >= statusIconX && graphics.mouseX() <= statusIconX + 10 && graphics.mouseY() >= getContentY() && graphics.mouseY() <= getContentY() + 8) {
                    graphics.setTooltipForNextFrame(this.statusIconTooltip, graphics.mouseX(), graphics.mouseY());
                } else if (this.onlinePlayersTooltip != null && graphics.mouseX() >= statusX && graphics.mouseX() <= statusX + statusWidth && graphics.mouseY() >= getContentY()) {
                    int mouseY = graphics.mouseY();
                    Objects.requireNonNull(this.minecraft.font);
                    if (mouseY <= (getContentY() - 1) + 9) {
                        graphics.setTooltipForNextFrame(Lists.transform(this.onlinePlayersTooltip, (v0) -> {
                            return v0.getVisualOrderText();
                        }), graphics.mouseX(), graphics.mouseY());
                    }
                }
            }
            if (hovered) {
                graphics.fill(getContentX(), getContentY(), getContentX() + 32, getContentY() + 32, -1601138544);
                int relX = graphics.mouseX() - getContentX();
                int relY = graphics.mouseY() - getContentY();
                if (mouseOverRightHalf(relX, relY, 32)) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, ServerSelectionList.JOIN_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                    this.this$0.handleCursor(graphics);
                } else {
                    graphics.blitSprite(GuiPipeline.TEXTURED, ServerSelectionList.JOIN_SPRITE, getContentX(), getContentY(), 32, 32);
                }
                if (index > 0) {
                    if (mouseOverTopLeftQuarter(relX, relY, 32)) {
                        graphics.blitSprite(GuiPipeline.TEXTURED, ServerSelectionList.MOVE_UP_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                        this.this$0.handleCursor(graphics);
                    } else {
                        graphics.blitSprite(GuiPipeline.TEXTURED, ServerSelectionList.MOVE_UP_SPRITE, getContentX(), getContentY(), 32, 32);
                    }
                }
                if (index < this.screen.getServers().size() - 1) {
                    if (mouseOverBottomLeftQuarter(relX, relY, 32)) {
                        graphics.blitSprite(GuiPipeline.TEXTURED, ServerSelectionList.MOVE_DOWN_HIGHLIGHTED_SPRITE, getContentX(), getContentY(), 32, 32);
                        this.this$0.handleCursor(graphics);
                        return;
                    }
                    graphics.blitSprite(GuiPipeline.TEXTURED, ServerSelectionList.MOVE_DOWN_SPRITE, getContentX(), getContentY(), 32, 32);
                }
            }
        }

        private void refreshStatus() {
            this.onlinePlayersTooltip = null;
            switch (this.serverData.state()) {
                case INITIAL:
                case PINGING:
                    this.statusIcon = ServerSelectionList.PING_1_SPRITE;
                    this.statusIconTooltip = ServerSelectionList.PINGING_STATUS;
                    return;
                case INCOMPATIBLE:
                    this.statusIcon = ServerSelectionList.INCOMPATIBLE_SPRITE;
                    this.statusIconTooltip = ServerSelectionList.INCOMPATIBLE_STATUS;
                    this.onlinePlayersTooltip = this.serverData.playerList;
                    return;
                case UNREACHABLE:
                    this.statusIcon = ServerSelectionList.UNREACHABLE_SPRITE;
                    this.statusIconTooltip = ServerSelectionList.NO_CONNECTION_STATUS;
                    return;
                case SUCCESSFUL:
                    if (this.serverData.ping < 150) {
                        this.statusIcon = ServerSelectionList.PING_5_SPRITE;
                    } else if (this.serverData.ping < 300) {
                        this.statusIcon = ServerSelectionList.PING_4_SPRITE;
                    } else if (this.serverData.ping < 600) {
                        this.statusIcon = ServerSelectionList.PING_3_SPRITE;
                    } else if (this.serverData.ping < 1000) {
                        this.statusIcon = ServerSelectionList.PING_2_SPRITE;
                    } else {
                        this.statusIcon = ServerSelectionList.PING_1_SPRITE;
                    }
                    this.statusIconTooltip = Component.translatable("multiplayer.status.ping", Long.valueOf(this.serverData.ping));
                    this.onlinePlayersTooltip = this.serverData.playerList;
                    return;
                default:
                    return;
            }
        }

        public void updateServerList() {
            this.screen.getServers().save();
        }

        private void onPersistentDataChanged() {
            updateServerList();
            for (OnlineServerEntry entry : this.this$0.onlineServers) {
                if (entry.serverData == this.serverData) {
                    entry.refreshIcon();
                }
            }
        }

        private void refreshIcon() {
            if (this.icon.isClosed()) {
                return;
            }
            byte[] currentIconBytes = this.serverData.getIconBytes();
            if (Arrays.equals(currentIconBytes, this.lastIconBytes)) {
                return;
            }
            if (uploadServerIcon(currentIconBytes)) {
                this.lastIconBytes = currentIconBytes;
                return;
            }
            this.lastIconBytes = null;
            this.serverData.setIconBytes(null);
            updateServerList();
        }

        protected void extractIcon(final GuiGraphicsExtractor graphics, final int rowLeft, final int rowTop, final Identifier location) {
            graphics.blit(GuiPipeline.TEXTURED, location, rowLeft, rowTop, 0.0f, 0.0f, 32, 32, 32, 32);
        }

        private boolean uploadServerIcon(final byte[] serverIconBytes) {
            if (serverIconBytes == null) {
                this.icon.clear();
                return true;
            }
            try {
                this.icon.upload(NativeImage.read(serverIconBytes));
                return true;
            } catch (Throwable t) {
                ServerSelectionList.LOGGER.error("Invalid icon for server {} ({})", new Object[]{this.serverData.name, this.serverData.ip, t});
                return false;
            }
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (event.isSelection()) {
                join();
                return true;
            }
            if (event.hasShiftDown()) {
                ServerSelectionList list = (ServerSelectionList) Objects.requireNonNull(this.screen.serverSelectionList);
                int currentIndex = list.children().indexOf(this);
                if (currentIndex == -1) {
                    return true;
                }
                if ((event.isDown() && currentIndex < this.screen.getServers().size() - 1) || (event.isUp() && currentIndex > 0)) {
                    swap(currentIndex, event.isDown() ? currentIndex + 1 : currentIndex - 1);
                    return true;
                }
            }
            return super.keyPressed(event);
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry
        public void join() {
            this.screen.join(this.serverData);
        }

        private void swap(final int currentIndex, final int newIndex) {
            this.screen.getServers().swap(currentIndex, newIndex);
            ((ServerSelectionList) Objects.requireNonNull(this.screen.serverSelectionList)).swap(currentIndex, newIndex);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                int relX = ((int) event.x()) - getContentX();
                int relY = ((int) event.y()) - getContentY();
                if (mouseOverRightHalf(relX, relY, 32)) {
                    join();
                    return true;
                }
                int currentIndex = ((ServerSelectionList) Objects.requireNonNull(this.screen.serverSelectionList)).children().indexOf(this);
                if (currentIndex > 0 && mouseOverTopLeftQuarter(relX, relY, 32)) {
                    swap(currentIndex, currentIndex - 1);
                    return true;
                } else if (currentIndex < this.screen.getServers().size() - 1 && mouseOverBottomLeftQuarter(relX, relY, 32)) {
                    swap(currentIndex, currentIndex + 1);
                    return true;
                } else if (doubleClick) {
                    join();
                    return true;
                } else {
                    return true;
                }
            }
            return false;
        }

        public ServerData getServerData() {
            return this.serverData;
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            MutableComponent narrationComponent = Component.empty();
            narrationComponent.append(Component.translatable("narrator.select", this.serverData.name));
            narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
            switch (this.serverData.state()) {
                case PINGING:
                    narrationComponent.append(ServerSelectionList.PINGING_STATUS);
                    break;
                case INCOMPATIBLE:
                    narrationComponent.append(ServerSelectionList.INCOMPATIBLE_STATUS);
                    narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
                    narrationComponent.append(Component.translatable("multiplayer.status.version.narration", this.serverData.version));
                    narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
                    narrationComponent.append(Component.translatable("multiplayer.status.motd.narration", this.serverData.motd));
                    break;
                case UNREACHABLE:
                    narrationComponent.append(ServerSelectionList.NO_CONNECTION_STATUS);
                    break;
                default:
                    narrationComponent.append(ServerSelectionList.ONLINE_STATUS);
                    narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
                    narrationComponent.append(Component.translatable("multiplayer.status.ping.narration", Long.valueOf(this.serverData.ping)));
                    narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
                    narrationComponent.append(Component.translatable("multiplayer.status.motd.narration", this.serverData.motd));
                    if (this.serverData.players != null) {
                        narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
                        narrationComponent.append(Component.translatable("multiplayer.status.player_count.narration", Integer.valueOf(this.serverData.players.online()), Integer.valueOf(this.serverData.players.max())));
                        narrationComponent.append(CommonComponents.NARRATION_SEPARATOR);
                        narrationComponent.append(ComponentUtils.formatList(this.serverData.playerList, Component.literal(ComponentUtils.DEFAULT_SEPARATOR_TEXT)));
                        break;
                    }
                    break;
            }
            return narrationComponent;
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry, java.lang.AutoCloseable
        public void close() {
            if (!this.icon.isClosed()) {
                this.icon.close();
            }
        }

        public void reopen() {
            if (this.icon.isClosed()) {
                this.icon = FaviconTexture.forServer(this.minecraft.getTextureManager(), this.serverData.ip);
                this.lastIconBytes = null;
                refreshIcon();
            }
        }

        @Override // net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry
        protected boolean matches(final Entry other) {
            if (other instanceof OnlineServerEntry) {
                OnlineServerEntry onlineServerEntry = (OnlineServerEntry) other;
                if (onlineServerEntry.serverData == this.serverData) {
                    return true;
                }
            }
            return false;
        }
    }
}
