package frostyLib.widget;

import com.mojang.blaze3d.platform.InputConstants;
import frostyLib.util.TranslationPath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import org.jspecify.annotations.NonNull;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;

public class CycleButtonWidget<T> extends Button.Plain {
    public static <T extends Enum<?>> CycleButtonWidget<T> ofSelected(T selected) {
        return new CycleButtonWidget<T>().options((T[]) selected.getDeclaringClass().getEnumConstants()).selected(selected);
    }
    public static <T> CycleButtonWidget<T> ofSelected(T[] options, T selected) {
        return new CycleButtonWidget<T>().options(options).selected(selected);
    }
    public static CycleButtonWidget<Boolean> ofSelected(boolean selected) {
        return new CycleButtonWidget<Boolean>().options(new Boolean[]{true, false}).selected(selected);
    }

    public CycleButtonWidget() {
        super(0, 0, 0, 20, Component.empty(), button -> {}, textSupplier -> Component.empty());
    }

    private T[] options = null;
    public CycleButtonWidget<T> options(T[] options) {
        this.options = options;
        return this;
    }
    public T[] options() {
        return options.clone();
    }

    private T selected = null;
    public CycleButtonWidget<T> selected(T selected) {
        this.selected = selected;
        setMessage(text.apply(selected));
        return this;
    }
    public T selected() {
        return selected;
    }

    private Function<T, Component> text = t -> t instanceof Cyclable cyclable ? cyclable.text() : TranslationPath.Utils.component(t);
    public CycleButtonWidget<T> text(Function<T, Component> text) {
        this.text = text;
        setMessage(text.apply(selected));
        return this;
    }
    public Function<T, Component> text() {
        return text;
    }

    private Consumer<T> onCycle = null;
    public CycleButtonWidget<T> onCycle(Consumer<T> onCycle) {
        this.onCycle = onCycle;
        return this;
    }
    public Consumer<T> onCycle() {
        return onCycle;
    }

    public void cycle(boolean forward) {
        if (options != null) {
            int index = IntStream.range(0, options.length).filter(i -> options[i] == selected).findFirst().orElse(-1);
            if (index < 0 && options.length > 0) {
                selected = options[0];
            } else if (index > -1 && options.length > 0) {
                selected = options[(index + (forward ? 1 : -1) + options.length) % options.length];
            }
            this.setMessage(text.apply(selected));
            if (onCycle != null) {
                onCycle.accept(selected);
            }
        }
    }

    public CycleButtonWidget<T> enabled(boolean enabled) {
        active = enabled;
        return this;
    }
    public boolean enabled() {
        return active;
    }

    @Override public void onPress(@NonNull InputWithModifiers input) {
        cycle(true);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK/*? if <26.4-* {*//*, 1*//*?}*/));
            cycle(event.button() == InputConstants.MOUSE_BUTTON_LEFT);
            return true;
        }
        return false;
    }

    @Deprecated(forRemoval = true) // 26.4 - 1.5.1
    public interface Cyclable {
        @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface TranslationPath {
            String value();
        }

        default MutableComponent text() {
            TranslationPath path = (this instanceof Enum<?> e ? e.getDeclaringClass() : getClass()).getAnnotation(TranslationPath.class);
            String name = this instanceof Enum<?> e ? e.name() : toString();
            name = name.isEmpty() ? "" : Character.toLowerCase(name.charAt(0)) + name.substring(1);
            return path != null ? Component.translatable(path.value() + "." + name) : Component.literal(name);
        }
    }

    @Deprecated(forRemoval = true) // 26.4 - 1.5.1
    public enum Togglable implements Cyclable {
        On(true, Component.translatable("options.on")), Off(false, Component.translatable("options.off"));

        Togglable(boolean bool, MutableComponent text) {
            this.bool = bool;
            this.text = text;
        }

        public final boolean bool;

        private final MutableComponent text;
        @Override public MutableComponent text() {
            return text;
        }
    }
}
