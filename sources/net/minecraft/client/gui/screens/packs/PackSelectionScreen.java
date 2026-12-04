package net.minecraft.client.gui.screens.packs;

import com.google.common.hash.Hashing;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackDetector;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.Util;
import net.minecraft.world.level.validation.ContentValidationException;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionScreen.class */
public class PackSelectionScreen extends Screen {
    private static final int LIST_WIDTH = 200;
    private static final int HEADER_ELEMENT_SPACING = 4;
    private static final int SEARCH_BOX_HEIGHT = 15;
    private static final int RELOAD_COOLDOWN = 20;
    private final HeaderAndFooterLayout layout;
    private final PackSelectionModel model;
    private Watcher watcher;
    private long ticksToReload;
    private TransferableSelectionList availablePackList;
    private TransferableSelectionList selectedPackList;
    private EditBox search;
    private final Path packDir;
    private Button doneButton;
    private final Map<String, PackIcon> packIcons;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component AVAILABLE_TITLE = Component.translatable("pack.available.title");
    private static final Component SELECTED_TITLE = Component.translatable("pack.selected.title");
    private static final Component OPEN_PACK_FOLDER_TITLE = Component.translatable("pack.openFolder");
    private static final Component SEARCH = Component.translatable("gui.packSelection.search").withStyle(EditBox.SEARCH_HINT_STYLE);
    private static final Component DRAG_AND_DROP = Component.translatable("pack.dropInfo").withStyle(ChatFormatting.GRAY);
    private static final Component DIRECTORY_BUTTON_TOOLTIP = Component.translatable("pack.folderInfo");
    private static final PackIcon DEFAULT_ICON = new PackIcon(null, Identifier.withDefaultNamespace("textures/misc/unknown_pack.png"));

