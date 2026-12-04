package net.minecraft.nbt;

import com.google.common.collect.ImmutableMap;
import com.google.common.primitives.UnsignedBytes;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.chars.CharList;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.runtime.SwitchBootstraps;
import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.network.chat.Component;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.Dictionary;
import net.minecraft.util.parsing.packrat.NamedRule;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.util.parsing.packrat.Term;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;
import net.minecraft.util.parsing.packrat.commands.Grammar;
import net.minecraft.util.parsing.packrat.commands.GreedyPatternParseRule;
import net.minecraft.util.parsing.packrat.commands.GreedyPredicateParseRule;
import net.minecraft.util.parsing.packrat.commands.NumberRunParseRule;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;
import net.minecraft.util.parsing.packrat.commands.UnquotedStringParseRule;

/* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar.class */
public class SnbtGrammar {
    private static final DynamicCommandExceptionType ERROR_NUMBER_PARSE_FAILURE = new DynamicCommandExceptionType(message -> {
        return Component.translatableEscape("snbt.parser.number_parse_failure", message);
    });
    private static final DynamicCommandExceptionType ERROR_EXPECTED_HEX_ESCAPE = new DynamicCommandExceptionType(length -> {
        return Component.translatableEscape("snbt.parser.expected_hex_escape", length);
    });
    private static final DynamicCommandExceptionType ERROR_INVALID_CODEPOINT = new DynamicCommandExceptionType(codepoint -> {
        return Component.translatableEscape("snbt.parser.invalid_codepoint", codepoint);
    });
    private static final DynamicCommandExceptionType ERROR_NO_SUCH_OPERATION = new DynamicCommandExceptionType(operation -> {
        return Component.translatableEscape("snbt.parser.no_such_operation", operation);
    });
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_INTEGER_TYPE = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_integer_type")));
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_FLOAT_TYPE = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_float_type")));
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_NON_NEGATIVE_NUMBER = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_non_negative_number")));
    private static final DelayedException<CommandSyntaxException> ERROR_INVALID_CHARACTER_NAME = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.invalid_character_name")));
    private static final DelayedException<CommandSyntaxException> ERROR_INVALID_ARRAY_ELEMENT_TYPE = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.invalid_array_element_type")));
    private static final DelayedException<CommandSyntaxException> ERROR_INVALID_UNQUOTED_START = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.invalid_unquoted_start")));
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_UNQUOTED_STRING = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_unquoted_string")));
    private static final DelayedException<CommandSyntaxException> ERROR_INVALID_STRING_CONTENTS = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.invalid_string_contents")));
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_BINARY_NUMERAL = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_binary_numeral")));
    private static final DelayedException<CommandSyntaxException> ERROR_UNDESCORE_NOT_ALLOWED = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.underscore_not_allowed")));
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_DECIMAL_NUMERAL = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_decimal_numeral")));
    private static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_HEX_NUMERAL = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_hex_numeral")));
    private static final DelayedException<CommandSyntaxException> ERROR_EMPTY_KEY = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.empty_key")));
    private static final DelayedException<CommandSyntaxException> ERROR_LEADING_ZERO_NOT_ALLOWED = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.leading_zero_not_allowed")));
    private static final DelayedException<CommandSyntaxException> ERROR_INFINITY_NOT_ALLOWED = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.infinity_not_allowed")));
    private static final NumberRunParseRule<CommandParserState> BINARY_NUMERAL = new NumberRunParseRule<CommandParserState>(ERROR_EXPECTED_BINARY_NUMERAL, ERROR_UNDESCORE_NOT_ALLOWED) { // from class: net.minecraft.nbt.SnbtGrammar.1
        @Override // net.minecraft.util.parsing.packrat.commands.NumberRunParseRule
        protected boolean isAccepted(final char c) {
            switch (c) {
                case '0':
                case '1':
                case InputConstants.KEY_NUMPAD7 /* 95 */:
                    return true;
                default:
                    return false;
            }
        }
    };
    private static final NumberRunParseRule<CommandParserState> DECIMAL_NUMERAL = new NumberRunParseRule<CommandParserState>(ERROR_EXPECTED_DECIMAL_NUMERAL, ERROR_UNDESCORE_NOT_ALLOWED) { // from class: net.minecraft.nbt.SnbtGrammar.2
        @Override // net.minecraft.util.parsing.packrat.commands.NumberRunParseRule
        protected boolean isAccepted(final char c) {
            switch (c) {
                case '0':
                case '1':
                case '2':
                case '3':
                case '4':
                case '5':
                case '6':
                case '7':
                case '8':
                case InputConstants.KEY_CAPSLOCK /* 57 */:
                case InputConstants.KEY_NUMPAD7 /* 95 */:
                    return true;
                default:
                    return false;
            }
        }
    };
    private static final NumberRunParseRule<CommandParserState> HEX_NUMERAL = new NumberRunParseRule<CommandParserState>(ERROR_EXPECTED_HEX_NUMERAL, ERROR_UNDESCORE_NOT_ALLOWED) { // from class: net.minecraft.nbt.SnbtGrammar.3
        @Override // net.minecraft.util.parsing.packrat.commands.NumberRunParseRule
        protected boolean isAccepted(final char c) {
            switch (c) {
                case '0':
                case '1':
                case '2':
                case '3':
                case '4':
                case '5':
                case '6':
                case '7':
                case '8':
                case InputConstants.KEY_CAPSLOCK /* 57 */:
                case 'A':
                case 'B':
                case 'C':
                case 'D':
                case 'E':
                case 'F':
                case InputConstants.KEY_NUMPAD7 /* 95 */:
                case 'a':
                case 'b':
                case 'c':
                case 'd':
                case 'e':
                case 'f':
                    return true;
                case ':':
                case ';':
                case '<':
                case '=':
                case '>':
                case '?':
                case '@':
                case 'G':
                case 'H':
                case InputConstants.KEY_INSERT /* 73 */:
                case InputConstants.KEY_HOME /* 74 */:
                case InputConstants.KEY_PAGEUP /* 75 */:
                case InputConstants.KEY_DELETE /* 76 */:
                case InputConstants.KEY_END /* 77 */:
                case InputConstants.KEY_PAGEDOWN /* 78 */:
                case InputConstants.KEY_RIGHT /* 79 */:
                case 'P':
                case InputConstants.KEY_DOWN /* 81 */:
                case InputConstants.KEY_UP /* 82 */:
                case InputConstants.KEY_NUMLOCK /* 83 */:
                case 'T':
                case InputConstants.KEY_MULTIPLY /* 85 */:
                case 'V':
                case 'W':
                case InputConstants.KEY_NUMPADENTER /* 88 */:
                case InputConstants.KEY_NUMPAD1 /* 89 */:
                case 'Z':
                case '[':
                case InputConstants.KEY_NUMPAD4 /* 92 */:
                case ']':
                case '^':
                case InputConstants.KEY_NUMPAD8 /* 96 */:
                default:
                    return false;
            }
        }
    };
    private static final GreedyPredicateParseRule<CommandParserState> PLAIN_STRING_CHUNK = new GreedyPredicateParseRule<CommandParserState>(1, ERROR_INVALID_STRING_CONTENTS) { // from class: net.minecraft.nbt.SnbtGrammar.4
        @Override // net.minecraft.util.parsing.packrat.commands.GreedyPredicateParseRule
        protected boolean isAccepted(final char c) {
            switch (c) {
                case '\"':
                case '\'':
                case InputConstants.KEY_NUMPAD4 /* 92 */:
                    return false;
                default:
                    return true;
            }
        }
    };
    private static final StringReaderTerms.TerminalCharacters<CommandParserState> NUMBER_LOOKEAHEAD = new StringReaderTerms.TerminalCharacters<CommandParserState>(CharList.of()) { // from class: net.minecraft.nbt.SnbtGrammar.5
        @Override // net.minecraft.util.parsing.packrat.commands.StringReaderTerms.TerminalCharacters
        protected boolean isAccepted(final char c) {
            return SnbtGrammar.canStartNumber(c);
        }
    };
    private static final Pattern UNICODE_NAME = Pattern.compile("[-a-zA-Z0-9 ]+");

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$Base.class */
    public enum Base {
        BINARY,
        DECIMAL,
        HEX
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$SignedPrefix.class */
    public enum SignedPrefix {
        SIGNED,
        UNSIGNED
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$TypeSuffix.class */
    public enum TypeSuffix {
        FLOAT,
        DOUBLE,
        BYTE,
        SHORT,
        INT,
        LONG
    }

