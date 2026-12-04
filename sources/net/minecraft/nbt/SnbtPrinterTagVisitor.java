package net.minecraft.nbt;

import com.google.common.base.Strings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/nbt/SnbtPrinterTagVisitor.class */
public class SnbtPrinterTagVisitor implements TagVisitor {
    private static final Map<String, List<String>> KEY_ORDER = Map.of("{}", List.of(SharedConstants.DATA_VERSION_TAG, StructureBlockEntity.AUTHOR_TAG, StructureTemplate.SIZE_TAG, "data", StructureTemplate.ENTITIES_TAG, StructureTemplate.PALETTE_TAG, StructureTemplate.PALETTE_LIST_TAG), "{}.data.[].{}", List.of("pos", StructureTemplate.BLOCK_TAG_STATE, "nbt"), "{}.entities.[].{}", List.of(StructureTemplate.ENTITY_TAG_BLOCKPOS, "pos"));
    private static final Set<String> NO_INDENTATION = Set.of("{}.size.[]", "{}.data.[].{}", "{}.palette.[].{}", "{}.entities.[].{}");
    private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
    private static final String NAME_VALUE_SEPARATOR = String.valueOf(':');
    private static final String ELEMENT_SEPARATOR = String.valueOf(',');
    private static final String LIST_OPEN = "[";
    private static final String LIST_CLOSE = "]";
    private static final String LIST_TYPE_SEPARATOR = ";";
    private static final String ELEMENT_SPACING = " ";
    private static final String STRUCT_OPEN = "{";
    private static final String STRUCT_CLOSE = "}";
    private static final String NEWLINE = "\n";
    private final String indentation;
    private final int depth;
    private final List<String> path;
    private String result;

    public SnbtPrinterTagVisitor() {
        this("    ", 0, new ArrayList());
    }

    public SnbtPrinterTagVisitor(final String indentation, final int depth, final List<String> path) {
        this.result = LocalTime.ROOT_LOCALE;
        this.indentation = indentation;
        this.depth = depth;
        this.path = path;
    }

