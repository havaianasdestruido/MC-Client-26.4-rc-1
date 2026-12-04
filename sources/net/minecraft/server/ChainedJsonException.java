package net.minecraft.server;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/server/ChainedJsonException.class */
public class ChainedJsonException extends IOException {
    private final List<Entry> entries;
    private final String message;

    public ChainedJsonException(final String message) {
        this.entries = new ArrayList();
        this.entries.add(new Entry());
        this.message = message;
    }

    public ChainedJsonException(final String message, final Throwable cause) {
        super(cause);
        this.entries = new ArrayList();
        this.entries.add(new Entry());
        this.message = message;
    }

    public void prependJsonKey(final String key) {
        this.entries.get(0).addJsonKey(key);
    }

    public void setFilenameAndFlush(final String filename) {
        this.entries.get(0).filename = filename;
        this.entries.add(0, new Entry());
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return "Invalid " + String.valueOf(this.entries.get(this.entries.size() - 1)) + ": " + this.message;
    }

    public static ChainedJsonException forException(final Exception e) {
        if (e instanceof ChainedJsonException) {
            ChainedJsonException chainedJsonException = (ChainedJsonException) e;
            return chainedJsonException;
        }
        String message = e.getMessage();
        if (e instanceof FileNotFoundException) {
            message = "File not found";
        }
        return new ChainedJsonException(message, e);
    }

    /* loaded from: client (1).jar:net/minecraft/server/ChainedJsonException$Entry.class */
    public static class Entry {
        private String filename;
        private final List<String> jsonKeys = new ArrayList();

        private Entry() {
        }

        private void addJsonKey(final String name) {
            this.jsonKeys.add(0, name);
        }

        public String getFilename() {
            return this.filename;
        }

        public String getJsonKeys() {
            return StringUtils.join(this.jsonKeys, "->");
        }

        public String toString() {
            if (this.filename != null) {
                if (this.jsonKeys.isEmpty()) {
                    return this.filename;
                }
                return this.filename + " " + getJsonKeys();
            } else if (this.jsonKeys.isEmpty()) {
                return "(Unknown file)";
            } else {
                return "(Unknown file) " + getJsonKeys();
            }
        }
    }
}