    public PackSelectionScreen(final PackRepository repository, final Consumer<PackRepository> output, final Path packDir, final Component title) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this);
        this.packIcons = new HashMap();
        this.model = new PackSelectionModel(this::populateLists, this::getPackIcon, repository, output);
        this.packDir = packDir;
        this.watcher = Watcher.create(packDir);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        closePackIcons();
        this.model.commit();
        closeWatcher();
    }

    private void closeWatcher() {
        if (this.watcher != null) {
            try {
                this.watcher.close();
                this.watcher = null;
            } catch (Exception e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v29, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        HeaderAndFooterLayout headerAndFooterLayout = this.layout;
        Objects.requireNonNull(this.font);
        Objects.requireNonNull(this.font);
        headerAndFooterLayout.setHeaderHeight(4 + 9 + 4 + 9 + 4 + 15 + 4);
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(getTitle(), this.font));
        header.addChild(new StringWidget(DRAG_AND_DROP, this.font));
        this.search = (EditBox) header.addChild(new EditBox(this.font, 0, 0, 200, 15, SEARCH));
        this.search.setHint(SEARCH);
        this.search.setResponder(this::updateFilteredEntries);
        this.availablePackList = (TransferableSelectionList) this.layout.addToContents(new TransferableSelectionList(this.minecraft, this, 200, this.height - 66, AVAILABLE_TITLE));
        this.selectedPackList = (TransferableSelectionList) this.layout.addToContents(new TransferableSelectionList(this.minecraft, this, 200, this.height - 66, SELECTED_TITLE));
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(OPEN_PACK_FOLDER_TITLE, button -> {
            Blaze3D.openPath(this.packDir);
        }).tooltip(Tooltip.create(DIRECTORY_BUTTON_TOOLTIP)).build());
        this.doneButton = (Button) footer.addChild(Button.builder(CommonComponents.GUI_DONE, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
        reload();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.search != null) {
            setInitialFocus(this.search);
        } else {
            super.setInitialFocus();
        }
    }

    private void updateFilteredEntries(final String value) {
        updateFilteredEntries(value, null);
    }

    private void updateFilteredEntries(final String value, final PackSelectionModel.EntryBase transferredEntry) {
        filterEntries(value, this.model.getSelected(), this.selectedPackList, transferredEntry);
        filterEntries(value, this.model.getUnselected(), this.availablePackList, transferredEntry);
    }

    private void filterEntries(final String value, final Stream<PackSelectionModel.Entry> oldEntries, final TransferableSelectionList listToUpdate, final PackSelectionModel.EntryBase transferredEntry) {
        if (listToUpdate == null) {
            return;
        }
        String lowerCaseValue = value.toLowerCase(Locale.ROOT);
        Stream<PackSelectionModel.Entry> filteredEntries = oldEntries.filter(packEntry -> {
            return value.isBlank() || packEntry.getId().toLowerCase(Locale.ROOT).contains(lowerCaseValue) || packEntry.getTitle().getString().toLowerCase(Locale.ROOT).contains(lowerCaseValue) || packEntry.getDescription().getString().toLowerCase(Locale.ROOT).contains(lowerCaseValue);
        });
        listToUpdate.updateList(filteredEntries, transferredEntry);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.availablePackList != null) {
            this.availablePackList.updateSizeAndPosition(200, this.layout.getContentHeight(), ((this.width / 2) - 15) - 200, this.layout.getHeaderHeight());
        }
        if (this.selectedPackList != null) {
            this.selectedPackList.updateSizeAndPosition(200, this.layout.getContentHeight(), (this.width / 2) + 15, this.layout.getHeaderHeight());
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (this.watcher != null) {
            try {
                if (this.watcher.pollForChanges()) {
                    this.ticksToReload = 20L;
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to poll for directory {} changes, stopping", this.packDir);
                closeWatcher();
            }
        }
        if (this.ticksToReload > 0) {
            long j = this.ticksToReload - 1;
            this.ticksToReload = j;
            if (j == 0) {
                reload();
            }
        }
    }

    private void populateLists(final PackSelectionModel.EntryBase transferredEntry) {
        if (this.selectedPackList != null) {
            this.selectedPackList.updateList(this.model.getSelected(), transferredEntry);
        }
        if (this.availablePackList != null) {
            this.availablePackList.updateList(this.model.getUnselected(), transferredEntry);
        }
        if (this.search != null) {
            updateFilteredEntries(this.search.getValue(), transferredEntry);
        }
        if (this.doneButton != null) {
            this.doneButton.active = !this.selectedPackList.children().isEmpty();
        }
    }

    private void reload() {
        this.model.findNewPacks();
        populateLists(null);
        this.ticksToReload = 0L;
        closePackIcons();
    }

    private void closePackIcons() {
        this.packIcons.values().forEach(icon -> {
            icon.close(this.minecraft.getTextureManager());
        });
        this.packIcons.clear();
    }

    protected static void copyPacks(final Minecraft minecraft, final List<Path> files, final Path targetDir) {
        MutableBoolean showErrorToast = new MutableBoolean();
        files.forEach(pack -> {
            try {
                Stream<Path> contents = Files.walk(pack, new FileVisitOption[0]);
                contents.forEach(path -> {
                    try {
                        Util.copyBetweenDirs(pack.getParent(), targetDir, path);
                    } catch (IOException e) {
                        LOGGER.warn("Failed to copy datapack file  from {} to {}", new Object[]{path, targetDir, e});
                        showErrorToast.setTrue();
                    }
                });
                if (contents != null) {
                    contents.close();
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to copy datapack file from {} to {}", pack, targetDir);
                showErrorToast.setTrue();
            }
        });
        if (showErrorToast.isTrue()) {
            SystemToast.onPackCopyFailure(minecraft, targetDir.toString());
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onFilesDrop(final List<Path> files) {
        String names = (String) extractPackNames(files).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
        this.minecraft.gui.setScreen(new ConfirmScreen(result -> {
            if (result) {
                List<Path> packCandidates = new ArrayList<>(files.size());
                Set<Path> leftoverPacks = new HashSet<>(files);
                PackDetector<Path> packDetector = new PackDetector<Path>(this, this.minecraft.directoryValidator()) { // from class: net.minecraft.client.gui.screens.packs.PackSelectionScreen.1
                    {
                        Objects.requireNonNull(this);
                    }

                    /* JADX INFO: Access modifiers changed from: protected */
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // net.minecraft.server.packs.repository.PackDetector
                    public Path createZipPack(final Path content) {
                        return content;
                    }

                    /* JADX INFO: Access modifiers changed from: protected */
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // net.minecraft.server.packs.repository.PackDetector
                    public Path createDirectoryPack(final Path content) {
                        return content;
                    }
                };
                Iterator i$ = files.iterator();
                while (i$.hasNext()) {
                    Path path = (Path) i$.next();
                    try {
                        Path candidate = packDetector.detectPackResources(path);
                        if (candidate == null) {
                            LOGGER.warn("Path {} does not seem like pack", path);
                        } else {
                            packCandidates.add(candidate);
                            leftoverPacks.remove(candidate);
                        }
                    } catch (IOException e) {
                        LOGGER.warn("Failed to check {} for packs", path, e);
                    } catch (ContentValidationException e2) {
                        this.minecraft.gui.setScreen(NoticeWithLinkScreen.createPackSymlinkWarningScreen(() -> {
                            this.minecraft.gui.setScreen(this);
                        }));
                        return;
                    }
                }
                if (!packCandidates.isEmpty()) {
                    copyPacks(this.minecraft, packCandidates, this.packDir);
                    reload();
                }
                if (!leftoverPacks.isEmpty()) {
                    String leftoverNames = (String) extractPackNames(leftoverPacks).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
                    this.minecraft.gui.setScreen(new AlertScreen(() -> {
                        this.minecraft.gui.setScreen(this);
                    }, Component.translatable("pack.dropRejected.title"), Component.translatable("pack.dropRejected.message", leftoverNames)));
                    return;
                }
            }
            this.minecraft.gui.setScreen(this);
        }, Component.translatable("pack.dropConfirm"), Component.literal(names)));
    }

    private static Stream<String> extractPackNames(final Collection<Path> files) {
        return files.stream().map((v0) -> {
            return v0.getFileName();
        }).map((v0) -> {
            return v0.toString();
        });
    }

    private PackIcon loadPackIcon(final TextureManager textureManager, final Pack pack) {
        try {
            PackMetadataResources packResources = pack.openMetadata();
            IoSupplier<InputStream> resource = packResources.getRootResource("pack.png");
            if (resource == null) {
                PackIcon packIcon = DEFAULT_ICON;
                if (packResources != null) {
                    packResources.close();
                }
                return packIcon;
            }
            String id = pack.getId();
            Identifier location = Identifier.withDefaultNamespace("pack/" + Util.sanitizeName(id, Identifier::validPathChar) + "/" + String.valueOf(Hashing.sha1().hashUnencodedChars(id)) + "/icon");
            InputStream stream = resource.get();
            try {
                NativeImage iconImage = NativeImage.read(stream);
                try {
                    Objects.requireNonNull(location);
                    TextureResources texture = TextureResources.from2dImage(this::toString, iconImage);
                    textureManager.registerProvider(location, new ExternalTextureProvider(texture));
                    PackIcon packIcon2 = new PackIcon(texture, location);
                    if (iconImage != null) {
                        iconImage.close();
                    }
                    if (stream != null) {
                        stream.close();
                    }
                    if (packResources != null) {
                        packResources.close();
                    }
                    return packIcon2;
                } catch (Throwable th) {
                    if (iconImage != null) {
                        try {
                            iconImage.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                if (stream != null) {
                    try {
                        stream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to load icon from pack {}", pack.getId(), e);
            return DEFAULT_ICON;
        }
    }

    private Identifier getPackIcon(final Pack pack) {
        return this.packIcons.computeIfAbsent(pack.getId(), s -> {
            return loadPackIcon(this.minecraft.getTextureManager(), pack);
        }).location;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionScreen$PackIcon.class */
    public static final class PackIcon extends Record {
        private final TextureResources texture;
        private final Identifier location;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.packs.PackSelectionScreen.PackIcon.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.packs.PackSelectionScreen.PackIcon.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.packs.PackSelectionScreen.PackIcon.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.packs.PackSelectionScreen.PackIcon.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.packs.PackSelectionScreen.PackIcon.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.packs.PackSelectionScreen.PackIcon.equals(java.lang.Object):boolean");
        }

        private PackIcon(TextureResources texture, Identifier location) {
            this.texture = texture;
            this.location = location;
        }

        public TextureResources texture() {
            return this.texture;
        }

        public Identifier location() {
            return this.location;
        }

        private void close(final TextureManager textureManager) {
            if (this.texture != null) {
                textureManager.release(this.location);
                this.texture.close();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionScreen$Watcher.class */
    public static class Watcher implements AutoCloseable {
        private final WatchService watcher;
        private final Path packPath;

        public Watcher(final Path packPath) throws IOException {
            this.packPath = packPath;
            this.watcher = packPath.getFileSystem().newWatchService();
            try {
                watchDir(packPath);
                DirectoryStream<Path> paths = Files.newDirectoryStream(packPath);
                for (Path path : paths) {
                    if (Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                        watchDir(path);
                    }
                }
                if (paths != null) {
                    paths.close();
                }
            } catch (Exception e) {
                this.watcher.close();
                throw e;
            }
        }

        public static Watcher create(final Path packDir) {
            try {
                return new Watcher(packDir);
            } catch (IOException e) {
                PackSelectionScreen.LOGGER.warn("Failed to initialize pack directory {} monitoring", packDir, e);
                return null;
            }
        }

        private void watchDir(final Path packPath) throws IOException {
            packPath.register(this.watcher, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
        }

        public boolean pollForChanges() throws IOException {
            boolean hasChanges = false;
            while (true) {
                WatchKey key = this.watcher.poll();
                if (key != null) {
                    List<WatchEvent<?>> watchEvents = key.pollEvents();
                    for (WatchEvent<?> watchEvent : watchEvents) {
                        hasChanges = true;
                        if (key.watchable() == this.packPath && watchEvent.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                            Path newPath = this.packPath.resolve((Path) watchEvent.context());
                            if (Files.isDirectory(newPath, LinkOption.NOFOLLOW_LINKS)) {
                                watchDir(newPath);
                            }
                        }
                    }
                    key.reset();
                } else {
                    return hasChanges;
                }
            }
        }

        @Override // java.lang.AutoCloseable
        public void close() throws IOException {
            this.watcher.close();
        }
    }
}
