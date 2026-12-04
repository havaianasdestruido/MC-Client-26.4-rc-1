package net.minecraft.client.resources.language;

import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ErrorScreen;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/resources/language/LanguageManager.class */
public class LanguageManager implements ResourceManagerReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final LanguageInfo DEFAULT_LANGUAGE = new LanguageInfo("US", "English", false);
    private final Minecraft minecraft;
    private Map<String, LanguageInfo> languages = ImmutableMap.of(Language.DEFAULT, DEFAULT_LANGUAGE);
    private String currentCode;
    private final Consumer<ClientLanguage> reloadCallback;

    public LanguageManager(final Minecraft minecraft, final String languageCode, final Consumer<ClientLanguage> reloadCallback) {
        this.minecraft = minecraft;
        this.currentCode = languageCode;
        this.reloadCallback = reloadCallback;
    }

    private static Map<String, LanguageInfo> extractLanguages(final Stream<PackResources> resourcePacks) {
        Map<String, LanguageInfo> result = new HashMap<>();
        resourcePacks.forEach(resourcePack -> {
            try {
                LanguageMetadataSection languageMetadataSection = (LanguageMetadataSection) resourcePack.getMetadataSection(LanguageMetadataSection.TYPE);
                if (languageMetadataSection != null) {
                    Map<String, LanguageInfo> languages = languageMetadataSection.languages();
                    Objects.requireNonNull(result);
                    languages.forEach((v1, v2) -> {
                        r1.putIfAbsent(v1, v2);
                    });
                }
            } catch (Exception e) {
                LOGGER.warn("Unable to parse language metadata section of resourcepack: {}", resourcePack.packId(), e);
            }
        });
        return ImmutableMap.copyOf(result);
    }

    @Override // net.minecraft.server.packs.resources.ResourceManagerReloadListener
    public void onResourceManagerReload(final ResourceManager resourceManager) {
        LanguageInfo currentLanguage;
        this.languages = extractLanguages(resourceManager.listPacks());
        List<String> languageStack = new ArrayList<>(2);
        boolean defaultRightToLeft = DEFAULT_LANGUAGE.bidirectional();
        languageStack.add(Language.DEFAULT);
        if (!this.currentCode.equals(Language.DEFAULT) && (currentLanguage = this.languages.get(this.currentCode)) != null) {
            languageStack.add(this.currentCode);
            defaultRightToLeft = currentLanguage.bidirectional();
        }
        try {
            ClientLanguage locale = ClientLanguage.loadFrom(resourceManager, languageStack, defaultRightToLeft);
            Language.inject(locale);
            this.reloadCallback.accept(locale);
        } catch (EmptyTranslationsException ex) {
            this.minecraft.gui.setScreen(new ErrorScreen(Component.translatable("options.language.load_translations_failed"), Component.translatable("options.language.empty_or_missing_translation", ex.getLanguageCode())));
            LOGGER.warn("Skipped unable to find any translations for {}", ex.getLanguageCode());
        } catch (Exception ex2) {
            LOGGER.warn("Unable to load languages: {} ({})", languageStack, ex2.toString());
        }
    }

    public void setSelected(final String code) {
        this.currentCode = code;
    }

    public String getSelected() {
        return this.currentCode;
    }

    public SortedMap<String, LanguageInfo> getLanguages() {
        return new TreeMap(this.languages);
    }

    public LanguageInfo getLanguage(final String code) {
        return this.languages.get(code);
    }
}