    public String visit(final Tag tag) {
        tag.accept(this);
        return this.result;
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitString(final StringTag tag) {
        this.result = StringTag.quoteAndEscape(tag.value());
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitByte(final ByteTag tag) {
        this.result = tag.value() + "b";
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitShort(final ShortTag tag) {
        this.result = tag.value() + "s";
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitInt(final IntTag tag) {
        this.result = String.valueOf(tag.value());
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitLong(final LongTag tag) {
        this.result = tag.value() + "L";
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitFloat(final FloatTag tag) {
        this.result = tag.value() + "f";
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitDouble(final DoubleTag tag) {
        this.result = tag.value() + "d";
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitByteArray(final ByteArrayTag tag) {
        StringBuilder builder = new StringBuilder(LIST_OPEN).append("B").append(LIST_TYPE_SEPARATOR);
        byte[] data = tag.getAsByteArray();
        for (int i = 0; i < data.length; i++) {
            builder.append(ELEMENT_SPACING).append((int) data[i]).append("B");
            if (i != data.length - 1) {
                builder.append(ELEMENT_SEPARATOR);
            }
        }
        builder.append(LIST_CLOSE);
        this.result = builder.toString();
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitIntArray(final IntArrayTag tag) {
        StringBuilder builder = new StringBuilder(LIST_OPEN).append("I").append(LIST_TYPE_SEPARATOR);
        int[] data = tag.getAsIntArray();
        for (int i = 0; i < data.length; i++) {
            builder.append(ELEMENT_SPACING).append(data[i]);
            if (i != data.length - 1) {
                builder.append(ELEMENT_SEPARATOR);
            }
        }
        builder.append(LIST_CLOSE);
        this.result = builder.toString();
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitLongArray(final LongArrayTag tag) {
        StringBuilder builder = new StringBuilder(LIST_OPEN).append("L").append(LIST_TYPE_SEPARATOR);
        long[] data = tag.getAsLongArray();
        for (int i = 0; i < data.length; i++) {
            builder.append(ELEMENT_SPACING).append(data[i]).append("L");
            if (i != data.length - 1) {
                builder.append(ELEMENT_SEPARATOR);
            }
        }
        builder.append(LIST_CLOSE);
        this.result = builder.toString();
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitList(final ListTag tag) {
        if (tag.isEmpty()) {
            this.result = "[]";
            return;
        }
        StringBuilder builder = new StringBuilder(LIST_OPEN);
        pushPath("[]");
        String indentation = NO_INDENTATION.contains(pathString()) ? LocalTime.ROOT_LOCALE : this.indentation;
        if (!indentation.isEmpty()) {
            builder.append("\n");
        }
        for (int i = 0; i < tag.size(); i++) {
            builder.append(Strings.repeat(indentation, this.depth + 1));
            builder.append(new SnbtPrinterTagVisitor(indentation, this.depth + 1, this.path).visit(tag.get(i)));
            if (i != tag.size() - 1) {
                builder.append(ELEMENT_SEPARATOR).append(indentation.isEmpty() ? ELEMENT_SPACING : "\n");
            }
        }
        if (!indentation.isEmpty()) {
            builder.append("\n").append(Strings.repeat(indentation, this.depth));
        }
        builder.append(LIST_CLOSE);
        this.result = builder.toString();
        popPath();
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitCompound(final CompoundTag tag) {
        if (tag.isEmpty()) {
            this.result = "{}";
            return;
        }
        StringBuilder builder = new StringBuilder(STRUCT_OPEN);
        pushPath("{}");
        String indentation = NO_INDENTATION.contains(pathString()) ? LocalTime.ROOT_LOCALE : this.indentation;
        if (!indentation.isEmpty()) {
            builder.append("\n");
        }
        Collection<String> keys = getKeys(tag);
        Iterator<String> iterator = keys.iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            Tag value = tag.get(key);
            pushPath(key);
            builder.append(Strings.repeat(indentation, this.depth + 1)).append(handleEscapePretty(key)).append(NAME_VALUE_SEPARATOR).append(ELEMENT_SPACING).append(new SnbtPrinterTagVisitor(indentation, this.depth + 1, this.path).visit(value));
            popPath();
            if (iterator.hasNext()) {
                builder.append(ELEMENT_SEPARATOR).append(indentation.isEmpty() ? ELEMENT_SPACING : "\n");
            }
        }
        if (!indentation.isEmpty()) {
            builder.append("\n").append(Strings.repeat(indentation, this.depth));
        }
        builder.append(STRUCT_CLOSE);
        this.result = builder.toString();
        popPath();
    }

    private void popPath() {
        this.path.remove(this.path.size() - 1);
    }

    private void pushPath(final String e) {
        this.path.add(e);
    }

    protected List<String> getKeys(final CompoundTag tag) {
        HashSet hashSet = new HashSet(tag.keySet());
        List<String> strings = new ArrayList<>();
        List<String> order = KEY_ORDER.get(pathString());
        if (order != null) {
            for (String key : order) {
                if (hashSet.remove(key)) {
                    strings.add(key);
                }
            }
            if (!hashSet.isEmpty()) {
                Stream sorted = hashSet.stream().sorted();
                Objects.requireNonNull(strings);
                sorted.forEach((v1) -> {
                    r1.add(v1);
                });
            }
        } else {
            strings.addAll(hashSet);
            Collections.sort(strings);
        }
        return strings;
    }

    public String pathString() {
        return String.join(".", this.path);
    }

    protected static String handleEscapePretty(final String input) {
        if (SIMPLE_VALUE.matcher(input).matches()) {
            return input;
        }
        return StringTag.quoteAndEscape(input);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitEnd(final EndTag tag) {
    }
}
