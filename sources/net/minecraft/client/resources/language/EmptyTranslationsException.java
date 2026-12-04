package net.minecraft.client.resources.language;

/* loaded from: client (1).jar:net/minecraft/client/resources/language/EmptyTranslationsException.class */
class EmptyTranslationsException extends RuntimeException {
    private final String languageCode;

    /* JADX INFO: Access modifiers changed from: package-private */
    public EmptyTranslationsException(final String languageCode) {
        this.languageCode = languageCode;
    }

    public String getLanguageCode() {
        return this.languageCode;
    }
}
