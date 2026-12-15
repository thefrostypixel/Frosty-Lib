package frostyLib.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import frostyLib.util.Keybind;
import frostyLib.util.TranslationPath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
/*? if >=26.4-* {*/import net.minecraft.client.gui.GuiPipeline;/*?}*/
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
/*? if <26.4-* {*//*import net.minecraft.client.renderer.RenderPipelines;*//*?}*/
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;

public class SliderWidget<T> extends AbstractWidget {
    private static final Identifier slider = Identifier.withDefaultNamespace("widget/slider");
    private static final Identifier sliderHandle = Identifier.withDefaultNamespace("widget/slider_handle");
    private static final Identifier sliderHandleHighlighted = Identifier.withDefaultNamespace("widget/slider_handle_highlighted");

    public static <T extends Enum<?>> SliderWidget<T> ofSelected(T selected) {
        return new SliderWidget<T>().options((T[]) selected.getDeclaringClass().getEnumConstants()).selected(selected);
    }
    public static <T> SliderWidget<T> ofSelected(T[] options, T selected) {
        return new SliderWidget<T>().options(options).selected(selected);
    }

    public SliderWidget() {
        super(0, 0, 0, 20, Component.empty());
    }

    private T[] options = null;
    public SliderWidget<T> options(T[] options) {
        this.options = options;
        return this;
    }
    public T[] options() {
        return options.clone();
    }

    private T selected = null;
    public SliderWidget<T> selected(T selected) {
        this.selected = selected;
        return this;
    }
    public T selected() {
        return selected;
    }

    private Function<T, Component> text = TranslationPath.Utils::component;
    public SliderWidget<T> text(Function<T, Component> text) {
        this.text = text;
        return this;
    }
    public Function<T, Component> text() {
        return text;
    }

    private Consumer<T> onSlide = null;
    public SliderWidget<T> onSlide(Consumer<T> onSlide) {
        this.onSlide = onSlide;
        return this;
    }
    public Consumer<T> onSlide() {
        return onSlide;
    }

    public SliderWidget<T> enabled(boolean enabled) {
        active = enabled;
        return this;
    }
    public boolean enabled() {
        return active;
    }

    @Override public boolean keyPressed(@NonNull KeyEvent event) {
        if (active && isFocused() && (Keybind.matches(event, InputConstants.getKey("key.keyboard.left")) || Keybind.matches(event, InputConstants.getKey("key.keyboard.right")))) {
            boolean forward = Keybind.matches(event, InputConstants.getKey("key.keyboard.right"));
            if (options != null && 1 < options.length) {
                int index = IntStream.range(0, options.length).filter(i -> options[i] == selected).findFirst().orElse(-1) + (Keybind.matches(event, InputConstants.getKey("key.keyboard.right")) ? 1 : -1);
                selected = options[0 < index ? index < options.length ? index : options.length - 1 : 0];
                if (onSlide != null) {
                    onSlide.accept(selected);
                }
            }
            return true;
        }
        return false;
    }

    private boolean dragging = false;

    @Override public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (active) {
            dragging = true;
            if (options != null && 1 < options.length) {
                int index = (int) (.5 + (event.x() - getX() - 4) * (options.length - 1) / (getWidth() - 8));
                selected = options[0 < index ? index < options.length ? index : options.length - 1 : 0];
            }
        }
    }

    @Override protected void onDrag(@NonNull MouseButtonEvent event, double dx, double dy) {
        onClick(event, false);
    }

    @Override public void onRelease(MouseButtonEvent event) {
        dragging = false;
    }

    @Override public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        boolean focused = active && isFocused();
        graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, slider, getX(), getY(), getWidth(), getHeight());
        if (options != null && 1 < options.length) {
            int index = List.of(options).indexOf(selected);
            graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, focused ? sliderHandleHighlighted : sliderHandle, getX() + (getWidth() - 8) * index / (options.length - 1), getY(), 8, getHeight());
        }
        graphics.centeredText(Minecraft.getInstance().font, text.apply(selected), getX() + getWidth() / 2, getY() + (getHeight() - Minecraft.getInstance().font.lineHeight) / 2, CommonColors.WHITE);
        if (isHovered()) {
            graphics.requestCursor(active ? dragging ? CursorTypes.RESIZE_EW : CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
        }
    }

    @Override public void updateWidgetNarration(@NonNull NarrationElementOutput output) {}
}
