package net.minecraft.client.gui.components;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec2;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/CommandSuggestions.class */
public class CommandSuggestions implements Renderable {
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("(\\s+)");
    private static final Style UNPARSED_STYLE = Style.EMPTY.withColor(ChatFormatting.RED);
    private static final Style LITERAL_STYLE = Style.EMPTY.withColor(ChatFormatting.GRAY);
    public static final Style USAGE_FORMAT = Style.EMPTY.withColor(ChatFormatting.GRAY);
    private static final List<Style> ARGUMENT_STYLES;
    public static final int LINE_HEIGHT = 12;
    public static final int USAGE_OFFSET_FROM_BOTTOM = 27;
    private static final Component COMMANDS_NOT_ALLOWED_TEXT;
    private static final Component MESSAGES_NOT_ALLOWED_TEXT;
    private final Minecraft minecraft;
    private final Screen screen;
    private final EditBox input;
    private final Font font;
    private final boolean commandsOnly;
    private final boolean onlyShowIfCursorPastError;
    private final int lineStartOffset;
    private final int suggestionLineLimit;
    private final boolean anchorToBottom;
    private final int fillColor;
    private int commandUsagePosition;
    private int commandUsageWidth;
    private SuggestionBox.Result currentParse;
    private CompletableFuture<Suggestions> pendingSuggestions;
    private SuggestionsList suggestions;
    private boolean currentParseIsCommand;
    private boolean currentParseIsMessage;
    private boolean allowSuggestions;
    private boolean keepSuggestions;
    private final List<FormattedCharSequence> commandUsage = new ArrayList();
    private boolean allowHiding = true;
    private boolean messagesAllowed = true;
    private boolean commandsAllowed = true;

