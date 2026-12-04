package net.minecraft.client.gui.screens;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/WinScreen.class */
public class WinScreen extends Screen {
    private static final String NAME_PREFIX = "           ";
    private static final float SPEEDUP_FACTOR = 5.0f;
    private static final float SPEEDUP_FACTOR_FAST = 15.0f;
    private final boolean poem;
    private final Runnable onFinished;
    private float scroll;
    private List<FormattedCharSequence> lines;
    private List<Component> narratorComponents;
    private IntSet centeredLines;
    private int totalScrollLength;
    private boolean speedupActive;
    private final IntSet speedupModifiers;
    private float scrollSpeed;
    private final float unmodifiedScrollSpeed;
    private int direction;
    private final LogoRenderer logoRenderer;
    private static final Identifier VIGNETTE_LOCATION = Identifier.withDefaultNamespace("textures/misc/credits_vignette.png");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component SECTION_HEADING = Component.literal("============").withStyle(ChatFormatting.WHITE);
    private static final String OBFUSCATE_TOKEN = String.valueOf(ChatFormatting.WHITE) + String.valueOf(ChatFormatting.OBFUSCATED) + String.valueOf(ChatFormatting.GREEN) + String.valueOf(ChatFormatting.AQUA);
    private static final Identifier END_POEM_LOCATION = Identifier.withDefaultNamespace("texts/end.txt");
    private static final Identifier CREDITS_LOCATION = Identifier.withDefaultNamespace("texts/credits.json");
    private static final Identifier POSTCREDITS_LOCATION = Identifier.withDefaultNamespace("texts/postcredits.txt");

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/WinScreen$CreditsReader.class */
    public interface CreditsReader {
        void read(final Reader reader) throws IOException;
    }

    public WinScreen(final boolean poem, final Runnable onFinished) {
        super(GameNarrator.NO_TITLE);
        this.speedupModifiers = new IntOpenHashSet();
        this.logoRenderer = new LogoRenderer(false);
        this.poem = poem;
        this.onFinished = onFinished;
        if (!poem) {
            this.unmodifiedScrollSpeed = 0.75f;
        } else {
            this.unmodifiedScrollSpeed = 0.5f;
        }
        this.direction = 1;
        this.scrollSpeed = this.unmodifiedScrollSpeed;
    }

