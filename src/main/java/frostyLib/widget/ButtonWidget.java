package frostyLib.widget;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class ButtonWidget extends Button.Plain {
    public ButtonWidget() {
        super(0, 0, 0, 20, Component.empty(), button -> {}, textSupplier -> Component.empty());
    }

    private Component label = null;
    public ButtonWidget label(Component label) {
        this.setMessage((this.label = label) == null ? Component.empty() : label);
        return this;
    }
    public ButtonWidget translatableLabel(String labelKey, Object... args) {
        this.setMessage((this.label = Component.translatable(labelKey, args)) == null ? Component.empty() : label);
        return this;
    }
    public ButtonWidget literalLabel(String labelText) {
        this.setMessage((this.label = Component.literal(labelText)) == null ? Component.empty() : label);
        return this;
    }
    public Component label() {
        return label;
    }

    private Runnable onPress = null;
    public ButtonWidget onPress(Runnable onPress) {
        this.onPress = onPress;
        return this;
    }
    public Runnable onPress() {
        return onPress;
    }

    public ButtonWidget enabled(boolean enabled) {
        active = enabled;
        return this;
    }
    public boolean enabled() {
        return active;
    }

    @Override public void onPress(@NonNull InputWithModifiers input) {
        if (onPress != null) {
            onPress.run();
        }
    }
}
