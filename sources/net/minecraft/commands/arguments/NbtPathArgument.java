package net.minecraft.commands.arguments;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument.class */
public class NbtPathArgument implements SerializableArgument.ContextFree<NbtPath> {
    public static final NbtPathArgument INSTANCE = new NbtPathArgument();
    public static final SerializableArgument.Type<NbtPathArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("foo", "foo.bar", "foo[0]", "[0]", "[]", "{foo:bar}");
    public static final SimpleCommandExceptionType ERROR_INVALID_NODE = new SimpleCommandExceptionType(Component.translatable("arguments.nbtpath.node.invalid"));
    public static final SimpleCommandExceptionType ERROR_DATA_TOO_DEEP = new SimpleCommandExceptionType(Component.translatable("arguments.nbtpath.too_deep"));
    public static final DynamicCommandExceptionType ERROR_NOTHING_FOUND = new DynamicCommandExceptionType(path -> {
        return Component.translatableEscape("arguments.nbtpath.nothing_found", path);
    });
    private static final DynamicCommandExceptionType ERROR_EXPECTED_LIST = new DynamicCommandExceptionType(node -> {
        return Component.translatableEscape("commands.data.modify.expected_list", node);
    });
    private static final DynamicCommandExceptionType ERROR_INVALID_INDEX = new DynamicCommandExceptionType(node -> {
        return Component.translatableEscape("commands.data.modify.invalid_index", node);
    });
    private static final char INDEX_MATCH_START = '[';
    private static final char INDEX_MATCH_END = ']';
    private static final char KEY_MATCH_START = '{';
    private static final char KEY_MATCH_END = '}';
    private static final char QUOTED_KEY_START = '\"';
    private static final char SINGLE_QUOTED_KEY_START = '\'';

    private NbtPathArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<NbtPathArgument> type() {
        return TYPE;
    }

    public static ArgumentType<NbtPath> nbtPath() {
        return INSTANCE.toBrigadier();
    }

