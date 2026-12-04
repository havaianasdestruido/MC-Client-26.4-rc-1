package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.Objects;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.worldupdate.WorldUpgrader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.WorldData;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/OptimizeWorldScreen.class */
public class OptimizeWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ToIntFunction<ResourceKey<Level>> DIMENSION_COLORS = (ToIntFunction) Util.make(new Reference2IntOpenHashMap(), map -> {
        map.put(Level.OVERWORLD, -13408734);
        map.put(Level.NETHER, -10075085);
        map.put(Level.END, -8943531);
        map.defaultReturnValue(-2236963);
    });
    private final BooleanConsumer callback;
    private final WorldUpgrader upgrader;

    public static OptimizeWorldScreen create(final Minecraft minecraft, final BooleanConsumer callback, final DataFixer dataFixer, final LevelStorageSource.LevelStorageAccess levelSourceAccess, final boolean eraseCache) {
        try {
            WorldOpenFlows worldOpenFlows = minecraft.createWorldOpenFlows();
            PackRepository packRepository = ServerPacksSource.createPackRepository(levelSourceAccess);
            Dynamic<?> unfixedDataTag = levelSourceAccess.getUnfixedDataTagWithFallback();
            int dataVersion = NbtUtils.getDataVersion(unfixedDataTag);
            if (DataFixers.getFileFixer().requiresFileFixing(dataVersion)) {
                throw new IllegalStateException("Can't optimize world before file fixing; shouldn't be able to get here");
            }
            Dynamic<?> dataTag = DataFixTypes.LEVEL.updateToCurrentVersion(DataFixers.getDataFixer(), unfixedDataTag, dataVersion);
            WorldStem worldStem = worldOpenFlows.loadWorldStem(levelSourceAccess, dataTag, false, packRepository);
            WorldData worldData = worldStem.worldDataAndGenSettings().data();
            RegistryAccess.Frozen registryAccess = worldStem.registries().compositeAccess();
            levelSourceAccess.saveDataTag(worldData);
            OptimizeWorldScreen optimizeWorldScreen = new OptimizeWorldScreen(callback, dataFixer, levelSourceAccess, worldData, eraseCache, registryAccess);
            if (worldStem != null) {
                worldStem.close();
            }
            return optimizeWorldScreen;
        } catch (Exception e) {
            LOGGER.warn("Failed to load datapacks, can't optimize world", e);
            return null;
        }
    }

    private OptimizeWorldScreen(final BooleanConsumer callback, final DataFixer dataFixer, final LevelStorageSource.LevelStorageAccess levelSource, final WorldData worldData, final boolean eraseCache, final HolderLookup.Provider registryAccess) {
        super(Component.translatable("optimizeWorld.title", worldData.getLevelSettings().levelName()));
        this.callback = callback;
        this.upgrader = new WorldUpgrader(levelSource, dataFixer, registryAccess, eraseCache, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> {
            this.upgrader.cancel();
            this.callback.accept(false);
        }).bounds((this.width / 2) - 100, (this.height / 4) + 150, 200, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (this.upgrader.isFinished()) {
            this.callback.accept(true);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.callback.accept(false);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.upgrader.cancel();
        this.upgrader.close();
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, -1);
        int x0 = (this.width / 2) - 150;
        int x1 = (this.width / 2) + 150;
        int y0 = (this.height / 4) + 100;
        int y1 = y0 + 10;
        Objects.requireNonNull(this.font);
        graphics.centeredText(this.font, this.upgrader.getStatus(), this.width / 2, (y0 - 9) - 2, CommonColors.LIGHT_GRAY);
        if (this.upgrader.getTotalChunks() > 0) {
            graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, -16777216);
            graphics.text(this.font, Component.translatable("optimizeWorld.info.converted", Integer.valueOf(this.upgrader.getConverted())), x0, 40, CommonColors.LIGHT_GRAY);
            Font font = this.font;
            MutableComponent translatable = Component.translatable("optimizeWorld.info.skipped", Integer.valueOf(this.upgrader.getSkipped()));
            Objects.requireNonNull(this.font);
            graphics.text(font, translatable, x0, 40 + 9 + 3, CommonColors.LIGHT_GRAY);
            Font font2 = this.font;
            MutableComponent translatable2 = Component.translatable("optimizeWorld.info.total", Integer.valueOf(this.upgrader.getTotalChunks()));
            Objects.requireNonNull(this.font);
            graphics.text(font2, translatable2, x0, 40 + ((9 + 3) * 2), CommonColors.LIGHT_GRAY);
            int progress = 0;
            for (ResourceKey<Level> dimension : this.upgrader.levels()) {
                int length = Mth.floor(this.upgrader.dimensionProgress(dimension) * (x1 - x0));
                graphics.fill(x0 + progress, y0, x0 + progress + length, y1, DIMENSION_COLORS.applyAsInt(dimension));
                progress += length;
            }
            int totalProgress = this.upgrader.getConverted() + this.upgrader.getSkipped();
            Component countStr = Component.translatable("optimizeWorld.progress.counter", Integer.valueOf(totalProgress), Integer.valueOf(this.upgrader.getTotalChunks()));
            Component progressStr = Component.translatable("optimizeWorld.progress.percentage", Integer.valueOf(Mth.floor(this.upgrader.getTotalProgress() * 100.0f)));
            Objects.requireNonNull(this.font);
            graphics.centeredText(this.font, countStr, this.width / 2, y0 + (2 * 9) + 2, CommonColors.LIGHT_GRAY);
            Objects.requireNonNull(this.font);
            graphics.centeredText(this.font, progressStr, this.width / 2, (y0 + ((y1 - y0) / 2)) - (9 / 2), CommonColors.LIGHT_GRAY);
        }
    }
}
