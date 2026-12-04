package com.mojang.realmsclient.gui.screens;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.TextRenderingUtils;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsSelectWorldTemplateScreen.class */
public class RealmsSelectWorldTemplateScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier SLOT_FRAME_SPRITE = Identifier.withDefaultNamespace("widget/slot_frame");
    private static final Component SELECT_BUTTON_NAME = Component.translatable("mco.template.button.select");
    private static final Component TRAILER_BUTTON_NAME = Component.translatable("mco.template.button.trailer");
    private static final Component PUBLISHER_BUTTON_NAME = Component.translatable("mco.template.button.publisher");
    private static final int BUTTON_WIDTH = 100;
    private final HeaderAndFooterLayout layout;
    private final Consumer<WorldTemplate> callback;
    private WorldTemplateList worldTemplateList;
    private final RealmsServer.WorldType worldType;
    private final List<Component> subtitle;
    private Button selectButton;
    private Button trailerButton;
    private Button publisherButton;
    private WorldTemplate selectedTemplate;
    private URI currentLink;
    private List<TextRenderingUtils.Line> noTemplatesMessage;

    public RealmsSelectWorldTemplateScreen(final Component title, final Consumer<WorldTemplate> callback, final RealmsServer.WorldType worldType, final WorldTemplatePaginatedList alreadyFetched) {
        this(title, callback, worldType, alreadyFetched, List.of());
    }

    public RealmsSelectWorldTemplateScreen(final Component title, final Consumer<WorldTemplate> callback, final RealmsServer.WorldType worldType, final WorldTemplatePaginatedList alreadyFetched, final List<Component> subtitle) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this);
        this.selectedTemplate = null;
        this.callback = callback;
        this.worldType = worldType;
        if (alreadyFetched == null) {
            this.worldTemplateList = new WorldTemplateList(this);
            fetchTemplatesAsync(new WorldTemplatePaginatedList(10));
        } else {
            this.worldTemplateList = new WorldTemplateList(this, alreadyFetched.templates());
            fetchTemplatesAsync(alreadyFetched);
        }
        this.subtitle = subtitle;
    }

    /* JADX WARN: Type inference failed for: r1v21, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v11, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v15, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        HeaderAndFooterLayout headerAndFooterLayout = this.layout;
        int size = this.subtitle.size();
        Objects.requireNonNull(getFont());
        headerAndFooterLayout.setHeaderHeight(33 + (size * (9 + 4)));
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        this.subtitle.forEach(warning -> {
            header.addChild(new StringWidget(warning, this.font));
        });
        this.worldTemplateList = (WorldTemplateList) this.layout.addToContents(new WorldTemplateList(this, this.worldTemplateList.getTemplates()));
        LinearLayout bottomButtons = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        bottomButtons.defaultCellSetting().alignHorizontallyCenter();
        this.trailerButton = (Button) bottomButtons.addChild(Button.builder(TRAILER_BUTTON_NAME, button -> {
            onTrailer();
        }).width(100).build());
        this.selectButton = (Button) bottomButtons.addChild(Button.builder(SELECT_BUTTON_NAME, button2 -> {
            selectTemplate();
        }).width(100).build());
        bottomButtons.addChild(Button.builder(CommonComponents.GUI_CANCEL, button3 -> {
            onClose();
        }).width(100).build());
        this.publisherButton = (Button) bottomButtons.addChild(Button.builder(PUBLISHER_BUTTON_NAME, button4 -> {
            onPublish();
        }).width(100).build());
        updateButtonStates();
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.worldTemplateList.updateSize(this.width, this.layout);
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        List<Component> parts = new ArrayList<>(2);
        parts.add(this.title);
        parts.addAll(this.subtitle);
        return CommonComponents.joinLines(parts);
    }

    private void updateButtonStates() {
        this.publisherButton.setVisible((this.selectedTemplate == null || this.selectedTemplate.link() == null) ? false : true);
        this.trailerButton.setVisible((this.selectedTemplate == null || this.selectedTemplate.trailer() == null) ? false : true);
        this.selectButton.active = this.selectedTemplate != null;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.callback.accept(null);
    }

    private void selectTemplate() {
        if (this.selectedTemplate != null) {
            this.callback.accept(this.selectedTemplate);
        }
    }

    private void onTrailer() {
        if (this.selectedTemplate != null && this.selectedTemplate.trailer() != null) {
            ConfirmLinkScreen.confirmLinkNow(this, this.selectedTemplate.trailer());
        }
    }

    private void onPublish() {
        if (this.selectedTemplate != null && this.selectedTemplate.link() != null) {
            ConfirmLinkScreen.confirmLinkNow(this, this.selectedTemplate.link());
        }
    }

    private void fetchTemplatesAsync(final WorldTemplatePaginatedList startPage) {
        Util.nonCriticalIoPool().execute(() -> {
            WorldTemplatePaginatedList page = startPage;
            RealmsClient client = RealmsClient.getOrCreate();
            while (page != null) {
                Either<WorldTemplatePaginatedList, Exception> result = fetchTemplates(page, client);
                page = (WorldTemplatePaginatedList) this.minecraft.submit(() -> {
                    if (result.right().isPresent()) {
                        LOGGER.error("Couldn't fetch templates", (Throwable) result.right().get());
                        if (this.worldTemplateList.isEmpty()) {
                            this.noTemplatesMessage = TextRenderingUtils.decompose(I18n.get("mco.template.select.failure", new Object[0]), new TextRenderingUtils.LineSegment[0]);
                            return null;
                        }
                        return null;
                    }
                    WorldTemplatePaginatedList currentPage = (WorldTemplatePaginatedList) result.left().get();
                    for (WorldTemplate template : currentPage.templates()) {
                        this.worldTemplateList.addEntry(template);
                    }
                    if (currentPage.templates().isEmpty()) {
                        if (this.worldTemplateList.isEmpty()) {
                            String withoutLink = I18n.get("mco.template.select.none", "%link");
                            TextRenderingUtils.LineSegment link = TextRenderingUtils.LineSegment.link(I18n.get("mco.template.select.none.linkTitle", new Object[0]), CommonLinks.REALMS_CONTENT_CREATION);
                            this.noTemplatesMessage = TextRenderingUtils.decompose(withoutLink, link);
                            return null;
                        }
                        return null;
                    }
                    return currentPage;
                }).join();
            }
        });
    }

    private Either<WorldTemplatePaginatedList, Exception> fetchTemplates(final WorldTemplatePaginatedList paginatedList, final RealmsClient client) {
        try {
            return Either.left(client.fetchWorldTemplates(paginatedList.page() + 1, paginatedList.size(), this.worldType));
        } catch (RealmsServiceException e) {
            return Either.right(e);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        this.currentLink = null;
        if (this.noTemplatesMessage != null) {
            extractMultilineMessage(graphics, this.noTemplatesMessage);
        }
    }

    private void extractMultilineMessage(final GuiGraphicsExtractor graphics, final List<TextRenderingUtils.Line> noTemplatesMessage) {
        for (int i = 0; i < noTemplatesMessage.size(); i++) {
            TextRenderingUtils.Line line = noTemplatesMessage.get(i);
            int lineY = row(4 + i);
            int lineWidth = line.segments.stream().mapToInt(s -> {
                return this.font.width(s.renderedText());
            }).sum();
            int startX = (this.width / 2) - (lineWidth / 2);
            for (TextRenderingUtils.LineSegment segment : line.segments) {
                int color = segment.isLink() ? -13408581 : -1;
                String text = segment.renderedText();
                graphics.text(this.font, text, startX, lineY, color);
                int endX = startX + this.font.width(text);
                if (segment.isLink() && graphics.mouseX() > startX && graphics.mouseX() < endX && graphics.mouseY() > lineY - 3 && graphics.mouseY() < lineY + 8) {
                    URI linkUrl = segment.getLinkUrl();
                    graphics.setTooltipForNextFrame(Component.literal(linkUrl.toString()), graphics.mouseX(), graphics.mouseY());
                    this.currentLink = linkUrl;
                }
                startX = endX;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsSelectWorldTemplateScreen$WorldTemplateList.class */
    public class WorldTemplateList extends ObjectSelectionList<Entry> {
        final /* synthetic */ RealmsSelectWorldTemplateScreen this$0;

        public WorldTemplateList(final RealmsSelectWorldTemplateScreen this$0) {
            this(this$0, Collections.emptyList());
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public WorldTemplateList(final RealmsSelectWorldTemplateScreen this$0, final Iterable<WorldTemplate> templates) {
            super(Minecraft.getInstance(), this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 46);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            templates.forEach(this::addEntry);
        }

        public void addEntry(final WorldTemplate template) {
            addEntry((WorldTemplateList) new Entry(this.this$0, template));
        }

        @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (this.this$0.currentLink != null) {
                ConfirmLinkScreen.confirmLinkNow(this.this$0, this.this$0.currentLink);
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((WorldTemplateList) selected);
            this.this$0.selectedTemplate = selected == null ? null : selected.template;
            this.this$0.updateButtonStates();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 300;
        }

        public boolean isEmpty() {
            return getItemCount() == 0;
        }

        public List<WorldTemplate> getTemplates() {
            return (List) children().stream().map(c -> {
                return c.template;
            }).collect(Collectors.toList());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsSelectWorldTemplateScreen$Entry.class */
    public class Entry extends ObjectSelectionList.Entry<Entry> {
        private static final WidgetSprites WEBSITE_LINK_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("icon/link"), Identifier.withDefaultNamespace("icon/link_highlighted"));
        private static final WidgetSprites TRAILER_LINK_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("icon/video_link"), Identifier.withDefaultNamespace("icon/video_link_highlighted"));
        private static final Component PUBLISHER_LINK_TOOLTIP = Component.translatable("mco.template.info.tooltip");
        private static final Component TRAILER_LINK_TOOLTIP = Component.translatable("mco.template.trailer.tooltip");
        public final WorldTemplate template;
        private ImageButton websiteButton;
        private ImageButton trailerButton;
        final /* synthetic */ RealmsSelectWorldTemplateScreen this$0;

        public Entry(final RealmsSelectWorldTemplateScreen this$0, final WorldTemplate template) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.template = template;
            if (template.link() != null) {
                this.websiteButton = new ImageButton(15, 15, WEBSITE_LINK_SPRITES, ConfirmLinkScreen.confirmLink(this$0, template.link()), PUBLISHER_LINK_TOOLTIP);
                this.websiteButton.setTooltip(Tooltip.create(PUBLISHER_LINK_TOOLTIP));
            }
            if (template.trailer() != null) {
                this.trailerButton = new ImageButton(15, 15, TRAILER_LINK_SPRITES, ConfirmLinkScreen.confirmLink(this$0, template.trailer()), TRAILER_LINK_TOOLTIP);
                this.trailerButton.setTooltip(Tooltip.create(TRAILER_LINK_TOOLTIP));
            }
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                this.this$0.selectedTemplate = this.template;
                this.this$0.updateButtonStates();
                if (doubleClick && isFocused()) {
                    this.this$0.callback.accept(this.template);
                }
                if (this.websiteButton != null) {
                    this.websiteButton.mouseClicked(event, doubleClick);
                }
                if (this.trailerButton != null) {
                    this.trailerButton.mouseClicked(event, doubleClick);
                    return true;
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            graphics.blit(GuiPipeline.TEXTURED, RealmsTextureManager.worldTemplate(this.template.id(), this.template.image()), getContentX() + 1, getContentY() + 1 + 1, 0.0f, 0.0f, 38, 38, 38, 38);
            graphics.blitSprite(GuiPipeline.TEXTURED, RealmsSelectWorldTemplateScreen.SLOT_FRAME_SPRITE, getContentX(), getContentY() + 1, 40, 40);
            int versionTextWidth = this.this$0.font.width(this.template.version());
            if (this.websiteButton != null) {
                this.websiteButton.setPosition(((getContentRight() - versionTextWidth) - this.websiteButton.getWidth()) - 10, getContentY());
                this.websiteButton.extractRenderState(graphics);
            }
            if (this.trailerButton != null) {
                this.trailerButton.setPosition(((getContentRight() - versionTextWidth) - (this.trailerButton.getWidth() * 2)) - 15, getContentY());
                this.trailerButton.extractRenderState(graphics);
            }
            int textX = getContentX() + 45 + 20;
            int textY = getContentY() + 5;
            graphics.text(this.this$0.font, this.template.name(), textX, textY, -1);
            graphics.text(this.this$0.font, this.template.version(), (getContentRight() - versionTextWidth) - 5, textY, CommonColors.LIGHT_GRAY);
            Font font = this.this$0.font;
            String author = this.template.author();
            Objects.requireNonNull(this.this$0.font);
            graphics.text(font, author, textX, textY + 9 + 5, CommonColors.LIGHT_GRAY);
            if (!this.template.recommendedPlayers().isBlank()) {
                Font font2 = this.this$0.font;
                String recommendedPlayers = this.template.recommendedPlayers();
                int contentBottom = getContentBottom();
                Objects.requireNonNull(this.this$0.font);
                graphics.text(font2, recommendedPlayers, textX, (contentBottom - (9 / 2)) - 5, CommonColors.GRAY);
            }
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            Component entryName = CommonComponents.joinLines(Component.literal(this.template.name()), Component.translatable("mco.template.select.narrate.authors", this.template.author()), Component.literal(this.template.recommendedPlayers()), Component.translatable("mco.template.select.narrate.version", this.template.version()));
            return Component.translatable("narrator.select", entryName);
        }
    }
}