    static {
        Stream of = Stream.of((Object[]) new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD});
        Style style = Style.EMPTY;
        Objects.requireNonNull(style);
        ARGUMENT_STYLES = (List) of.map(this::withColor).collect(ImmutableList.toImmutableList());
        COMMANDS_NOT_ALLOWED_TEXT = Component.translatable("chat_screen.commands_not_allowed").withStyle(ChatFormatting.RED);
        MESSAGES_NOT_ALLOWED_TEXT = Component.translatable("chat_screen.messages_not_allowed").withStyle(ChatFormatting.RED);
    }

    public CommandSuggestions(final Minecraft minecraft, final Screen screen, final EditBox input, final Font font, final boolean commandsOnly, final boolean onlyShowIfCursorPastError, final int lineStartOffset, final int suggestionLineLimit, final boolean anchorToBottom, final int fillColor) {
        this.minecraft = minecraft;
        this.screen = screen;
        this.input = input;
        this.font = font;
        this.commandsOnly = commandsOnly;
        this.onlyShowIfCursorPastError = onlyShowIfCursorPastError;
        this.lineStartOffset = lineStartOffset;
        this.suggestionLineLimit = suggestionLineLimit;
        this.anchorToBottom = anchorToBottom;
        this.fillColor = fillColor;
        input.addFormatter(this::formatChat);
    }

    public void setAllowSuggestions(final boolean allowSuggestions) {
        this.allowSuggestions = allowSuggestions;
        if (!allowSuggestions) {
            this.suggestions = null;
        }
    }

    public void setAllowHiding(final boolean allowHiding) {
        this.allowHiding = allowHiding;
    }

    public void setRestrictions(final boolean messagesAllowed, final boolean commandsAllowed) {
        this.messagesAllowed = messagesAllowed;
        this.commandsAllowed = commandsAllowed;
    }

    public boolean keyPressed(final KeyEvent event) {
        boolean isVisible = this.suggestions != null;
        if (isVisible && this.suggestions.keyPressed(event)) {
            return true;
        }
        if (this.screen.getFocused() == this.input && event.isCycleFocus()) {
            if (!this.allowHiding || isVisible) {
                showSuggestions(true);
                return true;
            }
            return false;
        }
        return false;
    }

    public boolean mouseScrolled(final double scroll) {
        return this.suggestions != null && this.suggestions.mouseScrolled(Math.clamp(scroll, -1.0d, 1.0d));
    }

    public boolean mouseClicked(final MouseButtonEvent event) {
        return this.suggestions != null && this.suggestions.mouseClicked(event);
    }

    public void showSuggestions(final boolean immediateNarration) {
        if (this.pendingSuggestions != null && this.pendingSuggestions.isDone()) {
            Suggestions suggestions = this.pendingSuggestions.join();
            if (!suggestions.isEmpty()) {
                int maxSuggestionWidth = 0;
                for (Suggestion suggestion : suggestions.getList()) {
                    maxSuggestionWidth = Math.max(maxSuggestionWidth, this.font.width(suggestion.getText()));
                }
                int x = getScreenX(suggestions.getRange().getStart(), maxSuggestionWidth);
                int y = this.anchorToBottom ? this.screen.height - 12 : 72;
                this.suggestions = new SuggestionsList(this, x, y, maxSuggestionWidth, sortSuggestions(suggestions), immediateNarration);
            }
        }
    }

    private int getScreenX(final int startPos, final int maxWidth) {
        return Math.clamp(this.input.getScreenX(startPos), 0, Math.max((this.input.getScreenX(0) + this.input.getInnerWidth()) - maxWidth, 0));
    }

    public boolean isVisible() {
        return this.suggestions != null;
    }

    public Component getUsageNarration() {
        if (this.suggestions != null && this.suggestions.tabCycles) {
            if (this.allowHiding) {
                return Component.translatable("narration.suggestion.usage.cycle.hidable");
            }
            return Component.translatable("narration.suggestion.usage.cycle.fixed");
        } else if (this.allowHiding) {
            return Component.translatable("narration.suggestion.usage.fill.hidable");
        } else {
            return Component.translatable("narration.suggestion.usage.fill.fixed");
        }
    }

    public void hide() {
        this.suggestions = null;
    }

    private List<Suggestion> sortSuggestions(final Suggestions suggestions) {
        String partialCommand = this.input.getValue().substring(0, this.input.getCursorPosition());
        int lastWordIndex = getLastWordIndex(partialCommand);
        String lastWord = partialCommand.substring(lastWordIndex).toLowerCase(Locale.ROOT);
        List<Suggestion> suggestionList = new ArrayList<>();
        List<Suggestion> partial = new ArrayList<>();
        for (Suggestion suggestion : suggestions.getList()) {
            if (suggestion.getText().startsWith(lastWord) || suggestion.getText().startsWith("minecraft:" + lastWord)) {
                suggestionList.add(suggestion);
            } else {
                partial.add(suggestion);
            }
        }
        suggestionList.addAll(partial);
        return suggestionList;
    }

    public void updateCommandInfo() {
        String command = this.input.getValue();
        if (this.currentParse != null && !this.currentParse.parseResults().getReader().getString().equals(command)) {
            this.currentParse = null;
            this.currentParseIsCommand = false;
            this.currentParseIsMessage = false;
        }
        if (!this.keepSuggestions) {
            this.input.setSuggestion(null);
            this.suggestions = null;
        }
        this.commandUsage.clear();
        StringReader reader = new StringReader(command);
        boolean startsWithSlash = reader.canRead() && reader.peek() == '/';
        if (startsWithSlash) {
            reader.skip();
        }
        boolean isCommand = this.commandsOnly || startsWithSlash;
        int cursorPosition = this.input.getCursorPosition();
        if (isCommand) {
            SuggestionBox suggestionBox = this.minecraft.player.connection.commandSuggestions();
            if (this.currentParse == null) {
                this.currentParse = suggestionBox.parse(reader, this.minecraft.player.connection.getSuggestionsProvider());
                this.currentParseIsCommand = true;
                this.currentParseIsMessage = this.currentParse.hasMessageArguments();
            }
            int parseStart = this.onlyShowIfCursorPastError ? reader.getCursor() : 1;
            if (cursorPosition >= parseStart) {
                if (this.suggestions == null || !this.keepSuggestions) {
                    this.pendingSuggestions = this.currentParse.computeSuggestions(cursorPosition);
                    this.pendingSuggestions.thenAccept(suggestionResult -> {
                        if (!this.pendingSuggestions.isDone()) {
                            return;
                        }
                        updateUsageInfo(this.currentParse.parseResults(), suggestionResult);
                    });
                }
            }
        } else if (!command.isBlank()) {
            this.currentParseIsMessage = true;
            String partialCommand = command.substring(0, cursorPosition);
            int lastWord = getLastWordIndex(partialCommand);
            Collection<String> nonCommandSuggestions = this.minecraft.player.connection.getSuggestionsProvider().customTabSuggestions();
            this.pendingSuggestions = SuggestionContext.suggest(nonCommandSuggestions, new SuggestionsBuilder(partialCommand, lastWord));
            if (this.currentParseIsMessage && !this.messagesAllowed) {
                this.commandUsage.add(MESSAGES_NOT_ALLOWED_TEXT.getVisualOrderText());
            }
            recomputeUsageBoxWidth();
            this.commandUsagePosition = 0;
        } else {
            this.pendingSuggestions = null;
        }
    }

    private static int getLastWordIndex(final String text) {
        if (Strings.isNullOrEmpty(text)) {
            return 0;
        }
        int result = 0;
        Matcher matcher = WHITESPACE_PATTERN.matcher(text);
        while (matcher.find()) {
            result = matcher.end();
        }
        return result;
    }

    private static FormattedCharSequence getExceptionMessage(final CommandSyntaxException e) {
        Component message = ComponentUtils.fromMessage(e.getRawMessage());
        String context = e.getContext();
        if (context == null) {
            return message.getVisualOrderText();
        }
        return Component.translatable("command.context.parse_error", message, Integer.valueOf(e.getCursor()), context).getVisualOrderText();
    }

    private void updateUsageInfo(final ParseResults<? extends SuggestionContext> currentParse, final Suggestions suggestions) {
        boolean trailingCharacters = false;
        if (this.input.getCursorPosition() == this.input.getValue().length()) {
            if (suggestions.isEmpty() && !currentParse.getExceptions().isEmpty()) {
                int literals = 0;
                for (Map.Entry<? extends CommandNode<?>, CommandSyntaxException> entry : currentParse.getExceptions().entrySet()) {
                    CommandSyntaxException exception = entry.getValue();
                    if (exception.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect()) {
                        literals++;
                    } else {
                        this.commandUsage.add(getExceptionMessage(exception));
                    }
                }
                if (literals > 0) {
                    this.commandUsage.add(getExceptionMessage(CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(currentParse.getReader())));
                }
            } else if (currentParse.getReader().canRead()) {
                trailingCharacters = true;
            }
        }
        com.mojang.brigadier.context.SuggestionContext<? extends SuggestionContext> suggestionContextAtCursor = currentParse.getContext().findSuggestionContext(this.input.getCursorPosition());
        if (this.commandUsage.isEmpty()) {
            List<FormattedCharSequence> usageEntries = fillNodeUsage(suggestionContextAtCursor, USAGE_FORMAT);
            if (usageEntries.isEmpty() && trailingCharacters) {
                this.commandUsage.add(getExceptionMessage(Commands.getParseException(currentParse)));
            }
            this.commandUsage.addAll(usageEntries);
        }
        if (this.currentParseIsCommand && !this.commandsAllowed) {
            this.commandUsage.add(COMMANDS_NOT_ALLOWED_TEXT.getVisualOrderText());
        }
        if (this.currentParseIsMessage && !this.messagesAllowed) {
            this.commandUsage.add(MESSAGES_NOT_ALLOWED_TEXT.getVisualOrderText());
        }
        recomputeUsageBoxWidth();
        if (!this.commandUsage.isEmpty()) {
            this.commandUsagePosition = getScreenX(suggestionContextAtCursor.startPos, this.commandUsageWidth);
        } else {
            this.commandUsagePosition = 0;
        }
        this.suggestions = null;
        if (this.allowSuggestions && this.minecraft.options.autoSuggestions().get().booleanValue()) {
            showSuggestions(false);
        }
    }

    private List<FormattedCharSequence> fillNodeUsage(final com.mojang.brigadier.context.SuggestionContext<? extends SuggestionContext> suggestionContext, final Style usageFormat) {
        Map<CommandNode<SuggestionContext>, String> smartUsage = this.minecraft.player.connection.commandSuggestions().getSmartUsage(suggestionContext.parent, this.minecraft.player.connection.getSuggestionsProvider());
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (Map.Entry<CommandNode<SuggestionContext>, String> entry : smartUsage.entrySet()) {
            if (!(entry.getKey() instanceof LiteralCommandNode)) {
                lines.add(FormattedCharSequence.forward(entry.getValue(), usageFormat));
            }
        }
        return lines;
    }

    private void recomputeUsageBoxWidth() {
        int longest = 0;
        for (FormattedCharSequence entry : this.commandUsage) {
            longest = Math.max(longest, this.font.width(entry));
        }
        this.commandUsageWidth = longest;
    }

    private FormattedCharSequence formatChat(final String text, final int offset) {
        if (this.currentParse != null) {
            return formatText(this.currentParse.parseResults(), text, offset);
        }
        return null;
    }

    private static String calculateSuggestionSuffix(final String contents, final String suggestion) {
        if (suggestion.startsWith(contents)) {
            return suggestion.substring(contents.length());
        }
        return null;
    }

    private static FormattedCharSequence formatText(final ParseResults<?> currentParse, final String text, final int offset) {
        int start;
        List<FormattedCharSequence> parts = new ArrayList<>();
        int unformattedStart = 0;
        int nextColor = -1;
        CommandContextBuilder<?> context = currentParse.getContext().getLastChild();
        for (ParsedArgument<?, ?> argument : context.getArguments().values()) {
            nextColor++;
            if (nextColor >= ARGUMENT_STYLES.size()) {
                nextColor = 0;
            }
            int start2 = Math.max(argument.getRange().getStart() - offset, 0);
            if (start2 >= text.length()) {
                break;
            }
            int end = Math.min(argument.getRange().getEnd() - offset, text.length());
            if (end > 0) {
                parts.add(FormattedCharSequence.forward(text.substring(unformattedStart, start2), LITERAL_STYLE));
                parts.add(FormattedCharSequence.forward(text.substring(start2, end), ARGUMENT_STYLES.get(nextColor)));
                unformattedStart = end;
            }
        }
        if (currentParse.getReader().canRead() && (start = Math.max(currentParse.getReader().getCursor() - offset, 0)) < text.length()) {
            int end2 = Math.min(start + currentParse.getReader().getRemainingLength(), text.length());
            parts.add(FormattedCharSequence.forward(text.substring(unformattedStart, start), LITERAL_STYLE));
            parts.add(FormattedCharSequence.forward(text.substring(start, end2), UNPARSED_STYLE));
            unformattedStart = end2;
        }
        parts.add(FormattedCharSequence.forward(text.substring(unformattedStart), LITERAL_STYLE));
        return FormattedCharSequence.composite(parts);
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (!extractSuggestions(graphics)) {
            extractUsage(graphics);
        }
    }

    public boolean extractSuggestions(final GuiGraphicsExtractor graphics) {
        if (this.suggestions != null) {
            this.suggestions.extractRenderState(graphics);
            return true;
        }
        return false;
    }

    public void extractUsage(final GuiGraphicsExtractor graphics) {
        int y = 0;
        for (FormattedCharSequence line : this.commandUsage) {
            int lineY = this.anchorToBottom ? (this.screen.height - 27) - (12 * y) : 72 + (12 * y);
            graphics.fill(this.commandUsagePosition - 1, lineY, this.commandUsagePosition + this.commandUsageWidth + 1, lineY + 12, this.fillColor);
            graphics.text(this.font, line, this.commandUsagePosition, lineY + 2, -1);
            y++;
        }
    }

    public Component getNarrationMessage() {
        if (this.suggestions != null) {
            return CommonComponents.NEW_LINE.copy().append(this.suggestions.getNarrationMessage());
        }
        return CommonComponents.EMPTY;
    }

    public boolean hasAllowedInput() {
        if (this.currentParseIsMessage && !this.messagesAllowed) {
            return false;
        }
        if (this.currentParseIsCommand && !this.commandsAllowed) {
            return false;
        }
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/CommandSuggestions$SuggestionsList.class */
    public class SuggestionsList implements Renderable {
        private final Rect2i rect;
        private final String originalContents;
        private final List<Suggestion> suggestionList;
        private int offset;
        private int current;
        private Vec2 lastMouse;
        private boolean tabCycles;
        private int lastNarratedEntry;
        final /* synthetic */ CommandSuggestions this$0;

        private SuggestionsList(final CommandSuggestions this$0, final int x, final int y, final int width, final List<Suggestion> suggestionList, final boolean immediateNarration) {
            int i;
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.lastMouse = Vec2.ZERO;
            int listX = x - (this$0.input.isBordered() ? 0 : 1);
            if (this$0.anchorToBottom) {
                i = (y - 3) - (Math.min(suggestionList.size(), this$0.suggestionLineLimit) * 12);
            } else {
                i = y - (this$0.input.isBordered() ? 1 : 0);
            }
            int listY = i;
            this.rect = new Rect2i(listX, listY, width + 1, Math.min(suggestionList.size(), this$0.suggestionLineLimit) * 12);
            this.originalContents = this$0.input.getValue();
            this.lastNarratedEntry = immediateNarration ? -1 : 0;
            this.suggestionList = suggestionList;
            select(0);
        }

        @Override // net.minecraft.client.gui.components.Renderable
        public void extractRenderState(final GuiGraphicsExtractor graphics) {
            Message tooltip;
            int limit = Math.min(this.suggestionList.size(), this.this$0.suggestionLineLimit);
            boolean hasPrevious = this.offset > 0;
            boolean hasNext = this.suggestionList.size() > this.offset + limit;
            boolean limited = hasPrevious || hasNext;
            boolean mouseMoved = (this.lastMouse.x == ((float) graphics.mouseX()) && this.lastMouse.y == ((float) graphics.mouseY())) ? false : true;
            if (mouseMoved) {
                this.lastMouse = new Vec2(graphics.mouseX(), graphics.mouseY());
            }
            if (limited) {
                graphics.fill(this.rect.getX(), this.rect.getY() - 1, this.rect.getX() + this.rect.getWidth(), this.rect.getY(), this.this$0.fillColor);
                graphics.fill(this.rect.getX(), this.rect.getY() + this.rect.getHeight(), this.rect.getX() + this.rect.getWidth(), this.rect.getY() + this.rect.getHeight() + 1, this.this$0.fillColor);
                if (hasPrevious) {
                    for (int x = 0; x < this.rect.getWidth(); x++) {
                        if (x % 2 == 0) {
                            graphics.fill(this.rect.getX() + x, this.rect.getY() - 1, this.rect.getX() + x + 1, this.rect.getY(), -1);
                        }
                    }
                }
                if (hasNext) {
                    for (int x2 = 0; x2 < this.rect.getWidth(); x2++) {
                        if (x2 % 2 == 0) {
                            graphics.fill(this.rect.getX() + x2, this.rect.getY() + this.rect.getHeight(), this.rect.getX() + x2 + 1, this.rect.getY() + this.rect.getHeight() + 1, -1);
                        }
                    }
                }
            }
            boolean hovered = false;
            for (int i = 0; i < limit; i++) {
                Suggestion suggestion = this.suggestionList.get(i + this.offset);
                graphics.fill(this.rect.getX(), this.rect.getY() + (12 * i), this.rect.getX() + this.rect.getWidth(), this.rect.getY() + (12 * i) + 12, this.this$0.fillColor);
                if (graphics.mouseX() > this.rect.getX() && graphics.mouseX() < this.rect.getX() + this.rect.getWidth() && graphics.mouseY() > this.rect.getY() + (12 * i) && graphics.mouseY() < this.rect.getY() + (12 * i) + 12) {
                    if (mouseMoved) {
                        select(i + this.offset);
                    }
                    hovered = true;
                }
                graphics.text(this.this$0.font, suggestion.getText(), this.rect.getX() + 1, this.rect.getY() + 2 + (12 * i), i + this.offset == this.current ? CommonColors.YELLOW : -5592406);
            }
            if (hovered && (tooltip = this.suggestionList.get(this.current).getTooltip()) != null) {
                graphics.setTooltipForNextFrame(this.this$0.font, ComponentUtils.fromMessage(tooltip), graphics.mouseX(), graphics.mouseY());
            }
            if (this.rect.contains(graphics.mouseX(), graphics.mouseY())) {
                graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
        }

        public boolean mouseClicked(final MouseButtonEvent event) {
            if (!event.isLeftMouse()) {
                return false;
            }
            int x = (int) event.x();
            int y = (int) event.y();
            if (!this.rect.contains(x, y)) {
                return false;
            }
            int line = ((y - this.rect.getY()) / 12) + this.offset;
            if (line >= 0 && line < this.suggestionList.size()) {
                select(line);
                useSuggestion();
                return true;
            }
            return true;
        }

        public boolean mouseScrolled(final double scroll) {
            int mouseX = (int) this.this$0.minecraft.mouseHandler.getScaledXPos(this.this$0.minecraft.getWindow());
            int mouseY = (int) this.this$0.minecraft.mouseHandler.getScaledYPos(this.this$0.minecraft.getWindow());
            if (this.rect.contains(mouseX, mouseY)) {
                this.offset = Math.clamp((int) (this.offset - scroll), 0, Math.max(this.suggestionList.size() - this.this$0.suggestionLineLimit, 0));
                return true;
            }
            return false;
        }

        public boolean keyPressed(final KeyEvent event) {
            if (event.isUp()) {
                cycle(-1);
                this.tabCycles = false;
                return true;
            } else if (event.isDown()) {
                cycle(1);
                this.tabCycles = false;
                return true;
            } else if (event.isCycleFocus()) {
                if (this.tabCycles) {
                    cycle(event.hasShiftDown() ? -1 : 1);
                }
                useSuggestion();
                return true;
            } else if (event.isEscape()) {
                this.this$0.hide();
                this.this$0.input.setSuggestion(null);
                return true;
            } else {
                return false;
            }
        }

        public void cycle(final int direction) {
            select(this.current + direction);
            int first = this.offset;
            int last = (this.offset + this.this$0.suggestionLineLimit) - 1;
            if (this.current < first) {
                this.offset = Math.clamp(this.current, 0, Math.max(this.suggestionList.size() - this.this$0.suggestionLineLimit, 0));
            } else if (this.current > last) {
                this.offset = Math.clamp((this.current + this.this$0.lineStartOffset) - this.this$0.suggestionLineLimit, 0, Math.max(this.suggestionList.size() - this.this$0.suggestionLineLimit, 0));
            }
        }

        public void select(final int index) {
            this.current = index;
            if (this.current < 0) {
                this.current += this.suggestionList.size();
            }
            if (this.current >= this.suggestionList.size()) {
                this.current -= this.suggestionList.size();
            }
            Suggestion suggestion = this.suggestionList.get(this.current);
            this.this$0.input.setSuggestion(CommandSuggestions.calculateSuggestionSuffix(this.this$0.input.getValue(), suggestion.apply(this.originalContents)));
            if (this.lastNarratedEntry != this.current) {
                this.this$0.minecraft.getNarrator().saySystemNow(getNarrationMessage());
            }
        }

        public void useSuggestion() {
            Suggestion suggestion = this.suggestionList.get(this.current);
            this.this$0.keepSuggestions = true;
            this.this$0.input.setValue(suggestion.apply(this.originalContents));
            int end = suggestion.getRange().getStart() + suggestion.getText().length();
            this.this$0.input.setCursorPosition(end);
            this.this$0.input.setHighlightPos(end);
            select(this.current);
            this.this$0.keepSuggestions = false;
            this.tabCycles = true;
        }

        private Component getNarrationMessage() {
            this.lastNarratedEntry = this.current;
            Suggestion suggestion = this.suggestionList.get(this.current);
            Message tooltip = suggestion.getTooltip();
            if (tooltip != null) {
                return Component.translatable("narration.suggestion.tooltip", Integer.valueOf(this.current + 1), Integer.valueOf(this.suggestionList.size()), suggestion.getText(), Component.translationArg(tooltip));
            }
            return Component.translatable("narration.suggestion", Integer.valueOf(this.current + 1), Integer.valueOf(this.suggestionList.size()), suggestion.getText());
        }
    }
}
