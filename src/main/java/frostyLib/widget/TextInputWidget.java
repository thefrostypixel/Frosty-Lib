package frostyLib.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import frostyLib.util.Keybind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
/*? if >=26.4-* {*/import net.minecraft.client.gui.GuiPipeline;/*?}*/
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.*;
/*? if <26.4-* {*//*import net.minecraft.client.renderer.RenderPipelines;*//*?}*/
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public class TextInputWidget extends AbstractWidget {
    private static final Identifier textField = Identifier.withDefaultNamespace("widget/text_field");
    private static final Identifier textFieldHighlighted = Identifier.withDefaultNamespace("widget/text_field_highlighted");

    public TextInputWidget() {
        super(0, 0, 0, 20, Component.empty());
    }

    private final List<String> text = new ArrayList<>(List.of(""));
    public TextInputWidget text(String text) {
        if (multiLine) {
            this.text.clear();
            this.text.addAll(List.of(text.split("\n", -1)));
        } else {
            this.text.clear();
            this.text.add(text.replace("\n", ""));
        }
        if (isFocused()) {
            cursorLine = Math.min(cursorLine, this.text.size());
            cursorIndex = Math.min(cursorIndex, this.text.get(cursorLine).length());
            highlightLine = Math.min(highlightLine, this.text.size());
            highlightIndex = Math.min(highlightIndex, this.text.get(highlightLine).length());
        } else {
            cursorLine = highlightLine = this.text.size() - 1;
            cursorIndex = highlightIndex = this.text.getLast().length();
        }
        return this;
    }
    public String text() {
        return String.join("\n", text);
    }

    private boolean multiLine = false;
    public TextInputWidget multiLine(boolean multiLine) {
        this.multiLine = multiLine;
        if (!multiLine && 1 < text.size()) {
            String text = text();
            this.text.clear();
            this.text.add(text);
        }
        return this;
    }
    public boolean multiLine() {
        return multiLine;
    }

    private UnaryOperator<String> modifyInsert = null;
    public TextInputWidget modifyInsert(UnaryOperator<String> modifyInsert) {
        this.modifyInsert = modifyInsert;
        return this;
    }
    public UnaryOperator<String> modifyInsert() {
        return modifyInsert;
    }

    private Consumer<String> onEdit = null;
    public TextInputWidget onEdit(Consumer<String> onEdit) {
        this.onEdit = onEdit;
        return this;
    }
    public Consumer<String> onEdit() {
        return onEdit;
    }

    public TextInputWidget enabled(boolean enabled) {
        active = enabled;
        return this;
    }
    public boolean enabled() {
        return active;
    }

    private final Font font = Minecraft.getInstance().font;
    private @Nullable IMEPreeditOverlay preeditOverlay = null;
    private long focusStart = 0;
    private int scroll = 0;
    private int cursorLine = 0;
    private int cursorIndex = 0;
    private int highlightLine = 0;
    private int highlightIndex = 0;

    private void insert(String string) {
        removeHighlighted();
        string = modifyInsert == null ? string : modifyInsert.apply(string);
        String[] lines = multiLine ? string.split("\n", -1) : new String[]{string.replace("\n", "")};
        if (lines.length == 1) {
            text.set(cursorLine, text.get(cursorLine).substring(0, cursorIndex) + lines[0] + text.get(cursorLine).substring(cursorIndex));
            cursorIndex = highlightIndex += lines[0].length();
        } else {
            text.add(cursorLine + 1, lines[lines.length - 1] + text.get(cursorLine).substring(cursorIndex));
            text.set(cursorLine, text.get(cursorLine).substring(0, cursorIndex) + lines[0]);
            cursorLine++;
            for (int i = 1; i + 1 < lines.length; i++) {
                text.add(cursorLine++, lines[i]);
            }
            cursorIndex = highlightIndex = lines[lines.length - 1].length();
            highlightLine = cursorLine;
        }
        edited();
    }

    private void edited() {
        setHeight(font.lineHeight * text.size() + 11);
        focusStart = Util.getMillis();
        if (onEdit != null) {
            onEdit.accept(text());
        }
    }

    private int closestIndex(String text, int x) {
        if (x < 0) {
            return 0;
        }
        int currentX = 0;
        for (int i = 0; i < text.length(); i++) {
            int charWidth = font.width(String.valueOf(text.charAt(i)));
            if (x < currentX + charWidth / 2) {
                return i;
            }
            currentX += charWidth;
        }
        return text.length();
    }

    private boolean removeHighlighted() {
        if (cursorLine == highlightLine && cursorIndex == highlightIndex) {
            return false;
        }
        int startLine = Math.min(cursorLine, highlightLine);
        int startIndex = cursorLine < highlightLine ? cursorIndex : highlightLine < cursorLine ? highlightIndex : Math.min(cursorIndex, highlightIndex);
        int endLine = Math.max(cursorLine, highlightLine);
        int endIndex = cursorLine < highlightLine ? highlightIndex : highlightLine < cursorLine ? cursorIndex : Math.max(cursorIndex, highlightIndex);
        text.set(startLine, text.get(startLine).substring(0, startIndex) + text.get(endLine).substring(endIndex));
        while (startLine < endLine) {
            text.remove(endLine--);
        }
        cursorLine = highlightLine = startLine;
        cursorIndex = highlightIndex = startIndex;
        return true;
    }

    @Override public void setFocused(boolean focused) {
        super.setFocused(focused);
        Minecraft.getInstance().onTextInputFocusChange(this, focused);
        if (focused) {
            focusStart = Util.getMillis();
        } else {
            cursorLine = highlightLine = text.size() - 1;
            cursorIndex = highlightIndex = text.getLast().length();
        }
    }

    @Override public boolean keyPressed(@NonNull KeyEvent event) {
        if (!active || !isFocused() || Keybind.matches(event, InputConstants.getKey("key.keyboard.tab"))) {
            return false;
        }
        if (event.isSelectAll()) {
            highlightLine = highlightIndex = 0;
            cursorLine = text.size() - 1;
            cursorIndex = text.getLast().length();
            return true;
        }
        else if (event.isCopy() || event.isCut()) {
            if (cursorLine != highlightLine || cursorIndex != highlightIndex) {
                if (cursorLine == highlightLine) {
                    Minecraft.getInstance().keyboardHandler.setClipboard(text.get(cursorLine).substring(Math.min(cursorIndex, highlightIndex), Math.max(cursorIndex, highlightIndex)));
                } else {
                    StringBuilder string = new StringBuilder(text.get(Math.min(cursorLine, highlightLine)).substring(cursorLine < highlightLine ? cursorIndex : highlightIndex));
                    for (int i = Math.min(cursorLine, highlightLine) + 1; i < Math.max(cursorLine, highlightLine); i++) {
                        string.append("\n").append(text.get(i));
                    }
                    Minecraft.getInstance().keyboardHandler.setClipboard(string + "\n" + text.get(cursorLine).substring(0, cursorLine < highlightLine ? highlightIndex : cursorIndex));
                }
                if (event.isCut()) {
                    removeHighlighted();
                    edited();
                }
            }
            return true;
        }
        else if (event.isPaste()) {
            insert(Minecraft.getInstance().keyboardHandler.getClipboard().replace("\r", ""));
            return true;
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.right")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.up")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.down"))) {
            if (event.hasShiftDown()) {
                if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left"))) {
                    if (0 < cursorIndex) {
                        cursorIndex--;
                    } else if (0 < cursorLine) {
                        cursorLine--;
                        cursorIndex = text.get(cursorLine).length();
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.right"))) {
                    if (cursorIndex < text.get(cursorLine).length()) {
                        cursorIndex = cursorIndex + 1;
                    } else if (cursorLine + 1 < text.size()) {
                        cursorLine++;
                        cursorIndex = 0;
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.up"))) {
                    if (cursorLine == 0) {
                        cursorIndex = 0;
                    } else {
                        int x = font.width(text.get(cursorLine).substring(0, cursorIndex));
                        cursorLine--;
                        cursorIndex = closestIndex(text.get(cursorLine), x);
                    }
                } else {
                    if (cursorLine + 1 == text.size()) {
                        cursorIndex = text.getLast().length();
                    } else {
                        int x = font.width(text.get(cursorLine).substring(0, cursorIndex));
                        cursorLine++;
                        cursorIndex = closestIndex(text.get(cursorLine), x);
                    }
                }
            }
            else if (cursorLine == highlightLine && cursorIndex == highlightIndex) {
                if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left"))) {
                    if (0 < cursorIndex) {
                        cursorIndex = highlightIndex = cursorIndex - 1;
                    } else if (0 < cursorLine) {
                        cursorLine = highlightLine = cursorLine - 1;
                        cursorIndex = highlightIndex = text.get(cursorLine).length();
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.right"))) {
                    if (cursorIndex < text.get(cursorLine).length()) {
                        cursorIndex = highlightIndex = cursorIndex + 1;
                    } else if (cursorLine + 1 < text.size()) {
                        cursorLine = highlightLine = cursorLine + 1;
                        cursorIndex = highlightIndex = 0;
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.up"))) {
                    if (cursorLine == 0) {
                        cursorIndex = highlightIndex = 0;
                    } else {
                        int x = font.width(text.get(cursorLine).substring(0, cursorIndex));
                        cursorLine = highlightLine = cursorLine - 1;
                        cursorIndex = highlightIndex = closestIndex(text.get(cursorLine), x);
                    }
                } else {
                    if (cursorLine + 1 == text.size()) {
                        cursorIndex = highlightIndex = text.getLast().length();
                    } else {
                        int x = font.width(text.get(cursorLine).substring(0, cursorIndex));
                        cursorLine = highlightLine = cursorLine + 1;
                        cursorIndex = highlightIndex = closestIndex(text.get(cursorLine), x);
                    }
                }
            }
            else {
                if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.up"))) {
                    if (cursorLine < highlightLine) {
                        highlightLine = cursorLine;
                        highlightIndex = cursorIndex;
                    } else if (highlightLine < cursorLine) {
                        cursorLine = highlightLine;
                        cursorIndex = highlightIndex;
                    } else if (cursorIndex < highlightIndex) {
                        highlightIndex = cursorIndex;
                    } else if (highlightIndex < cursorIndex) {
                        cursorIndex = highlightIndex;
                    }
                }
                else {
                    if (cursorLine < highlightLine) {
                        cursorLine = highlightLine;
                        cursorIndex = highlightIndex;
                    } else if (highlightLine < cursorLine) {
                        highlightLine = cursorLine;
                        highlightIndex = cursorIndex;
                    } else if (cursorIndex < highlightIndex) {
                        cursorIndex = highlightIndex;
                    } else if (highlightIndex < cursorIndex) {
                        highlightIndex = cursorIndex;
                    }
                }
            }
            focusStart = Util.getMillis();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.home")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.page.up"))) {
            cursorLine = highlightLine = 0;
            cursorIndex = highlightIndex = 0;
            focusStart = Util.getMillis();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.end")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.page.down"))) {
            cursorLine = highlightLine = text.size() - 1;
            cursorIndex = highlightIndex = text.getLast().length();
            focusStart = Util.getMillis();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.backspace"))) {
            if (!removeHighlighted()) {
                if (0 < cursorIndex) {
                    text.set(cursorLine, text.get(cursorLine).substring(0, cursorIndex - 1) + text.get(cursorLine).substring(cursorIndex));
                    cursorIndex = --highlightIndex;
                } else if (0 < cursorLine) {
                    String upper = text.get(cursorLine - 1);
                    text.set(cursorLine - 1, upper + text.remove(cursorLine));
                    cursorLine = --highlightLine;
                    cursorIndex = highlightIndex = upper.length();
                }
            }
            edited();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.delete"))) {
            if (!removeHighlighted()) {
                if (cursorIndex < text.get(cursorLine).length()) {
                    text.set(cursorLine, text.get(cursorLine).substring(0, cursorIndex) + text.get(cursorLine).substring(cursorIndex + 1));
                } else if (cursorLine + 1 < text.size()) {
                    text.set(cursorLine, text.get(cursorLine) + text.remove(cursorLine + 1));
                }
            }
            edited();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.enter")) && multiLine) {
            insert("\n");
        }
        return true;
    }

    @Override public boolean preeditUpdated(final @Nullable PreeditEvent event) {
        preeditOverlay = event == null ? null : new IMEPreeditOverlay(event, font, font.lineHeight + 1);
        return true;
    }

    /*? if >=26.3-* {*/@Override public boolean capturesInput() {
        return active && isFocused();
    }/*?}*/

    @Override public boolean charTyped(@NonNull CharacterEvent event) {
        if (active && isFocused()) {
            insert(event.codepointAsString());
            return true;
        }
        return false;
    }

    @Override public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        cursorLine = Math.clamp((int) (event.y() - getY() - 6) / font.lineHeight, 0, text.size() - 1);
        cursorIndex = closestIndex(text.get(cursorLine), (int) event.x() - getX() - 4 + scroll);
        if (!event.hasShiftDown()) {
            highlightLine = cursorLine;
            highlightIndex = cursorIndex;
        }
    }

    @Override protected void onDrag(@NonNull MouseButtonEvent event, double dx, double dy) {
        cursorLine = Math.clamp((int) (event.y() - getY() - 6) / font.lineHeight, 0, text.size() - 1);
        cursorIndex = closestIndex(text.get(cursorLine), (int) event.x() - getX() - 4 + scroll);
    }

    @Override public void playDownSound(@NonNull SoundManager soundManager) {}

    @Override public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        boolean focused = active && isFocused();
        graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, focused ? textFieldHighlighted : textField, getX(), getY(), getWidth(), getHeight());
        int cursorX = font.width(text.get(cursorLine).substring(0, cursorIndex));
        scroll = isFocused() ? Math.min(Math.min(Math.max(scroll, cursorX - getWidth() + 8), cursorX), Math.max(0, text.stream().mapToInt(font::width).max().orElse(0) - getWidth() + 8)) : 0;
        int x = getX() + 4 - scroll;
        int y = getY() + 5;
        cursorX += x;
        int cursorY = y + font.lineHeight * cursorLine;
        graphics.enableScissor(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1);
        for (int i = 0; i < text.size(); i++) {
            String line = text.get(i);
            graphics.text(font, line, x, y + 1, active ? 0xFFE0E0E0 : 0xFF707070);
            if (focused) {
                int startLine = Math.min(cursorLine, highlightLine);
                int startIndex = cursorLine < highlightLine ? cursorIndex : highlightLine < cursorLine ? highlightIndex : Math.min(cursorIndex, highlightIndex);
                int endLine = Math.max(cursorLine, highlightLine);
                int endIndex = cursorLine < highlightLine ? highlightIndex : highlightLine < cursorLine ? cursorIndex : Math.max(cursorIndex, highlightIndex);
                if (startLine <= i && i <= endLine) {
                    if (startLine == i) {
                        if (endLine != i) {
                            graphics.textHighlight(x + font.width(line.substring(0, startIndex)), y, x + font.width(line + " "), y + font.lineHeight, true);
                        } else if (startIndex != endIndex) {
                            graphics.textHighlight(x + font.width(line.substring(0, startIndex)), y, x + font.width(line.substring(0, endIndex)), y + font.lineHeight, true);
                        }
                    } else if (endLine == i) {
                        graphics.textHighlight(x, y, x + font.width(line.substring(0, endIndex)), y + font.lineHeight, true);
                    } else {
                        graphics.textHighlight(x, y, x + font.width(line + " "), y + font.lineHeight, true);
                    }
                }
            }
            y += font.lineHeight;
        }
        if (focused && TextCursorUtils.isCursorVisible(Util.getMillis() - focusStart)) {
            graphics.fill(cursorX, cursorY, cursorX + 1, cursorY + font.lineHeight, 0xFFE0E0E0);
        }
        graphics.disableScissor();
        if (preeditOverlay != null) {
            preeditOverlay.updateInputPosition(cursorX, cursorY);
            graphics.setPreeditOverlay(preeditOverlay);
        } else if (focused) {
            Minecraft.getInstance().textInputManager().setTextInputArea(cursorX, cursorY, cursorX, cursorY + font.lineHeight);
        }
        if (isHovered()) {
            graphics.requestCursor(active ? CursorTypes.IBEAM : CursorTypes.NOT_ALLOWED);
        }
    }

    @Override public void updateWidgetNarration(@NonNull NarrationElementOutput output) {}
}
