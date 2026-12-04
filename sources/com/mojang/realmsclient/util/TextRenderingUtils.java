package com.mojang.realmsclient.util;

import com.google.common.annotations.VisibleForTesting;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/TextRenderingUtils.class */
public class TextRenderingUtils {
    private TextRenderingUtils() {
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/util/TextRenderingUtils$Line.class */
    public static class Line {
        public final List<LineSegment> segments;

        public Line(final LineSegment... segments) {
            this(Arrays.asList(segments));
        }

        public Line(final List<LineSegment> segments) {
            this.segments = segments;
        }

        public String toString() {
            return "Line{segments=" + String.valueOf(this.segments) + "}";
        }

        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            Line line = (Line) o;
            return Objects.equals(this.segments, line.segments);
        }

        public int hashCode() {
            return Objects.hash(this.segments);
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/util/TextRenderingUtils$LineSegment.class */
    public static class LineSegment {
        private final String fullText;
        private final String linkTitle;
        private final URI linkUrl;

        private LineSegment(final String fullText) {
            this.fullText = fullText;
            this.linkTitle = null;
            this.linkUrl = null;
        }

        private LineSegment(final String fullText, final String linkTitle, final URI linkUrl) {
            this.fullText = fullText;
            this.linkTitle = linkTitle;
            this.linkUrl = linkUrl;
        }

        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            LineSegment segment = (LineSegment) o;
            return Objects.equals(this.fullText, segment.fullText) && Objects.equals(this.linkTitle, segment.linkTitle) && Objects.equals(this.linkUrl, segment.linkUrl);
        }

        public int hashCode() {
            return Objects.hash(this.fullText, this.linkTitle, this.linkUrl);
        }

        public String toString() {
            return "Segment{fullText='" + this.fullText + "', linkTitle='" + this.linkTitle + "', linkUrl='" + String.valueOf(this.linkUrl) + "'}";
        }

        public String renderedText() {
            return isLink() ? this.linkTitle : this.fullText;
        }

        public boolean isLink() {
            return this.linkTitle != null;
        }

        public URI getLinkUrl() {
            if (!isLink()) {
                throw new IllegalStateException("Not a link: " + String.valueOf(this));
            }
            return this.linkUrl;
        }

        public static LineSegment link(final String linkTitle, final URI linkUrl) {
            return new LineSegment(null, linkTitle, linkUrl);
        }

        @VisibleForTesting
        protected static LineSegment text(final String fullText) {
            return new LineSegment(fullText);
        }
    }

    @VisibleForTesting
    protected static List<String> lineBreak(final String text) {
        return Arrays.asList(text.split("\\n"));
    }

    public static List<Line> decompose(final String text, final LineSegment... links) {
        return decompose(text, Arrays.asList(links));
    }

    private static List<Line> decompose(final String text, final List<LineSegment> links) {
        List<String> brokenLines = lineBreak(text);
        return insertLinks(brokenLines, links);
    }

    private static List<Line> insertLinks(final List<String> lines, final List<LineSegment> links) {
        int linkCount = 0;
        List<Line> processedLines = new ArrayList<>();
        for (String line : lines) {
            List<LineSegment> segments = new ArrayList<>();
            List<String> parts = split(line, "%link");
            for (String part : parts) {
                if ("%link".equals(part)) {
                    int i = linkCount;
                    linkCount++;
                    segments.add(links.get(i));
                } else {
                    segments.add(LineSegment.text(part));
                }
            }
            processedLines.add(new Line(segments));
        }
        return processedLines;
    }

    public static List<String> split(final String line, final String delimiter) {
        int searchStart;
        if (delimiter.isEmpty()) {
            throw new IllegalArgumentException("Delimiter cannot be the empty string");
        }
        List<String> parts = new ArrayList<>();
        int i = 0;
        while (true) {
            searchStart = i;
            int matchIndex = line.indexOf(delimiter, searchStart);
            if (matchIndex == -1) {
                break;
            }
            if (matchIndex > searchStart) {
                parts.add(line.substring(searchStart, matchIndex));
            }
            parts.add(delimiter);
            i = matchIndex + delimiter.length();
        }
        if (searchStart < line.length()) {
            parts.add(line.substring(searchStart));
        }
        return parts;
    }
}
