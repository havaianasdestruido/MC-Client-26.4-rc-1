package net.minecraft.util.parsing.packrat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/ErrorCollector.class */
public interface ErrorCollector {
    public static final ErrorCollector NOP = new ErrorCollector() { // from class: net.minecraft.util.parsing.packrat.ErrorCollector.1
        @Override // net.minecraft.util.parsing.packrat.ErrorCollector
        public void store(final int cursor, final Suggestion suggestion, final Object reason) {
        }

        @Override // net.minecraft.util.parsing.packrat.ErrorCollector
        public void finish(final int finalCursor) {
        }
    };

    void store(int cursor, Suggestion suggestion, Object reason);

    void finish(int finalCursor);

    default void store(final int cursor, final Object reason) {
        store(cursor, Suggestion.EMPTY, reason);
    }

    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/ErrorCollector$LongestOnly.class */
    public static class LongestOnly implements ErrorCollector {
        private int nextErrorEntry;
        private MutableErrorEntry[] entries = new MutableErrorEntry[16];
        private int lastCursor = -1;

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/ErrorCollector$LongestOnly$MutableErrorEntry.class */
        public static class MutableErrorEntry {
            private Suggestion suggestions = Suggestion.EMPTY;
            private Object reason = "empty";

            private MutableErrorEntry() {
            }
        }

        private void discardErrorsFromShorterParse(final int cursor) {
            if (cursor > this.lastCursor) {
                this.lastCursor = cursor;
                this.nextErrorEntry = 0;
            }
        }

        @Override // net.minecraft.util.parsing.packrat.ErrorCollector
        public void finish(final int finalCursor) {
            discardErrorsFromShorterParse(finalCursor);
        }

        @Override // net.minecraft.util.parsing.packrat.ErrorCollector
        public void store(final int cursor, final Suggestion suggestions, final Object reason) {
            discardErrorsFromShorterParse(cursor);
            if (cursor == this.lastCursor) {
                addErrorEntry(suggestions, reason);
            }
        }

        private void addErrorEntry(final Suggestion suggestions, final Object reason) {
            int currentSize = this.entries.length;
            if (this.nextErrorEntry >= currentSize) {
                int newSize = Util.growByHalf(currentSize, this.nextErrorEntry + 1);
                MutableErrorEntry[] newEntries = new MutableErrorEntry[newSize];
                System.arraycopy(this.entries, 0, newEntries, 0, currentSize);
                this.entries = newEntries;
            }
            int entryIndex = this.nextErrorEntry;
            this.nextErrorEntry = entryIndex + 1;
            MutableErrorEntry entry = this.entries[entryIndex];
            if (entry == null) {
                entry = new MutableErrorEntry();
                this.entries[entryIndex] = entry;
            }
            entry.suggestions = suggestions;
            entry.reason = reason;
        }

        public List<ErrorEntry> entries() {
            int errorCount = this.nextErrorEntry;
            if (errorCount == 0) {
                return List.of();
            }
            List<ErrorEntry> result = new ArrayList<>(errorCount);
            for (int i = 0; i < errorCount; i++) {
                MutableErrorEntry entry = this.entries[i];
                result.add(new ErrorEntry(this.lastCursor, entry.suggestions, entry.reason));
            }
            return result;
        }

        public int cursor() {
            return this.lastCursor;
        }
    }
}
