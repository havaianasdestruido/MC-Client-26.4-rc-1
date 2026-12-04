package net.minecraft.client.resources.language;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.locale.DeprecatedTranslationsInfo;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/resources/language/ClientLanguage.class */
public class ClientLanguage extends Language {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> NON_REPLACEABLE_PREFIXES = Set.of("menu.custom_options", "menu.custom_screen_info");
    private final Map<String, String> storage;
    private final boolean defaultRightToLeft;

    private ClientLanguage(final Map<String, String> storage, final boolean defaultRightToLeft) {
        this.storage = storage;
        this.defaultRightToLeft = defaultRightToLeft;
    }

    public static ClientLanguage loadFrom(final ResourceManager resourceManager, final List<String> languageStack, final boolean defaultRightToLeft) {
        Map<String, String> translations = new HashMap<>();
        for (String languageCode : languageStack) {
            String path = String.format(Locale.ROOT, "lang/%s.json", languageCode);
            boolean hasAnyTranslations = false;
            for (String namespace : resourceManager.getNamespaces()) {
                Identifier location = Identifier.fromNamespaceAndPath(namespace, path);
                List<Resource> resourceStack = resourceManager.getResourceStack(location);
                if (!resourceStack.isEmpty()) {
                    appendFrom(languageCode, resourceStack, translations);
                    hasAnyTranslations = true;
                }
            }
            if (!hasAnyTranslations) {
                throw new EmptyTranslationsException(languageCode);
            }
        }
        DeprecatedTranslationsInfo.loadFromDefaultResource().applyToMap(translations);
        return new ClientLanguage(Map.copyOf(translations), defaultRightToLeft);
    }

    private static void appendFrom(final String languageCode, final List<Resource> resources, final Map<String, String> translations) {
        for (Resource resource : resources) {
            try {
                InputStream inputStream = resource.open();
                boolean isBuiltIn = ((Boolean) resource.knownPackInfo().map((v0) -> {
                    return v0.isVanilla();
                }).orElse(false)).booleanValue();
                Language.loadFromJson(inputStream, key, value -> {
                    if (!isBuiltIn) {
                        Stream<String> stream = NON_REPLACEABLE_PREFIXES.stream();
                        Objects.requireNonNull(key);
                        if (!stream.noneMatch(this::startsWith)) {
                            LOGGER.warn("Rejected language key {} from pack {} - this key cannot be replaced", key, resource.sourcePackId());
                            return;
                        }
                    }
                    translations.put(key, value);
                });
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to load translations for {} from pack {}", new Object[]{languageCode, resource.sourcePackId(), e});
            }
        }
    }

    @Override // net.minecraft.locale.Language
    public String getOrDefault(final String key, final String defaultValue) {
        return this.storage.getOrDefault(key, defaultValue);
    }

    @Override // net.minecraft.locale.Language
    public boolean has(final String key) {
        return this.storage.containsKey(key);
    }

    @Override // net.minecraft.locale.Language
    public boolean isDefaultRightToLeft() {
        return this.defaultRightToLeft;
    }

    @Override // net.minecraft.locale.Language
    public FormattedCharSequence getVisualOrder(final FormattedText logicalOrderText) {
        return FormattedBidiReorder.reorder(logicalOrderText, this.defaultRightToLeft);
    }
}
