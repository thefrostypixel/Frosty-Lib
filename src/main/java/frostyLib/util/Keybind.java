package frostyLib.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public class Keybind {
    public static InputConstants.Key key(InputWithModifiers event) {
        if (event instanceof KeyEvent keyEvent) {
            return InputConstants.getKey(keyEvent);
        } else if (event instanceof MouseButtonEvent mouseEvent) {
            return InputConstants.Type.MOUSE.getOrCreate(mouseEvent.button());
        } else if (event instanceof MouseButtonInfo buttonInfo) {
            return InputConstants.Type.MOUSE.getOrCreate(buttonInfo.button());
        }
        return InputConstants.UNKNOWN;
    }
    public static InputConstants.Key key(KeyMapping mapping) {
        return InputConstants.getKey(mapping.saveString());
    }

    public static boolean matches(InputConstants.Key key, InputConstants.Key keybind) {
        return key != null && keybind != null && !keybind.equals(InputConstants.UNKNOWN) && key.equals(keybind);
    }
    public static boolean matches(InputWithModifiers event, InputConstants.Key keybind) {
        return matches(key(event), keybind);
    }

    public static boolean matches(InputConstants.Key key, KeyMapping mapping) {
        return matches(key, key(mapping));
    }
    public static boolean matches(InputWithModifiers event, KeyMapping mapping) {
        return matches(event, key(mapping));
    }

    public static boolean matches(InputConstants.Key key, InputConstants.Key... keybinds) {
        return keybinds != null && Arrays.stream(keybinds).anyMatch(keybind -> matches(key, keybind));
    }
    public static boolean matches(InputWithModifiers event, InputConstants.Key... keybinds) {
        return matches(key(event), keybinds);
    }

    public static boolean matches(InputConstants.Key key, KeyMapping... mappings) {
        return mappings != null && Arrays.stream(mappings).anyMatch(mapping -> matches(key, mapping));
    }
    public static boolean matches(InputWithModifiers event, KeyMapping... mappings) {
        return mappings != null && Arrays.stream(mappings).anyMatch(mapping -> matches(event, mapping));
    }

    public static boolean matches(InputConstants.Key key, List<InputConstants.Key> keybinds) {
        return keybinds != null && keybinds.stream().anyMatch(keybind -> matches(key, keybind));
    }
    public static boolean matches(InputWithModifiers event, List<InputConstants.Key> keybinds) {
        return matches(key(event), keybinds);
    }

    public static int index(InputConstants.Key key, InputConstants.Key... keybinds) {
        return keybinds == null ? -1 : IntStream.range(0, keybinds.length).filter(i -> matches(key, keybinds[i])).findFirst().orElse(-1);
    }
    public static int index(InputWithModifiers event, InputConstants.Key... keybinds) {
        return index(key(event), keybinds);
    }

    public static int index(InputConstants.Key key, KeyMapping... mappings) {
        return mappings == null ? -1 : IntStream.range(0, mappings.length).filter(i -> matches(key, mappings[i])).findFirst().orElse(-1);
    }
    public static int index(InputWithModifiers event, KeyMapping... mappings) {
        return mappings == null ? -1 : IntStream.range(0, mappings.length).filter(i -> matches(event, mappings[i])).findFirst().orElse(-1);
    }

    public static int index(InputConstants.Key key, List<InputConstants.Key> keybinds) {
        return keybinds == null ? -1 : IntStream.range(0, keybinds.size()).filter(i -> matches(key, keybinds.get(i))).findFirst().orElse(-1);
    }
    public static int index(InputWithModifiers event, List<InputConstants.Key> keybinds) {
        return index(key(event), keybinds);
    }
}