    private static DelayedException<CommandSyntaxException> createNumberParseError(final NumberFormatException ex) {
        return DelayedException.create(ERROR_NUMBER_PARSE_FAILURE, ex.getMessage());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$Sign.class */
    public enum Sign {
        PLUS,
        MINUS;

        public void append(final StringBuilder output) {
            if (this == MINUS) {
                output.append("-");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$IntegerSuffix.class */
    public static final class IntegerSuffix extends Record {
        private final SignedPrefix signed;
        private final TypeSuffix type;
        public static final IntegerSuffix EMPTY = new IntegerSuffix(null, null);

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.IntegerSuffix.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.IntegerSuffix.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.IntegerSuffix.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.IntegerSuffix.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.IntegerSuffix.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.IntegerSuffix.equals(java.lang.Object):boolean");
        }

        private IntegerSuffix(SignedPrefix signed, TypeSuffix type) {
            this.signed = signed;
            this.type = type;
        }

        public SignedPrefix signed() {
            return this.signed;
        }

        public TypeSuffix type() {
            return this.type;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$ArrayPrefix.class */
    public enum ArrayPrefix {
        BYTE(TypeSuffix.BYTE, new TypeSuffix[0]) { // from class: net.minecraft.nbt.SnbtGrammar.ArrayPrefix.1
            private static final ByteBuffer EMPTY_BUFFER = ByteBuffer.wrap(new byte[0]);

            @Override // net.minecraft.nbt.SnbtGrammar.ArrayPrefix
            public <T> T create(final DynamicOps<T> ops) {
                return (T) ops.createByteList(EMPTY_BUFFER);
            }

            @Override // net.minecraft.nbt.SnbtGrammar.ArrayPrefix
            public <T> T create(final DynamicOps<T> ops, final List<IntegerLiteral> entries, final ParseState<?> state) {
                ByteArrayList byteArrayList = new ByteArrayList();
                for (IntegerLiteral entry : entries) {
                    Number parsedNumber = buildNumber(entry, state);
                    if (parsedNumber == null) {
                        return null;
                    }
                    byteArrayList.add(parsedNumber.byteValue());
                }
                return (T) ops.createByteList(ByteBuffer.wrap(byteArrayList.toByteArray()));
            }
        },
        INT(TypeSuffix.INT, TypeSuffix.BYTE, TypeSuffix.SHORT) { // from class: net.minecraft.nbt.SnbtGrammar.ArrayPrefix.2
            @Override // net.minecraft.nbt.SnbtGrammar.ArrayPrefix
            public <T> T create(final DynamicOps<T> ops) {
                return (T) ops.createIntList(IntStream.empty());
            }

            @Override // net.minecraft.nbt.SnbtGrammar.ArrayPrefix
            public <T> T create(final DynamicOps<T> ops, final List<IntegerLiteral> entries, final ParseState<?> state) {
                IntStream.Builder result = IntStream.builder();
                for (IntegerLiteral entry : entries) {
                    Number parsedNumber = buildNumber(entry, state);
                    if (parsedNumber == null) {
                        return null;
                    }
                    result.add(parsedNumber.intValue());
                }
                return (T) ops.createIntList(result.build());
            }
        },
        LONG(TypeSuffix.LONG, TypeSuffix.BYTE, TypeSuffix.SHORT, TypeSuffix.INT) { // from class: net.minecraft.nbt.SnbtGrammar.ArrayPrefix.3
            @Override // net.minecraft.nbt.SnbtGrammar.ArrayPrefix
            public <T> T create(final DynamicOps<T> ops) {
                return (T) ops.createLongList(LongStream.empty());
            }

            @Override // net.minecraft.nbt.SnbtGrammar.ArrayPrefix
            public <T> T create(final DynamicOps<T> ops, final List<IntegerLiteral> entries, final ParseState<?> state) {
                LongStream.Builder result = LongStream.builder();
                for (IntegerLiteral entry : entries) {
                    Number parsedNumber = buildNumber(entry, state);
                    if (parsedNumber == null) {
                        return null;
                    }
                    result.add(parsedNumber.longValue());
                }
                return (T) ops.createLongList(result.build());
            }
        };
        
        private final TypeSuffix defaultType;
        private final Set<TypeSuffix> additionalTypes;

        public abstract <T> T create(DynamicOps<T> ops);

        public abstract <T> T create(DynamicOps<T> ops, List<IntegerLiteral> entries, ParseState<?> state);

        ArrayPrefix(final TypeSuffix defaultType, final TypeSuffix... additionalTypes) {
            this.additionalTypes = Set.of((Object[]) additionalTypes);
            this.defaultType = defaultType;
        }

        public boolean isAllowed(final TypeSuffix type) {
            return type == this.defaultType || this.additionalTypes.contains(type);
        }

        protected Number buildNumber(final IntegerLiteral entry, final ParseState<?> state) {
            TypeSuffix actualType = computeType(entry.suffix);
            if (actualType == null) {
                state.errorCollector().store(state.mark(), SnbtGrammar.ERROR_INVALID_ARRAY_ELEMENT_TYPE);
                return null;
            }
            return (Number) entry.create(JavaOps.INSTANCE, actualType, state);
        }

        private TypeSuffix computeType(final IntegerSuffix value) {
            TypeSuffix type = value.type();
            if (type == null) {
                return this.defaultType;
            }
            if (!isAllowed(type)) {
                return null;
            }
            return type;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$SimpleHexLiteralParseRule.class */
    private static class SimpleHexLiteralParseRule extends GreedyPredicateParseRule<CommandParserState> {
        public SimpleHexLiteralParseRule(final int size) {
            super(size, size, DelayedException.create(SnbtGrammar.ERROR_EXPECTED_HEX_ESCAPE, String.valueOf(size)));
        }

        @Override // net.minecraft.util.parsing.packrat.commands.GreedyPredicateParseRule
        protected boolean isAccepted(final char c) {
            switch (c) {
                case '0':
                case '1':
                case '2':
                case '3':
                case '4':
                case '5':
                case '6':
                case '7':
                case '8':
                case InputConstants.KEY_CAPSLOCK /* 57 */:
                case 'A':
                case 'B':
                case 'C':
                case 'D':
                case 'E':
                case 'F':
                case 'a':
                case 'b':
                case 'c':
                case 'd':
                case 'e':
                case 'f':
                    return true;
                case ':':
                case ';':
                case '<':
                case '=':
                case '>':
                case '?':
                case '@':
                case 'G':
                case 'H':
                case InputConstants.KEY_INSERT /* 73 */:
                case InputConstants.KEY_HOME /* 74 */:
                case InputConstants.KEY_PAGEUP /* 75 */:
                case InputConstants.KEY_DELETE /* 76 */:
                case InputConstants.KEY_END /* 77 */:
                case InputConstants.KEY_PAGEDOWN /* 78 */:
                case InputConstants.KEY_RIGHT /* 79 */:
                case 'P':
                case InputConstants.KEY_DOWN /* 81 */:
                case InputConstants.KEY_UP /* 82 */:
                case InputConstants.KEY_NUMLOCK /* 83 */:
                case 'T':
                case InputConstants.KEY_MULTIPLY /* 85 */:
                case 'V':
                case 'W':
                case InputConstants.KEY_NUMPADENTER /* 88 */:
                case InputConstants.KEY_NUMPAD1 /* 89 */:
                case 'Z':
                case '[':
                case InputConstants.KEY_NUMPAD4 /* 92 */:
                case ']':
                case '^':
                case InputConstants.KEY_NUMPAD7 /* 95 */:
                case InputConstants.KEY_NUMPAD8 /* 96 */:
                default:
                    return false;
            }
        }
    }

    private static boolean isAllowedToStartUnquotedString(final char c) {
        return !canStartNumber(c);
    }

    private static boolean canStartNumber(final char c) {
        switch (c) {
            case '+':
            case '-':
            case '.':
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case InputConstants.KEY_CAPSLOCK /* 57 */:
                return true;
            case ',':
            case '/':
            default:
                return false;
        }
    }

    private static boolean needsUnderscoreRemoval(final String contents) {
        return contents.indexOf(95) != -1;
    }

    private static void cleanAndAppend(final StringBuilder output, final String contents) {
        cleanAndAppend(output, contents, needsUnderscoreRemoval(contents));
    }

    private static void cleanAndAppend(final StringBuilder output, final String contents, final boolean needsUnderscoreRemoval) {
        char[] charArray;
        if (needsUnderscoreRemoval) {
            for (char c : contents.toCharArray()) {
                if (c != '_') {
                    output.append(c);
                }
            }
            return;
        }
        output.append(contents);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$IntegerLiteral.class */
    public static final class IntegerLiteral extends Record {
        private final Sign sign;
        private final Base base;
        private final String digits;
        private final IntegerSuffix suffix;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.IntegerLiteral.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.IntegerLiteral.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.IntegerLiteral.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.IntegerLiteral.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.IntegerLiteral.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.IntegerLiteral.equals(java.lang.Object):boolean");
        }

        private IntegerLiteral(Sign sign, Base base, String digits, IntegerSuffix suffix) {
            this.sign = sign;
            this.base = base;
            this.digits = digits;
            this.suffix = suffix;
        }

        public Sign sign() {
            return this.sign;
        }

        public Base base() {
            return this.base;
        }

        public String digits() {
            return this.digits;
        }

        public IntegerSuffix suffix() {
            return this.suffix;
        }

        private SignedPrefix signedOrDefault() {
            if (this.suffix.signed != null) {
                return this.suffix.signed;
            }
            switch (this.base.ordinal()) {
                case 0:
                case 2:
                    return SignedPrefix.UNSIGNED;
                case 1:
                    return SignedPrefix.SIGNED;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private String cleanupDigits(final Sign sign) {
            boolean needsUnderscoreRemoval = SnbtGrammar.needsUnderscoreRemoval(this.digits);
            if (sign == Sign.MINUS || needsUnderscoreRemoval) {
                StringBuilder result = new StringBuilder();
                sign.append(result);
                SnbtGrammar.cleanAndAppend(result, this.digits, needsUnderscoreRemoval);
                return result.toString();
            }
            return this.digits;
        }

        public <T> T create(final DynamicOps<T> ops, final ParseState<?> state) {
            return (T) create(ops, (TypeSuffix) Objects.requireNonNullElse(this.suffix.type, TypeSuffix.INT), state);
        }

        public <T> T create(final DynamicOps<T> ops, final TypeSuffix type, final ParseState<?> state) {
            int i;
            boolean isSigned = signedOrDefault() == SignedPrefix.SIGNED;
            if (!isSigned && this.sign == Sign.MINUS) {
                state.errorCollector().store(state.mark(), SnbtGrammar.ERROR_EXPECTED_NON_NEGATIVE_NUMBER);
                return null;
            }
            String fixedDigits = cleanupDigits(this.sign);
            switch (this.base.ordinal()) {
                case 0:
                    i = 2;
                    break;
                case 1:
                    i = 10;
                    break;
                case 2:
                    i = 16;
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            int radix = i;
            try {
                if (isSigned) {
                    switch (type.ordinal()) {
                        case 2:
                            return (T) ops.createByte(Byte.parseByte(fixedDigits, radix));
                        case 3:
                            return (T) ops.createShort(Short.parseShort(fixedDigits, radix));
                        case 4:
                            return (T) ops.createInt(Integer.parseInt(fixedDigits, radix));
                        case 5:
                            return (T) ops.createLong(Long.parseLong(fixedDigits, radix));
                        default:
                            state.errorCollector().store(state.mark(), SnbtGrammar.ERROR_EXPECTED_INTEGER_TYPE);
                            return null;
                    }
                }
                switch (type.ordinal()) {
                    case 2:
                        return (T) ops.createByte(UnsignedBytes.parseUnsignedByte(fixedDigits, radix));
                    case 3:
                        return (T) ops.createShort(SnbtGrammar.parseUnsignedShort(fixedDigits, radix));
                    case 4:
                        return (T) ops.createInt(Integer.parseUnsignedInt(fixedDigits, radix));
                    case 5:
                        return (T) ops.createLong(Long.parseUnsignedLong(fixedDigits, radix));
                    default:
                        state.errorCollector().store(state.mark(), SnbtGrammar.ERROR_EXPECTED_INTEGER_TYPE);
                        return null;
                }
            } catch (NumberFormatException e) {
                state.errorCollector().store(state.mark(), SnbtGrammar.createNumberParseError(e));
                return null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/SnbtGrammar$Signed.class */
    public static final class Signed<T> extends Record {
        private final Sign sign;
        private final T value;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.Signed.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.Signed.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.Signed.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.Signed.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.nbt.SnbtGrammar.Signed.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.nbt.SnbtGrammar.Signed.equals(java.lang.Object):boolean");
        }

        private Signed(Sign sign, T value) {
            this.sign = sign;
            this.value = value;
        }

        public Sign sign() {
            return this.sign;
        }

        public T value() {
            return this.value;
        }
    }

    private static short parseUnsignedShort(final String string, final int radix) {
        int parse = Integer.parseInt(string, radix);
        if ((parse >> 16) == 0) {
            return (short) parse;
        }
        throw new NumberFormatException("out of range: " + parse);
    }

    private static <T> T createFloat(final DynamicOps<T> ops, final Sign sign, final String whole, final String fraction, final Signed<String> exponent, final TypeSuffix typeSuffix, final ParseState<?> state) {
        StringBuilder result = new StringBuilder();
        sign.append(result);
        if (whole != null) {
            cleanAndAppend(result, whole);
        }
        if (fraction != null) {
            result.append('.');
            cleanAndAppend(result, fraction);
        }
        if (exponent != null) {
            result.append('e');
            exponent.sign().append(result);
            cleanAndAppend(result, ((Signed) exponent).value);
        }
        try {
            String contents = result.toString();
            switch ((int) SwitchBootstraps.enumSwitch(MethodHandles.lookup(), "enumSwitch", MethodType.methodType(Integer.TYPE, TypeSuffix.class, Integer.TYPE), "FLOAT", "DOUBLE").dynamicInvoker().invoke(typeSuffix, 0) /* invoke-custom */) {
                case -1:
                    return (T) convertDouble(ops, state, contents);
                case 0:
                    return (T) convertFloat(ops, state, contents);
                case 1:
                    return (T) convertDouble(ops, state, contents);
                default:
                    state.errorCollector().store(state.mark(), ERROR_EXPECTED_FLOAT_TYPE);
                    return null;
            }
        } catch (NumberFormatException e) {
            state.errorCollector().store(state.mark(), createNumberParseError(e));
            return null;
        }
    }

    private static <T> T convertFloat(final DynamicOps<T> ops, final ParseState<?> state, final String contents) {
        float value = Float.parseFloat(contents);
        if (!Float.isFinite(value)) {
            state.errorCollector().store(state.mark(), ERROR_INFINITY_NOT_ALLOWED);
            return null;
        }
        return (T) ops.createFloat(value);
    }

    private static <T> T convertDouble(final DynamicOps<T> ops, final ParseState<?> state, final String contents) {
        double value = Double.parseDouble(contents);
        if (!Double.isFinite(value)) {
            state.errorCollector().store(state.mark(), ERROR_INFINITY_NOT_ALLOWED);
            return null;
        }
        return (T) ops.createDouble(value);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String joinList(final List<String> list) {
        switch (list.size()) {
            case 0:
                return LocalTime.ROOT_LOCALE;
            case 1:
                return (String) list.getFirst();
            default:
                return String.join(LocalTime.ROOT_LOCALE, list);
        }
    }

    public static <T> Grammar<CommandParserState, T> createParser(final DynamicOps<T> ops) {
        Object createBoolean = ops.createBoolean(true);
        Object createBoolean2 = ops.createBoolean(false);
        Object emptyMap = ops.emptyMap();
        Object emptyList = ops.emptyList();
        Dictionary<CommandParserState> rules = new Dictionary<>();
        Atom<T> of = Atom.of("sign");
        rules.put(of, Term.alternative(Term.sequence(StringReaderTerms.character('+'), Term.marker(of, Sign.PLUS)), Term.sequence(StringReaderTerms.character('-'), Term.marker(of, Sign.MINUS))), scope -> {
            return (Sign) scope.getOrThrow(of);
        });
        Atom<T> of2 = Atom.of("integer_suffix");
        rules.put(of2, Term.alternative(Term.sequence(StringReaderTerms.characters('u', 'U'), Term.alternative(Term.sequence(StringReaderTerms.characters('b', 'B'), Term.marker(of2, new IntegerSuffix(SignedPrefix.UNSIGNED, TypeSuffix.BYTE))), Term.sequence(StringReaderTerms.characters('s', 'S'), Term.marker(of2, new IntegerSuffix(SignedPrefix.UNSIGNED, TypeSuffix.SHORT))), Term.sequence(StringReaderTerms.characters('i', 'I'), Term.marker(of2, new IntegerSuffix(SignedPrefix.UNSIGNED, TypeSuffix.INT))), Term.sequence(StringReaderTerms.characters('l', 'L'), Term.marker(of2, new IntegerSuffix(SignedPrefix.UNSIGNED, TypeSuffix.LONG))))), Term.sequence(StringReaderTerms.characters('s', 'S'), Term.alternative(Term.sequence(StringReaderTerms.characters('b', 'B'), Term.marker(of2, new IntegerSuffix(SignedPrefix.SIGNED, TypeSuffix.BYTE))), Term.sequence(StringReaderTerms.characters('s', 'S'), Term.marker(of2, new IntegerSuffix(SignedPrefix.SIGNED, TypeSuffix.SHORT))), Term.sequence(StringReaderTerms.characters('i', 'I'), Term.marker(of2, new IntegerSuffix(SignedPrefix.SIGNED, TypeSuffix.INT))), Term.sequence(StringReaderTerms.characters('l', 'L'), Term.marker(of2, new IntegerSuffix(SignedPrefix.SIGNED, TypeSuffix.LONG))))), Term.sequence(StringReaderTerms.characters('b', 'B'), Term.marker(of2, new IntegerSuffix(null, TypeSuffix.BYTE))), Term.sequence(StringReaderTerms.characters('s', 'S'), Term.marker(of2, new IntegerSuffix(null, TypeSuffix.SHORT))), Term.sequence(StringReaderTerms.characters('i', 'I'), Term.marker(of2, new IntegerSuffix(null, TypeSuffix.INT))), Term.sequence(StringReaderTerms.characters('l', 'L'), Term.marker(of2, new IntegerSuffix(null, TypeSuffix.LONG)))), scope2 -> {
            return (IntegerSuffix) scope2.getOrThrow(of2);
        });
        Atom<T> of3 = Atom.of("binary_numeral");
        rules.put(of3, BINARY_NUMERAL);
        Atom<T> of4 = Atom.of("decimal_numeral");
        rules.put(of4, DECIMAL_NUMERAL);
        Atom<T> of5 = Atom.of("hex_numeral");
        rules.put(of5, HEX_NUMERAL);
        Atom<T> of6 = Atom.of("integer_literal");
        NamedRule<CommandParserState, T> put = rules.put(of6, Term.sequence(Term.optional(rules.named(of)), Term.alternative(Term.sequence(StringReaderTerms.character('0'), Term.cut(), Term.alternative(Term.sequence(StringReaderTerms.characters('x', 'X'), Term.cut(), rules.named(of5)), Term.sequence(StringReaderTerms.characters('b', 'B'), rules.named(of3)), Term.sequence(rules.named(of4), Term.cut(), Term.fail(ERROR_LEADING_ZERO_NOT_ALLOWED)), Term.marker(of4, "0"))), rules.named(of4)), Term.optional(rules.named(of2))), scope3 -> {
            IntegerSuffix suffix = (IntegerSuffix) scope3.getOrDefault(of2, IntegerSuffix.EMPTY);
            Sign signValue = (Sign) scope3.getOrDefault(of, Sign.PLUS);
            String decimalContents = (String) scope3.get(of4);
            if (decimalContents != null) {
                return new IntegerLiteral(signValue, Base.DECIMAL, decimalContents, suffix);
            }
            String hexContents = (String) scope3.get(of5);
            if (hexContents != null) {
                return new IntegerLiteral(signValue, Base.HEX, hexContents, suffix);
            }
            String binaryContents = (String) scope3.getOrThrow(of3);
            return new IntegerLiteral(signValue, Base.BINARY, binaryContents, suffix);
        });
        Atom<T> of7 = Atom.of("float_type_suffix");
        rules.put(of7, Term.alternative(Term.sequence(StringReaderTerms.characters('f', 'F'), Term.marker(of7, TypeSuffix.FLOAT)), Term.sequence(StringReaderTerms.characters('d', 'D'), Term.marker(of7, TypeSuffix.DOUBLE))), scope4 -> {
            return (TypeSuffix) scope4.getOrThrow(of7);
        });
        Atom<T> of8 = Atom.of("float_exponent_part");
        rules.put(of8, Term.sequence(StringReaderTerms.characters('e', 'E'), Term.optional(rules.named(of)), rules.named(of4)), scope5 -> {
            return new Signed((Sign) scope5.getOrDefault(of, Sign.PLUS), (String) scope5.getOrThrow(of4));
        });
        Atom<T> of9 = Atom.of("float_whole_part");
        Atom<T> of10 = Atom.of("float_fraction_part");
        Atom<T> floatLiteral = Atom.of("float_literal");
        rules.putComplex(floatLiteral, Term.sequence(Term.optional(rules.named(of)), Term.alternative(Term.sequence(rules.namedWithAlias(of4, of9), StringReaderTerms.character('.'), Term.cut(), Term.optional(rules.namedWithAlias(of4, of10)), Term.optional(rules.named(of8)), Term.optional(rules.named(of7))), Term.sequence(StringReaderTerms.character('.'), Term.cut(), rules.namedWithAlias(of4, of10), Term.optional(rules.named(of8)), Term.optional(rules.named(of7))), Term.sequence(rules.namedWithAlias(of4, of9), rules.named(of8), Term.cut(), Term.optional(rules.named(of7))), Term.sequence(rules.namedWithAlias(of4, of9), Term.optional(rules.named(of8)), rules.named(of7)))), state -> {
            Scope scope6 = state.scope();
            Sign wholeSign = (Sign) scope6.getOrDefault(of, Sign.PLUS);
            String whole = (String) scope6.get(of9);
            String fraction = (String) scope6.get(of10);
            Signed<String> exponent = (Signed) scope6.get(of8);
            TypeSuffix typeSuffix = (TypeSuffix) scope6.get(of7);
            return createFloat(ops, wholeSign, whole, fraction, exponent, typeSuffix, state);
        });
        Atom<T> of11 = Atom.of("string_hex_2");
        rules.put(of11, new SimpleHexLiteralParseRule(2));
        Atom<T> of12 = Atom.of("string_hex_4");
        rules.put(of12, new SimpleHexLiteralParseRule(4));
        Atom<T> of13 = Atom.of("string_hex_8");
        rules.put(of13, new SimpleHexLiteralParseRule(8));
        Atom<T> of14 = Atom.of("string_unicode_name");
        rules.put(of14, new GreedyPatternParseRule<>(UNICODE_NAME, ERROR_INVALID_CHARACTER_NAME));
        Atom<T> of15 = Atom.of("string_escape_sequence");
        rules.putComplex(of15, Term.alternative(Term.sequence(StringReaderTerms.character('b'), Term.marker(of15, "\b")), Term.sequence(StringReaderTerms.character('s'), Term.marker(of15, " ")), Term.sequence(StringReaderTerms.character('t'), Term.marker(of15, "\t")), Term.sequence(StringReaderTerms.character('n'), Term.marker(of15, SigningCryptoUtils.MIME_LINE_SEPARATOR)), Term.sequence(StringReaderTerms.character('f'), Term.marker(of15, "\f")), Term.sequence(StringReaderTerms.character('r'), Term.marker(of15, "\r")), Term.sequence(StringReaderTerms.character('\\'), Term.marker(of15, "\\")), Term.sequence(StringReaderTerms.character('\''), Term.marker(of15, "'")), Term.sequence(StringReaderTerms.character('\"'), Term.marker(of15, "\"")), Term.sequence(StringReaderTerms.character('x'), rules.named(of11)), Term.sequence(StringReaderTerms.character('u'), rules.named(of12)), Term.sequence(StringReaderTerms.character('U'), rules.named(of13)), Term.sequence(StringReaderTerms.character('N'), StringReaderTerms.character('{'), rules.named(of14), StringReaderTerms.character('}'))), state2 -> {
            Scope scope6 = state2.scope();
            String plainEscape = (String) scope6.getAny(of15);
            if (plainEscape != null) {
                return plainEscape;
            }
            String hexEscape = (String) scope6.getAny(of11, of12, of13);
            if (hexEscape != null) {
                int codePoint = HexFormat.fromHexDigits(hexEscape);
                if (!Character.isValidCodePoint(codePoint)) {
                    state2.errorCollector().store(state2.mark(), DelayedException.create(ERROR_INVALID_CODEPOINT, String.format(Locale.ROOT, "U+%08X", Integer.valueOf(codePoint))));
                    return null;
                }
                return Character.toString(codePoint);
            }
            String character = (String) scope6.getOrThrow(of14);
            try {
                return Character.toString(Character.codePointOf(character));
            } catch (IllegalArgumentException e) {
                state2.errorCollector().store(state2.mark(), ERROR_INVALID_CHARACTER_NAME);
                return null;
            }
        });
        Atom<T> of16 = Atom.of("string_plain_contents");
        rules.put(of16, PLAIN_STRING_CHUNK);
        Atom<List<String>> stringChunks = Atom.of("string_chunks");
        Atom<T> of17 = Atom.of("string_contents");
        NamedRule<CommandParserState, T> put2 = rules.put(Atom.of("single_quoted_string_chunk"), Term.alternative(rules.namedWithAlias(of16, of17), Term.sequence(StringReaderTerms.character('\\'), rules.namedWithAlias(of15, of17)), Term.sequence(StringReaderTerms.character('\"'), Term.marker(of17, "\""))), scope6 -> {
            return (String) scope6.getOrThrow(of17);
        });
        Atom<T> of18 = Atom.of("single_quoted_string_contents");
        rules.put(of18, Term.repeated(put2, stringChunks), scope7 -> {
            return joinList((List) scope7.getOrThrow(stringChunks));
        });
        NamedRule<CommandParserState, T> put3 = rules.put(Atom.of("double_quoted_string_chunk"), Term.alternative(rules.namedWithAlias(of16, of17), Term.sequence(StringReaderTerms.character('\\'), rules.namedWithAlias(of15, of17)), Term.sequence(StringReaderTerms.character('\''), Term.marker(of17, "'"))), scope8 -> {
            return (String) scope8.getOrThrow(of17);
        });
        Atom<T> of19 = Atom.of("double_quoted_string_contents");
        rules.put(of19, Term.repeated(put3, stringChunks), scope9 -> {
            return joinList((List) scope9.getOrThrow(stringChunks));
        });
        Atom<T> of20 = Atom.of("quoted_string_literal");
        rules.put(of20, Term.alternative(Term.sequence(StringReaderTerms.character('\"'), Term.cut(), Term.optional(rules.namedWithAlias(of19, of17)), StringReaderTerms.character('\"')), Term.sequence(StringReaderTerms.character('\''), Term.optional(rules.namedWithAlias(of18, of17)), StringReaderTerms.character('\''))), scope10 -> {
            return (String) scope10.getOrThrow(of17);
        });
        Atom<T> of21 = Atom.of("unquoted_string");
        rules.put(of21, new UnquotedStringParseRule<>(1, ERROR_EXPECTED_UNQUOTED_STRING));
        Atom<T> literal = Atom.of("literal");
        Atom<T> of22 = Atom.of("arguments");
        rules.put(of22, Term.repeatedWithTrailingSeparator(rules.forward(literal), of22, StringReaderTerms.character(',')), scope11 -> {
            return (List) scope11.getOrThrow(of22);
        });
        Atom<T> unquotedStringOrBuiltIn = Atom.of("unquoted_string_or_builtin");
        rules.putComplex(unquotedStringOrBuiltIn, Term.sequence(rules.named(of21), Term.optional(Term.sequence(StringReaderTerms.character('('), rules.named(of22), StringReaderTerms.character(')')))), state3 -> {
            Scope scope12 = state3.scope();
            String contents = (String) scope12.getOrThrow(of21);
            if (contents.isEmpty() || !isAllowedToStartUnquotedString(contents.charAt(0))) {
                state3.errorCollector().store(state3.mark(), SnbtOperations.BUILTIN_IDS, ERROR_INVALID_UNQUOTED_START);
                return null;
            }
            List list = (List) scope12.get(of22);
            if (list != null) {
                SnbtOperations.BuiltinKey key = new SnbtOperations.BuiltinKey(contents, list.size());
                SnbtOperations.BuiltinOperation operation = SnbtOperations.BUILTIN_OPERATIONS.get(key);
                if (operation != null) {
                    return operation.run(ops, list, state3);
                }
                state3.errorCollector().store(state3.mark(), DelayedException.create(ERROR_NO_SUCH_OPERATION, key.toString()));
                return null;
            } else if (contents.equalsIgnoreCase(SnbtOperations.BUILTIN_TRUE)) {
                return createBoolean;
            } else {
                if (contents.equalsIgnoreCase(SnbtOperations.BUILTIN_FALSE)) {
                    return createBoolean2;
                }
                return ops.createString(contents);
            }
        });
        Atom<T> of23 = Atom.of("map_key");
        rules.put(of23, Term.alternative(rules.named(of20), rules.named(of21)), scope12 -> {
            return (String) scope12.getAnyOrThrow(of20, of21);
        });
        NamedRule<CommandParserState, T> putComplex = rules.putComplex(Atom.of("map_entry"), Term.sequence(rules.named(of23), StringReaderTerms.character(':'), rules.named(literal)), state4 -> {
            Scope scope13 = state4.scope();
            String key = (String) scope13.getOrThrow(of23);
            if (key.isEmpty()) {
                state4.errorCollector().store(state4.mark(), ERROR_EMPTY_KEY);
                return null;
            }
            return Map.entry(key, scope13.getOrThrow(literal));
        });
        Atom<T> of24 = Atom.of("map_entries");
        rules.put(of24, Term.repeatedWithTrailingSeparator(putComplex, of24, StringReaderTerms.character(',')), scope13 -> {
            return (List) scope13.getOrThrow(of24);
        });
        Atom<T> mapLiteral = Atom.of("map_literal");
        rules.put(mapLiteral, Term.sequence(StringReaderTerms.character('{'), rules.named(of24), StringReaderTerms.character('}')), scope14 -> {
            List<Map.Entry> list = (List) scope14.getOrThrow(of24);
            if (list.isEmpty()) {
                return emptyMap;
            }
            ImmutableMap.Builder builderWithExpectedSize = ImmutableMap.builderWithExpectedSize(list.size());
            for (Map.Entry entry : list) {
                builderWithExpectedSize.put(ops.createString((String) entry.getKey()), entry.getValue());
            }
            return ops.createMap(builderWithExpectedSize.buildKeepingLast());
        });
        Atom<T> of25 = Atom.of("list_entries");
        rules.put(of25, Term.repeatedWithTrailingSeparator(rules.forward(literal), of25, StringReaderTerms.character(',')), scope15 -> {
            return (List) scope15.getOrThrow(of25);
        });
        Atom<T> of26 = Atom.of("array_prefix");
        rules.put(of26, Term.alternative(Term.sequence(StringReaderTerms.character('B'), Term.marker(of26, ArrayPrefix.BYTE)), Term.sequence(StringReaderTerms.character('L'), Term.marker(of26, ArrayPrefix.LONG)), Term.sequence(StringReaderTerms.character('I'), Term.marker(of26, ArrayPrefix.INT))), scope16 -> {
            return (ArrayPrefix) scope16.getOrThrow(of26);
        });
        Atom<T> of27 = Atom.of("int_array_entries");
        rules.put(of27, Term.repeatedWithTrailingSeparator(put, of27, StringReaderTerms.character(',')), scope17 -> {
            return (List) scope17.getOrThrow(of27);
        });
        Atom<T> listLiteral = Atom.of("list_literal");
        rules.putComplex(listLiteral, Term.sequence(StringReaderTerms.character('['), Term.alternative(Term.sequence(rules.named(of26), StringReaderTerms.character(';'), rules.named(of27)), rules.named(of25)), StringReaderTerms.character(']')), state5 -> {
            Scope scope18 = state5.scope();
            ArrayPrefix arrayType = (ArrayPrefix) scope18.get(of26);
            if (arrayType != null) {
                List<IntegerLiteral> entries = (List) scope18.getOrThrow(of27);
                return entries.isEmpty() ? arrayType.create(ops) : arrayType.create(ops, entries, state5);
            }
            List list = (List) scope18.getOrThrow(of25);
            return list.isEmpty() ? emptyList : ops.createList(list.stream());
        });
        NamedRule<CommandParserState, T> literalRule = rules.putComplex(literal, Term.alternative(Term.sequence(Term.positiveLookahead(NUMBER_LOOKEAHEAD), Term.alternative(rules.namedWithAlias(floatLiteral, literal), rules.named(of6))), Term.sequence(Term.positiveLookahead(StringReaderTerms.characters('\"', '\'')), Term.cut(), rules.named(of20)), Term.sequence(Term.positiveLookahead(StringReaderTerms.character('{')), Term.cut(), rules.namedWithAlias(mapLiteral, literal)), Term.sequence(Term.positiveLookahead(StringReaderTerms.character('[')), Term.cut(), rules.namedWithAlias(listLiteral, literal)), rules.namedWithAlias(unquotedStringOrBuiltIn, literal)), state6 -> {
            Scope scope18 = state6.scope();
            String quotedString = (String) scope18.get(of20);
            if (quotedString != null) {
                return ops.createString(quotedString);
            }
            IntegerLiteral integer = (IntegerLiteral) scope18.get(of6);
            if (integer != null) {
                return integer.create(ops, state6);
            }
            return scope18.getOrThrow(literal);
        });
        return new Grammar<>(rules, literalRule);
    }
}
