package net.minecraft.client.resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.MonthDay;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.CommonColors;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpecialDates;
import net.minecraft.util.profiling.ProfilerFiller;

/* loaded from: client (1).jar:net/minecraft/client/resources/SplashManager.class */
public class SplashManager extends SimplePreparableReloadListener<List<Component>> {
    private static final Style DEFAULT_STYLE = Style.EMPTY.withColor(CommonColors.YELLOW);
    public static final Component CHRISTMAS = literalSplash("Merry X-mas!");
    public static final Component NEW_YEAR = literalSplash("Happy new year!");
    public static final Component HALLOWEEN = literalSplash("OOoooOOOoooo! Spooky!");
    private static final Identifier SPLASHES_LOCATION = Identifier.withDefaultNamespace("texts/splashes.txt");
    private static final RandomSource RANDOM = RandomSource.create();
    private List<Component> splashes = List.of();
    private final User user;

    public SplashManager(final User user) {
        this.user = user;
    }

    private static Component literalSplash(final String text) {
        return Component.literal(text).setStyle(DEFAULT_STYLE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public List<Component> prepare(final ResourceManager manager, final ProfilerFiller profiler) {
        try {
            BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(SPLASHES_LOCATION);
            List<Component> list = reader.lines().map((v0) -> {
                return v0.trim();
            }).filter(line -> {
                return line.hashCode() != 125780783;
            }).map(SplashManager::literalSplash).toList();
            if (reader != null) {
                reader.close();
            }
            return list;
        } catch (IOException e) {
            return List.of();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public void apply(final List<Component> preparations, final ResourceManager manager, final ProfilerFiller profiler) {
        this.splashes = List.copyOf(preparations);
    }

    public SplashRenderer getSplash() {
        MonthDay monthDay = SpecialDates.dayNow();
        if (monthDay.equals(SpecialDates.CHRISTMAS)) {
            return SplashRenderer.CHRISTMAS;
        }
        if (monthDay.equals(SpecialDates.NEW_YEAR)) {
            return SplashRenderer.NEW_YEAR;
        }
        if (monthDay.equals(SpecialDates.HALLOWEEN)) {
            return SplashRenderer.HALLOWEEN;
        }
        if (this.splashes.isEmpty()) {
            return null;
        }
        if (this.user != null && RANDOM.nextInt(this.splashes.size()) == 42) {
            return new SplashRenderer(literalSplash(this.user.getName().toUpperCase(Locale.ROOT) + " IS YOU"));
        }
        return new SplashRenderer(this.splashes.get(RANDOM.nextInt(this.splashes.size())));
    }
}
