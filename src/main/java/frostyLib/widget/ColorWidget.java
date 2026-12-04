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

import java.util.function.IntConsumer;
import java.util.stream.Stream;

public class ColorWidget extends AbstractWidget {
    private static final Identifier textField = Identifier.withDefaultNamespace("widget/text_field");
    private static final Identifier textFieldHighlighted = Identifier.withDefaultNamespace("widget/text_field_highlighted");

    public ColorWidget() {
        super(0, 0, 0, 20, Component.empty());
    }

    private int color = 0;
    private String text = "00000000";
    public ColorWidget color(int color) {
        text = String.format("%08X", this.color = color);
        text = text.substring(2) + text.substring(0, 2);
        if (!isFocused()) {
            cursorIndex = highlightIndex = 8;
        }
        return this;
    }
    public int color() {
        return color;
    }

    private IntConsumer onChange = null;
    public ColorWidget onChange(IntConsumer onChange) {
        this.onChange = onChange;
        return this;
    }
    public IntConsumer onChange() {
        return onChange;
    }

    public ColorWidget enabled(boolean enabled) {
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
    private int cursorIndex = 0;
    private int highlightIndex = 0;

    private void insert(String string) {
        removeHighlighted();
        string = string.toUpperCase().replaceAll("[^0-9A-F]+", "");
        text = text.substring(0, cursorIndex) + string + text.substring(cursorIndex);
        cursorIndex = highlightIndex += string.length();
        if (8 < cursorIndex) {
            text = text.substring(cursorIndex - 8);
            cursorIndex = highlightIndex = 8;
        }
        if (8 < text.length()) {
            text = text.substring(0, 8);
        }
        edited();
    }

    private void edited() {
        color = switch (text.length()) {
            case 1 -> {
                int n = 17 * Integer.parseInt(text, 16);
                yield 0xFF000000 + (n << 16) + (n << 8) + n;
            }
            case 2 -> {
                int n = Integer.parseInt(text, 16);
                yield 0xFF000000 + (n << 16) + (n << 8) + n;
            }
            case 3 -> 0xFF000000 + (17 * Integer.parseInt(text.substring(0, 1), 16) << 16) + (17 * Integer.parseInt(text.substring(1, 2), 16) << 8) + 17 * Integer.parseInt(text.substring(2), 16);
            case 4, 5 -> (17 * Integer.parseInt(text.substring(3), 16) << 24) + (17 * Integer.parseInt(text.substring(0, 1), 16) << 16) + (17 * Integer.parseInt(text.substring(1, 2), 16) << 8) + 17 * Integer.parseInt(text.substring(2, 3), 16);
            case 6, 7 -> 0xFF000000 + (Integer.parseInt(text.substring(0, 2), 16) << 16) + (Integer.parseInt(text.substring(2, 4), 16) << 8) + Integer.parseInt(text.substring(4, 6), 16);
            case 8 -> (Integer.parseInt(text.substring(6), 16) << 24) + (Integer.parseInt(text.substring(0, 2), 16) << 16) + (Integer.parseInt(text.substring(2, 4), 16) << 8) + Integer.parseInt(text.substring(4, 6), 16);
            default -> 0;
        };
        focusStart = Util.getMillis();
        if (onChange != null) {
            onChange.accept(color);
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
        if (cursorIndex == highlightIndex) {
            return false;
        }
        text = text.substring(0, Math.min(cursorIndex, highlightIndex)) + text.substring(Math.max(cursorIndex, highlightIndex));
        cursorIndex = highlightIndex = Math.min(cursorIndex, highlightIndex);
        return true;
    }

    @Override public void setFocused(boolean focused) {
        super.setFocused(focused);
        Minecraft.getInstance().onTextInputFocusChange(this, focused);
        if (focused) {
            focusStart = Util.getMillis();
        } else {
            cursorIndex = highlightIndex = text.length();
        }
    }

    @Override public boolean keyPressed(@NonNull KeyEvent event) {
        if (!active || !isFocused() || Keybind.matches(event, InputConstants.getKey("key.keyboard.tab"))) {
            return false;
        }
        if (event.isSelectAll()) {
            highlightIndex = 0;
            cursorIndex = text.length();
            return true;
        }
        else if (event.isCopy() || event.isCut()) {
            if (cursorIndex != highlightIndex) {
                Minecraft.getInstance().keyboardHandler.setClipboard(text.substring(Math.min(cursorIndex, highlightIndex), Math.max(cursorIndex, highlightIndex)));
                if (event.isCut()) {
                    removeHighlighted();
                    edited();
                }
            }
            return true;
        }
        else if (event.isPaste()) {
            insert(Minecraft.getInstance().keyboardHandler.getClipboard());
            return true;
        }
        else if (Stream.of("key.keyboard.left", "key.keyboard.right", "key.keyboard.up", "key.keyboard.down").anyMatch(s -> Keybind.matches(event, InputConstants.getKey(s)))) {
            if (event.hasShiftDown()) {
                if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left"))) {
                    if (0 < cursorIndex) {
                        cursorIndex--;
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.right"))) {
                    if (cursorIndex < text.length()) {
                        cursorIndex++;
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.up"))) {
                    cursorIndex = 0;
                } else {
                    cursorIndex = text.length();
                }
            }
            else if (cursorIndex == highlightIndex) {
                if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left"))) {
                    if (0 < cursorIndex) {
                        cursorIndex = highlightIndex = cursorIndex - 1;
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.right"))) {
                    if (cursorIndex < text.length()) {
                        cursorIndex = highlightIndex = cursorIndex + 1;
                    }
                } else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.up"))) {
                    cursorIndex = highlightIndex = 0;
                } else {
                    cursorIndex = highlightIndex = text.length();
                }
            }
            else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.left")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.up"))) {
                if (cursorIndex < highlightIndex) {
                    highlightIndex = cursorIndex;
                } else if (highlightIndex < cursorIndex) {
                    cursorIndex = highlightIndex;
                }
            }
            else {
                if (cursorIndex < highlightIndex) {
                    cursorIndex = highlightIndex;
                } else if (highlightIndex < cursorIndex) {
                    highlightIndex = cursorIndex;
                }
            }
            focusStart = Util.getMillis();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.home")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.page.up"))) {
            cursorIndex = highlightIndex = 0;
            focusStart = Util.getMillis();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.end")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.page.down"))) {
            cursorIndex = highlightIndex = text.length();
            focusStart = Util.getMillis();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.backspace"))) {
            if (!removeHighlighted()) {
                if (0 < cursorIndex) {
                    text = text.substring(0, cursorIndex - 1) + text.substring(cursorIndex);
                    cursorIndex = --highlightIndex;
                }
            }
            edited();
        }
        else if (Keybind.matches(event, InputConstants.getKey("key.keyboard.delete"))) {
            if (!removeHighlighted()) {
                if (cursorIndex < text.length()) {
                    text = text.substring(0, cursorIndex) + text.substring(cursorIndex + 1);
                }
            }
            edited();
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
        if (event.x() < getX() + 20) {
            highlightIndex = 0;
            cursorIndex = text.length();
        } else {
            cursorIndex = closestIndex(text, (int) event.x() - getX() - 24 + scroll);
            if (!event.hasShiftDown()) {
                highlightIndex = cursorIndex;
            }
        }
    }

    @Override protected void onDrag(@NonNull MouseButtonEvent event, double dx, double dy) {
        if (getX() + 20 < event.x()) {
            cursorIndex = closestIndex(text, (int) event.x() - getX() - 24 + scroll);
        }
    }

    @Override public void playDownSound(@NonNull SoundManager soundManager) {}

    @Override public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        boolean focused = active && isFocused();
        graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, focused ? textFieldHighlighted : textField, getX() + 19, getY(), getWidth() - 19, getHeight());
        graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, focused ? textFieldHighlighted : textField, getX(), getY(), 20, getHeight());
        int x = getX() + 1;
        int y = getY() + 1;
        graphics.fill(x, y, x + 18, y + 18, 0xFFA0A0A0);
        graphics.fill(x, y, x + 9, y + 9, 0xFF707070);
        graphics.fill(x + 9, y + 9, x + 18, y + 18, 0xFF707070);
        graphics.fill(x, y, x + 18, y + 18, color);
        int cursorX = font.width(text.substring(0, cursorIndex));
        scroll = isFocused() ? Math.min(Math.min(Math.max(scroll, cursorX - getWidth() + 28), cursorX), Math.max(0, font.width(text) - getWidth() + 28)) : 0;
        x += 23 - scroll;
        y += 4;
        cursorX += x;
        graphics.enableScissor(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1);
        switch (text.length()) {
            case 1, 2 -> graphics.text(font, text, x, y + 1, active ? 0xFFE0E0E0 : 0xFF707070);
            case 3, 4, 5 -> {
                graphics.text(font, text.substring(0, 1), x, y + 1, active ? 0xFFE04040 : 0xFF702020);
                graphics.text(font, text.substring(1, 2), x + font.width(text.substring(0, 1)), y + 1, active ? 0xFF60E060 : 0xFF307030);
                graphics.text(font, text.substring(2, 3), x + font.width(text.substring(0, 2)), y + 1, active ? 0xFF80A0FF : 0xFF405070);
                if (3 < text.length()) {
                    graphics.text(font, text.substring(3, 4), x + font.width(text.substring(0, 3)), y + 1, active ? 0xFFE0E0E0 : 0xFF707070);
                    if (text.length() == 5) {
                        graphics.text(font, text.substring(4), x + font.width(text.substring(0, 4)), y + 1, active ? 0xFFA0A0A0 : 0xFF505050);
                    }
                }
            }
            case 6, 7, 8 -> {
                graphics.text(font, text.substring(0, 2), x, y + 1, active ? 0xFFE04040 : 0xFF702020);
                graphics.text(font, text.substring(2, 4), x + font.width(text.substring(0, 2)), y + 1, active ? 0xFF60E060 : 0xFF307030);
                graphics.text(font, text.substring(4, 6), x + font.width(text.substring(0, 4)), y + 1, active ? 0xFF80A0FF : 0xFF405070);
                if (text.length() == 7) {
                    graphics.text(font, text.substring(6), x + font.width(text.substring(0, 6)), y + 1, active ? 0xFFA0A0A0 : 0xFF505050);
                } else if (text.length() == 8) {
                    graphics.text(font, text.substring(6), x + font.width(text.substring(0, 6)), y + 1, active ? 0xFFE0E0E0 : 0xFF707070);
                }
            }
        }
        if (focused && cursorIndex != highlightIndex) {
            graphics.textHighlight(x + font.width(text.substring(0, Math.min(cursorIndex, highlightIndex))), y, x + font.width(text.substring(0, Math.max(cursorIndex, highlightIndex))), y + font.lineHeight, true);
        }
        if (focused && TextCursorUtils.isCursorVisible(Util.getMillis() - focusStart)) {
            graphics.fill(cursorX, y, cursorX + 1, y + font.lineHeight, 0xFFE0E0E0);
        }
        graphics.disableScissor();
        if (preeditOverlay != null) {
            preeditOverlay.updateInputPosition(cursorX, y);
            graphics.setPreeditOverlay(preeditOverlay);
        } else if (focused) {
            Minecraft.getInstance().textInputManager().setTextInputArea(cursorX, y, cursorX, y + font.lineHeight);
        }
        if (isHovered()) {
            graphics.requestCursor(active ? /*? if <26.4-* {*//*mouseX*//*?} else {*/Minecraft.getInstance().mouseHandler.getScaledXPos(Minecraft.getInstance().getWindow())/*?}*/ < getX() + 20 ? CursorTypes.POINTING_HAND : CursorTypes.IBEAM : CursorTypes.NOT_ALLOWED);
        }
    }

    @Override public void updateWidgetNarration(@NonNull NarrationElementOutput output) {}
}