    private float calculateScrollSpeed() {
        if (this.speedupActive) {
            return this.unmodifiedScrollSpeed * (5.0f + (this.speedupModifiers.size() * 15.0f)) * this.direction;
        }
        return this.unmodifiedScrollSpeed * this.direction;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        this.minecraft.getMusicManager().tick();
        this.minecraft.getSoundManager().tick(false);
        float maxScroll = this.totalScrollLength + this.height + this.height + 24;
        if (this.scroll > maxScroll) {
            respawn();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (event.isUp()) {
            this.direction = -1;
        } else if (event.shortcutKey() == 1073742048 || event.shortcutKey() == 1073742052) {
            this.speedupModifiers.add(event.shortcutKey());
        } else if (event.shortcutKey() == 32) {
            this.speedupActive = true;
        }
        this.scrollSpeed = calculateScrollSpeed();
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyReleased(final KeyEvent event) {
        if (event.isUp()) {
            this.direction = 1;
        }
        if (event.shortcutKey() == 32) {
            this.speedupActive = false;
        } else if (event.shortcutKey() == 1073742048 || event.shortcutKey() == 1073742052) {
            this.speedupModifiers.remove(event.shortcutKey());
        }
        this.scrollSpeed = calculateScrollSpeed();
        return super.keyReleased(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        respawn();
    }

    private void respawn() {
        this.onFinished.run();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        if (this.lines != null) {
            return;
        }
        this.lines = new ArrayList();
        this.narratorComponents = new ArrayList();
        this.centeredLines = new IntOpenHashSet();
        if (this.poem) {
            wrapCreditsIO(END_POEM_LOCATION, this::addPoemFile);
        }
        wrapCreditsIO(CREDITS_LOCATION, this::addCreditsFile);
        if (this.poem) {
            wrapCreditsIO(POSTCREDITS_LOCATION, this::addPoemFile);
        }
        this.totalScrollLength = this.lines.size() * 12;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration((Component[]) this.narratorComponents.toArray(x$0 -> {
            return new Component[x$0];
        }));
    }

    private void wrapCreditsIO(final Identifier file, final CreditsReader creditsReader) {
        try {
            Reader resource = this.minecraft.getResourceManager().openAsReader(file);
            creditsReader.read(resource);
            if (resource != null) {
                resource.close();
            }
        } catch (Exception e) {
            LOGGER.error("Couldn't load credits from file {}", file, e);
        }
    }

    private void addPoemFile(final Reader inputReader) throws IOException {
        String line;
        BufferedReader reader = new BufferedReader(inputReader);
        RandomSource random = RandomSource.createThreadLocalInstance(8124371L);
        while (true) {
            String line2 = reader.readLine();
            if (line2 == null) {
                break;
            }
            String replaceAll = line2.replaceAll("PLAYERNAME", this.minecraft.getUser().getName());
            while (true) {
                line = replaceAll;
                int pos = line.indexOf(OBFUSCATE_TOKEN);
                if (pos != -1) {
                    String before = line.substring(0, pos);
                    String after = line.substring(pos + OBFUSCATE_TOKEN.length());
                    replaceAll = before + String.valueOf(ChatFormatting.WHITE) + String.valueOf(ChatFormatting.OBFUSCATED) + "XXXXXXXX".substring(0, random.nextInt(4) + 3) + after;
                }
            }
            addPoemLines(line);
            addEmptyLine();
        }
        for (int i = 0; i < 8; i++) {
            addEmptyLine();
        }
    }

    private void addCreditsFile(final Reader inputReader) {
        JsonArray root = GsonHelper.parseArray(inputReader);
        Iterator it = root.iterator();
        while (it.hasNext()) {
            JsonElement sectionElement = (JsonElement) it.next();
            JsonObject section = sectionElement.getAsJsonObject();
            String sectionName = section.get("section").getAsString();
            addCreditsLine(SECTION_HEADING, true, false);
            addCreditsLine(Component.literal(sectionName).withStyle(ChatFormatting.YELLOW), true, true);
            addCreditsLine(SECTION_HEADING, true, false);
            addEmptyLine();
            addEmptyLine();
            JsonArray disciplines = section.getAsJsonArray("disciplines");
            Iterator it2 = disciplines.iterator();
            while (it2.hasNext()) {
                JsonElement disciplineElement = (JsonElement) it2.next();
                JsonObject discipline = disciplineElement.getAsJsonObject();
                String disciplineName = discipline.get("discipline").getAsString();
                if (StringUtils.isNotEmpty(disciplineName)) {
                    addCreditsLine(Component.literal(disciplineName).withStyle(ChatFormatting.YELLOW), true, true);
                    addEmptyLine();
                    addEmptyLine();
                }
                JsonArray titles = discipline.getAsJsonArray("titles");
                Iterator it3 = titles.iterator();
                while (it3.hasNext()) {
                    JsonElement titleElement = (JsonElement) it3.next();
                    JsonObject title = titleElement.getAsJsonObject();
                    String titleName = title.get("title").getAsString();
                    JsonArray names = title.getAsJsonArray("names");
                    addCreditsLine(Component.literal(titleName).withStyle(ChatFormatting.GRAY), false, true);
                    Iterator it4 = names.iterator();
                    while (it4.hasNext()) {
                        JsonElement nameElement = (JsonElement) it4.next();
                        String name = nameElement.getAsString();
                        addCreditsLine(Component.literal(NAME_PREFIX).append(name).withStyle(ChatFormatting.WHITE), false, true);
                    }
                    addEmptyLine();
                    addEmptyLine();
                }
            }
        }
    }

    private void addEmptyLine() {
        this.lines.add(FormattedCharSequence.EMPTY);
        this.narratorComponents.add(CommonComponents.EMPTY);
    }

    private void addPoemLines(final String line) {
        Component component = Component.literal(line);
        this.lines.addAll(this.minecraft.font.split(component, 256));
        this.narratorComponents.add(Component.literal(ChatFormatting.stripFormatting(line)));
    }

    private void addCreditsLine(final Component line, final boolean centered, final boolean narrated) {
        if (centered) {
            this.centeredLines.add(this.lines.size());
        }
        this.lines.add(line.getVisualOrderText());
        if (narrated) {
            this.narratorComponents.add(line);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractVignette(graphics);
        this.scroll = Math.max(0.0f, this.scroll + (graphics.partialTicks() * this.scrollSpeed));
        int logoX = (this.width / 2) - 128;
        int logoY = this.height + 50;
        float yOffs = -this.scroll;
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0f, yOffs);
        graphics.nextStratum();
        this.logoRenderer.extractRenderState(graphics, this.width, 1.0f, logoY);
        int yPos = logoY + 100;
        for (int i = 0; i < this.lines.size(); i++) {
            if (i == this.lines.size() - 1) {
                float diff = (yPos + yOffs) - ((this.height / 2) - 6);
                if (diff < 0.0f) {
                    graphics.pose().translate(0.0f, -diff);
                }
            }
            if (yPos + yOffs + 12.0f + 8.0f > 0.0f && yPos + yOffs < this.height) {
                FormattedCharSequence line = this.lines.get(i);
                if (this.centeredLines.contains(i)) {
                    graphics.centeredText(this.font, line, logoX + 128, yPos, -1);
                } else {
                    graphics.text(this.font, line, logoX, yPos, -1);
                }
            }
            yPos += 12;
        }
        graphics.pose().popMatrix();
    }

    private void extractVignette(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.VIGNETTE, VIGNETTE_LOCATION, 0, 0, 0.0f, 0.0f, this.width, this.height, this.width, this.height);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        if (this.poem) {
            TextureManager textureManager = Minecraft.getInstance().getTextureManager();
            TextureHandle skyTexture = textureManager.getTexture(AbstractEndPortalRenderer.END_SKY_LOCATION);
            TextureHandle portalTexture = textureManager.getTexture(AbstractEndPortalRenderer.END_PORTAL_LOCATION);
            TextureSetup textureSetup = TextureSetup.doubleTexture(skyTexture.textureView(), skyTexture.sampler(), portalTexture.textureView(), portalTexture.sampler());
            graphics.fill(GuiPipeline.END_PORTAL, textureSetup, 0, 0, this.width, this.height);
            return;
        }
        super.extractBackground(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height) {
        float v = this.scroll * 0.5f;
        Screen.extractMenuBackgroundTexture(graphics, Screen.MENU_BACKGROUND, 0, 0, 0.0f, v, width, height);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return !this.poem;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isAllowedInPortal() {
        return true;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.minecraft.getMusicManager().stopPlaying(Musics.CREDITS);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Music getBackgroundMusic() {
        return Musics.CREDITS;
    }
}
