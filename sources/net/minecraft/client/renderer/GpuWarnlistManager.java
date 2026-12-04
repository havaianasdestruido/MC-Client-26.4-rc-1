package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.GpuDevice;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/GpuWarnlistManager.class */
public class GpuWarnlistManager extends SimplePreparableReloadListener<Preparations> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier GPU_WARNLIST_LOCATION = Identifier.withDefaultNamespace("gpu_warnlist.json");
    private ImmutableMap<String, String> warnings = ImmutableMap.of();
    private boolean showWarning;
    private boolean warningDismissed;

    public boolean hasWarnings() {
        return !this.warnings.isEmpty();
    }

    public boolean willShowWarning() {
        return hasWarnings() && !this.warningDismissed;
    }

    public void showWarning() {
        this.showWarning = true;
    }

    public void dismissWarning() {
        this.warningDismissed = true;
    }

    public boolean isShowingWarning() {
        return this.showWarning && !this.warningDismissed;
    }

    public void resetWarnings() {
        this.showWarning = false;
        this.warningDismissed = false;
    }

    public String getRendererWarnings() {
        return (String) this.warnings.get("renderer");
    }

    public String getVersionWarnings() {
        return (String) this.warnings.get("version");
    }

    public String getVendorWarnings() {
        return (String) this.warnings.get("vendor");
    }

    public String getAllWarnings() {
        StringBuilder sb = new StringBuilder();
        this.warnings.forEach(k, v -> {
            sb.append(k).append(": ").append(v);
        });
        if (sb.isEmpty()) {
            return null;
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public Preparations prepare(final ResourceManager manager, final ProfilerFiller profiler) {
        List<Pattern> rendererPatterns = new ArrayList<>();
        List<Pattern> versionPatterns = new ArrayList<>();
        List<Pattern> vendorPatterns = new ArrayList<>();
        JsonObject root = parseJson(manager, profiler);
        if (root != null) {
            Zone ignored = profiler.zone("compile_regex");
            try {
                compilePatterns(root.getAsJsonArray("renderer"), rendererPatterns);
                compilePatterns(root.getAsJsonArray("version"), versionPatterns);
                compilePatterns(root.getAsJsonArray("vendor"), vendorPatterns);
                if (ignored != null) {
                    ignored.close();
                }
            } catch (Throwable th) {
                if (ignored != null) {
                    try {
                        ignored.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        return new Preparations(rendererPatterns, versionPatterns, vendorPatterns);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public void apply(final Preparations preparations, final ResourceManager manager, final ProfilerFiller profiler) {
        this.warnings = preparations.apply();
    }

    private static void compilePatterns(final JsonArray jsonArray, final List<Pattern> patternList) {
        jsonArray.forEach(e -> {
            patternList.add(Pattern.compile(e.getAsString(), 2));
        });
    }

    private static JsonObject parseJson(final ResourceManager manager, final ProfilerFiller profiler) {
        try {
            Zone ignored = profiler.zone("parse_json");
            Reader resource = manager.openAsReader(GPU_WARNLIST_LOCATION);
            try {
                JsonObject asJsonObject = StrictJsonParser.parse(resource).getAsJsonObject();
                if (resource != null) {
                    resource.close();
                }
                if (ignored != null) {
                    ignored.close();
                }
                return asJsonObject;
            } catch (Throwable th) {
                if (resource != null) {
                    try {
                        resource.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException | JsonSyntaxException e) {
            LOGGER.warn("Failed to load GPU warnlist", e);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/GpuWarnlistManager$Preparations.class */
    public static final class Preparations {
        private final List<Pattern> rendererPatterns;
        private final List<Pattern> versionPatterns;
        private final List<Pattern> vendorPatterns;

        private Preparations(final List<Pattern> rendererPatterns, final List<Pattern> versionPatterns, final List<Pattern> vendorPatterns) {
            this.rendererPatterns = rendererPatterns;
            this.versionPatterns = versionPatterns;
            this.vendorPatterns = vendorPatterns;
        }

        private static String matchAny(final List<Pattern> patterns, final String input) {
            List<String> allMatches = new ArrayList<>();
            for (Pattern pattern : patterns) {
                Matcher matcher = pattern.matcher(input);
                while (matcher.find()) {
                    allMatches.add(matcher.group());
                }
            }
            return String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, allMatches);
        }

        private ImmutableMap<String, String> apply() {
            ImmutableMap.Builder<String, String> map = new ImmutableMap.Builder<>();
            GpuDevice device = RenderSystem.getDevice();
            DeviceInfo deviceInfo = device.getDeviceInfo();
            if (deviceInfo.backendName().equals("OpenGL")) {
                String rendererFails = matchAny(this.rendererPatterns, deviceInfo.name());
                if (!rendererFails.isEmpty()) {
                    map.put("renderer", rendererFails);
                }
                String versionFails = matchAny(this.versionPatterns, deviceInfo.driverInfo());
                if (!versionFails.isEmpty()) {
                    map.put("version", versionFails);
                }
                String vendorFails = matchAny(this.vendorPatterns, deviceInfo.vendorName());
                if (!vendorFails.isEmpty()) {
                    map.put("vendor", vendorFails);
                }
            }
            return map.build();
        }
    }
}
