package net.minecraft.util;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringEscapeUtils;

/* loaded from: client (1).jar:net/minecraft/util/CsvOutput.class */
public class CsvOutput {
    private static final String LINE_SEPARATOR = "\r\n";
    private static final String FIELD_SEPARATOR = ",";
    private final Writer output;
    private final int columnCount;

    private CsvOutput(final Writer output, final List<String> headers) throws IOException {
        this.output = output;
        this.columnCount = headers.size();
        writeLine(headers.stream());
    }

    public static Builder builder() {
        return new Builder();
    }

    public void writeRow(final Object... values) throws IOException {
        if (values.length != this.columnCount) {
            throw new IllegalArgumentException("Invalid number of columns, expected " + this.columnCount + ", but got " + values.length);
        }
        writeLine(Stream.of(values));
    }

    private void writeLine(final Stream<? extends Object> values) throws IOException {
        this.output.write(((String) values.map(CsvOutput::getStringValue).collect(Collectors.joining(FIELD_SEPARATOR))) + "\r\n");
    }

    private static String getStringValue(final Object value) {
        return StringEscapeUtils.escapeCsv(value != null ? value.toString() : "[null]");
    }

    /* loaded from: client (1).jar:net/minecraft/util/CsvOutput$Builder.class */
    public static class Builder {
        private final List<String> headers = new ArrayList();

        public Builder addColumn(final String header) {
            this.headers.add(header);
            return this;
        }

        public CsvOutput build(final Writer writer) throws IOException {
            return new CsvOutput(writer, this.headers);
        }
    }
}