    public static NbtPath getPath(final CommandContext<?> context, final String name) {
        return (NbtPath) context.getArgument(name, NbtPath.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public NbtPath parse(final StringReader reader) throws CommandSyntaxException {
        char next;
        List<Node> nodes = new ArrayList<>();
        int start = reader.getCursor();
        Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
        boolean firstNode = true;
        while (reader.canRead() && reader.peek() != ' ') {
            Node node = parseNode(reader, firstNode);
            nodes.add(node);
            object2IntOpenHashMap.put(node, reader.getCursor() - start);
            firstNode = false;
            if (reader.canRead() && (next = reader.peek()) != ' ' && next != '[' && next != KEY_MATCH_START) {
                reader.expect('.');
            }
        }
        return new NbtPath(reader.getString().substring(start, reader.getCursor()), (Node[]) nodes.toArray(new Node[0]), object2IntOpenHashMap);
    }

    private static Node parseNode(final StringReader reader, final boolean firstNode) throws CommandSyntaxException {
        switch (reader.peek()) {
            case '\"':
            case '\'':
                return readObjectNode(reader, reader.readString());
            case '[':
                reader.skip();
                int next = reader.peek();
                if (next == KEY_MATCH_START) {
                    CompoundTag pattern = TagParser.parseCompoundAsArgument(reader);
                    reader.expect(']');
                    return new MatchElementNode(pattern);
                } else if (next == 93) {
                    reader.skip();
                    return AllElementsNode.INSTANCE;
                } else {
                    int index = reader.readInt();
                    reader.expect(']');
                    return new IndexedElementNode(index);
                }
            case KEY_MATCH_START /* 123 */:
                if (!firstNode) {
                    throw ERROR_INVALID_NODE.createWithContext(reader);
                }
                CompoundTag pattern2 = TagParser.parseCompoundAsArgument(reader);
                return new MatchRootObjectNode(pattern2);
            default:
                return readObjectNode(reader, readUnquotedName(reader));
        }
    }

    private static Node readObjectNode(final StringReader reader, final String name) throws CommandSyntaxException {
        if (name.isEmpty()) {
            throw ERROR_INVALID_NODE.createWithContext(reader);
        }
        if (reader.canRead() && reader.peek() == KEY_MATCH_START) {
            CompoundTag pattern = TagParser.parseCompoundAsArgument(reader);
            return new MatchObjectNode(name, pattern);
        }
        return new CompoundChildNode(name);
    }

    private static String readUnquotedName(final StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && isAllowedInUnquotedName(reader.peek())) {
            reader.skip();
        }
        if (reader.getCursor() == start) {
            throw ERROR_INVALID_NODE.createWithContext(reader);
        }
        return reader.getString().substring(start, reader.getCursor());
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static boolean isAllowedInUnquotedName(final char c) {
        return (c == ' ' || c == '\"' || c == '\'' || c == '[' || c == ']' || c == '.' || c == KEY_MATCH_START || c == KEY_MATCH_END) ? false : true;
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$NbtPath.class */
    public static class NbtPath {
        private final String original;
        private final Object2IntMap<Node> nodeToOriginalPosition;
        private final Node[] nodes;
        public static final Codec<NbtPath> CODEC = Codec.STRING.comapFlatMap(string -> {
            try {
                NbtPath parsed = NbtPathArgument.INSTANCE.parse(new StringReader(string));
                return DataResult.success(parsed);
            } catch (CommandSyntaxException e) {
                return DataResult.error(() -> {
                    return "Failed to parse path " + string + ": " + e.getMessage();
                });
            }
        }, (v0) -> {
            return v0.asString();
        });

        public static NbtPath of(final String string) throws CommandSyntaxException {
            return NbtPathArgument.INSTANCE.parse(new StringReader(string));
        }

        public NbtPath(final String original, final Node[] nodes, final Object2IntMap<Node> nodeToOriginalPosition) {
            this.original = original;
            this.nodes = nodes;
            this.nodeToOriginalPosition = nodeToOriginalPosition;
        }

        public List<Tag> get(final Tag tag) throws CommandSyntaxException {
            Node[] nodeArr;
            List<Tag> result = Collections.singletonList(tag);
            for (Node node : this.nodes) {
                result = node.get(result);
                if (result.isEmpty()) {
                    throw createNotFoundException(node);
                }
            }
            return result;
        }

        public int countMatching(final Tag tag) {
            Node[] nodeArr;
            List<Tag> result = Collections.singletonList(tag);
            for (Node node : this.nodes) {
                result = node.get(result);
                if (result.isEmpty()) {
                    return 0;
                }
            }
            return result.size();
        }

        private List<Tag> getOrCreateParents(final Tag tag) throws CommandSyntaxException {
            List<Tag> result = Collections.singletonList(tag);
            for (int i = 0; i < this.nodes.length - 1; i++) {
                Node node = this.nodes[i];
                int next = i + 1;
                Node node2 = this.nodes[next];
                Objects.requireNonNull(node2);
                result = node.getOrCreate(result, this::createPreferredParentTag);
                if (result.isEmpty()) {
                    throw createNotFoundException(node);
                }
            }
            return result;
        }

        public List<Tag> getOrCreate(final Tag tag, final Supplier<Tag> newTagValue) throws CommandSyntaxException {
            List<Tag> result = getOrCreateParents(tag);
            Node lastNode = this.nodes[this.nodes.length - 1];
            return lastNode.getOrCreate(result, newTagValue);
        }

        private static int apply(final List<Tag> targets, final Function<Tag, Integer> operation) {
            return ((Integer) targets.stream().map(operation).reduce(0, a, b -> {
                return Integer.valueOf(a.intValue() + b.intValue());
            })).intValue();
        }

        public static boolean isTooDeep(final Tag tag, final int depth) {
            if (depth >= 512) {
                return true;
            }
            if (tag instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) tag;
                for (Tag child : compound.values()) {
                    if (isTooDeep(child, depth + 1)) {
                        return true;
                    }
                }
                return false;
            } else if (tag instanceof ListTag) {
                ListTag list = (ListTag) tag;
                Iterator<Tag> it = list.iterator();
                while (it.hasNext()) {
                    Tag listEntry = it.next();
                    if (isTooDeep(listEntry, depth + 1)) {
                        return true;
                    }
                }
                return false;
            } else {
                return false;
            }
        }

        public int set(final Tag tag, final Tag toAdd) throws CommandSyntaxException {
            if (isTooDeep(toAdd, estimatePathDepth())) {
                throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
            }
            Tag firstCopy = toAdd.copy();
            List<Tag> result = getOrCreateParents(tag);
            if (result.isEmpty()) {
                return 0;
            }
            Node lastNode = this.nodes[this.nodes.length - 1];
            MutableBoolean usedFirstCopy = new MutableBoolean(false);
            return apply(result, t -> {
                return Integer.valueOf(lastNode.setTag(t, () -> {
                    if (usedFirstCopy.isFalse()) {
                        usedFirstCopy.setTrue();
                        return firstCopy;
                    }
                    return firstCopy.copy();
                }));
            });
        }

        private int estimatePathDepth() {
            return this.nodes.length;
        }

        public int insert(final int index, final CompoundTag target, final List<Tag> toInsert) throws CommandSyntaxException {
            Tag copy;
            List<Tag> toInsertCopy = new ArrayList<>(toInsert.size());
            for (Tag tag : toInsert) {
                Tag copy2 = tag.copy();
                toInsertCopy.add(copy2);
                if (isTooDeep(copy2, estimatePathDepth())) {
                    throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                }
            }
            Collection<Tag> targets = getOrCreate(target, ListTag::new);
            int modifiedCount = 0;
            boolean usedFirst = false;
            for (Tag targetTag : targets) {
                if (!(targetTag instanceof CollectionTag)) {
                    throw NbtPathArgument.ERROR_EXPECTED_LIST.create(targetTag);
                }
                CollectionTag targetList = (CollectionTag) targetTag;
                boolean modified = false;
                int actualIndex = index < 0 ? targetList.size() + index + 1 : index;
                for (Tag sourceTag : toInsertCopy) {
                    int i = actualIndex;
                    if (usedFirst) {
                        try {
                            copy = sourceTag.copy();
                        } catch (IndexOutOfBoundsException e) {
                            throw NbtPathArgument.ERROR_INVALID_INDEX.create(Integer.valueOf(actualIndex));
                        }
                    } else {
                        copy = sourceTag;
                    }
                    if (targetList.addTag(i, copy)) {
                        actualIndex++;
                        modified = true;
                    }
                }
                usedFirst = true;
                modifiedCount += modified ? 1 : 0;
            }
            return modifiedCount;
        }

        public int remove(final Tag tag) {
            List<Tag> result = Collections.singletonList(tag);
            for (int i = 0; i < this.nodes.length - 1; i++) {
                result = this.nodes[i].get(result);
            }
            Node lastNode = this.nodes[this.nodes.length - 1];
            Objects.requireNonNull(lastNode);
            return apply(result, this::removeTag);
        }

        private CommandSyntaxException createNotFoundException(final Node node) {
            int index = this.nodeToOriginalPosition.getInt(node);
            return NbtPathArgument.ERROR_NOTHING_FOUND.create(this.original.substring(0, index));
        }

        public String toString() {
            return this.original;
        }

        public String asString() {
            return this.original;
        }
    }

    private static Predicate<Tag> createTagPredicate(final CompoundTag pattern) {
        return tag -> {
            return NbtUtils.compareNbt(pattern, tag, true);
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$Node.class */
    public interface Node {
        void getTag(Tag parent, final List<Tag> output);

        void getOrCreateTag(Tag parent, Supplier<Tag> child, final List<Tag> output);

        Tag createPreferredParentTag();

        int setTag(Tag parent, Supplier<Tag> toAdd);

        int removeTag(Tag parent);

        default List<Tag> get(final List<Tag> tags) {
            return collect(tags, this::getTag);
        }

        default List<Tag> getOrCreate(final List<Tag> tags, final Supplier<Tag> child) {
            return collect(tags, tag, output -> {
                getOrCreateTag(tag, child, output);
            });
        }

        default List<Tag> collect(final List<Tag> tags, final BiConsumer<Tag, List<Tag>> collector) {
            List<Tag> result = new ArrayList<>();
            for (Tag tag : tags) {
                collector.accept(tag, result);
            }
            return result;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$CompoundChildNode.class */
    public static class CompoundChildNode implements Node {
        private final String name;

        public CompoundChildNode(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getTag(final Tag parent, final List<Tag> output) {
            if (parent instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag) parent;
                Tag result = compoundTag.get(this.name);
                if (result != null) {
                    output.add(result);
                }
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getOrCreateTag(final Tag parent, final Supplier<Tag> child, final List<Tag> output) {
            Tag result;
            if (parent instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) parent;
                if (compound.contains(this.name)) {
                    result = compound.get(this.name);
                } else {
                    result = child.get();
                    compound.put(this.name, result);
                }
                output.add(result);
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int setTag(final Tag parent, final Supplier<Tag> toAdd) {
            if (parent instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) parent;
                Tag newValue = toAdd.get();
                Tag previousValue = compound.put(this.name, newValue);
                if (!newValue.equals(previousValue)) {
                    return 1;
                }
                return 0;
            }
            return 0;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int removeTag(final Tag parent) {
            if (parent instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) parent;
                if (compound.contains(this.name)) {
                    compound.remove(this.name);
                    return 1;
                }
                return 0;
            }
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$IndexedElementNode.class */
    public static class IndexedElementNode implements Node {
        private final int index;

        public IndexedElementNode(final int index) {
            this.index = index;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getTag(final Tag parent, final List<Tag> output) {
            if (parent instanceof CollectionTag) {
                CollectionTag list = (CollectionTag) parent;
                int size = list.size();
                int actualIndex = this.index < 0 ? size + this.index : this.index;
                if (0 <= actualIndex && actualIndex < size) {
                    output.add(list.get(actualIndex));
                }
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getOrCreateTag(final Tag parent, final Supplier<Tag> child, final List<Tag> output) {
            getTag(parent, output);
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int setTag(final Tag parent, final Supplier<Tag> toAdd) {
            if (parent instanceof CollectionTag) {
                CollectionTag list = (CollectionTag) parent;
                int size = list.size();
                int actualIndex = this.index < 0 ? size + this.index : this.index;
                if (0 <= actualIndex && actualIndex < size) {
                    Tag previousValue = list.get(actualIndex);
                    Tag newValue = toAdd.get();
                    if (!newValue.equals(previousValue) && list.setTag(actualIndex, newValue)) {
                        return 1;
                    }
                    return 0;
                }
                return 0;
            }
            return 0;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int removeTag(final Tag parent) {
            if (parent instanceof CollectionTag) {
                CollectionTag list = (CollectionTag) parent;
                int size = list.size();
                int actualIndex = this.index < 0 ? size + this.index : this.index;
                if (0 <= actualIndex && actualIndex < size) {
                    list.remove(actualIndex);
                    return 1;
                }
                return 0;
            }
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$MatchElementNode.class */
    public static class MatchElementNode implements Node {
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;

        public MatchElementNode(final CompoundTag pattern) {
            this.pattern = pattern;
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getTag(final Tag parent, final List<Tag> output) {
            if (parent instanceof ListTag) {
                ListTag list = (ListTag) parent;
                Stream<Tag> filter = list.stream().filter(this.predicate);
                Objects.requireNonNull(output);
                filter.forEach((v1) -> {
                    r1.add(v1);
                });
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getOrCreateTag(final Tag parent, final Supplier<Tag> child, final List<Tag> output) {
            MutableBoolean foundAnything = new MutableBoolean();
            if (parent instanceof ListTag) {
                ListTag list = (ListTag) parent;
                list.stream().filter(this.predicate).forEach(t -> {
                    output.add(t);
                    foundAnything.setTrue();
                });
                if (foundAnything.isFalse()) {
                    CompoundTag newTag = this.pattern.copy();
                    list.add(newTag);
                    output.add(newTag);
                }
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int setTag(final Tag parent, final Supplier<Tag> toAdd) {
            int changedCount = 0;
            if (parent instanceof ListTag) {
                ListTag list = (ListTag) parent;
                int size = list.size();
                if (size == 0) {
                    list.add(toAdd.get());
                    changedCount = 0 + 1;
                } else {
                    for (int i = 0; i < size; i++) {
                        Tag currentValue = list.get(i);
                        if (this.predicate.test(currentValue)) {
                            Tag newValue = toAdd.get();
                            if (!newValue.equals(currentValue) && list.setTag(i, newValue)) {
                                changedCount++;
                            }
                        }
                    }
                }
            }
            return changedCount;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int removeTag(final Tag parent) {
            int changedCount = 0;
            if (parent instanceof ListTag) {
                ListTag list = (ListTag) parent;
                for (int i = list.size() - 1; i >= 0; i--) {
                    if (this.predicate.test(list.get(i))) {
                        list.remove(i);
                        changedCount++;
                    }
                }
            }
            return changedCount;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$AllElementsNode.class */
    public static class AllElementsNode implements Node {
        public static final AllElementsNode INSTANCE = new AllElementsNode();

        private AllElementsNode() {
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getTag(final Tag parent, final List<Tag> output) {
            if (parent instanceof CollectionTag) {
                CollectionTag collection = (CollectionTag) parent;
                Iterables.addAll(output, collection);
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getOrCreateTag(final Tag parent, final Supplier<Tag> child, final List<Tag> output) {
            if (parent instanceof CollectionTag) {
                CollectionTag list = (CollectionTag) parent;
                if (list.isEmpty()) {
                    Tag result = child.get();
                    if (list.addTag(0, result)) {
                        output.add(result);
                        return;
                    }
                    return;
                }
                Iterables.addAll(output, list);
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int setTag(final Tag parent, final Supplier<Tag> toAdd) {
            if (parent instanceof CollectionTag) {
                CollectionTag list = (CollectionTag) parent;
                int size = list.size();
                if (size == 0) {
                    list.addTag(0, toAdd.get());
                    return 1;
                }
                Tag newValue = toAdd.get();
                Stream<Tag> stream = list.stream();
                Objects.requireNonNull(newValue);
                int changedCount = size - ((int) stream.filter((v1) -> {
                    return r2.equals(v1);
                }).count());
                if (changedCount == 0) {
                    return 0;
                }
                list.clear();
                if (!list.addTag(0, newValue)) {
                    return 0;
                }
                for (int i = 1; i < size; i++) {
                    list.addTag(i, toAdd.get());
                }
                return changedCount;
            }
            return 0;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int removeTag(final Tag parent) {
            CollectionTag list;
            int size;
            if ((parent instanceof CollectionTag) && (size = (list = (CollectionTag) parent).size()) > 0) {
                list.clear();
                return size;
            }
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$MatchObjectNode.class */
    public static class MatchObjectNode implements Node {
        private final String name;
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;

        public MatchObjectNode(final String name, final CompoundTag pattern) {
            this.name = name;
            this.pattern = pattern;
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getTag(final Tag parent, final List<Tag> output) {
            if (parent instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag) parent;
                Tag result = compoundTag.get(this.name);
                if (this.predicate.test(result)) {
                    output.add(result);
                }
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getOrCreateTag(final Tag parent, final Supplier<Tag> child, final List<Tag> output) {
            if (parent instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) parent;
                Tag result = compound.get(this.name);
                if (result == null) {
                    Tag result2 = this.pattern.copy();
                    compound.put(this.name, result2);
                    output.add(result2);
                } else if (this.predicate.test(result)) {
                    output.add(result);
                }
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int setTag(final Tag parent, final Supplier<Tag> toAdd) {
            if (parent instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) parent;
                Tag currentValue = compound.get(this.name);
                if (this.predicate.test(currentValue)) {
                    Tag newValue = toAdd.get();
                    if (!newValue.equals(currentValue)) {
                        compound.put(this.name, newValue);
                        return 1;
                    }
                    return 0;
                }
                return 0;
            }
            return 0;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int removeTag(final Tag parent) {
            if (parent instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) parent;
                Tag current = compound.get(this.name);
                if (this.predicate.test(current)) {
                    compound.remove(this.name);
                    return 1;
                }
                return 0;
            }
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/NbtPathArgument$MatchRootObjectNode.class */
    public static class MatchRootObjectNode implements Node {
        private final Predicate<Tag> predicate;

        public MatchRootObjectNode(final CompoundTag pattern) {
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getTag(final Tag self, final List<Tag> output) {
            if ((self instanceof CompoundTag) && this.predicate.test(self)) {
                output.add(self);
            }
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public void getOrCreateTag(final Tag self, final Supplier<Tag> child, final List<Tag> output) {
            getTag(self, output);
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int setTag(final Tag parent, final Supplier<Tag> toAdd) {
            return 0;
        }

        @Override // net.minecraft.commands.arguments.NbtPathArgument.Node
        public int removeTag(final Tag parent) {
            return 0;
        }
    }
}
