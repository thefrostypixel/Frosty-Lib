package frostyLib.option;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.function.BooleanSupplier;

public class SpaceOption extends ListWidget.Option {
    @Override public SpaceOption visible(BooleanSupplier visible) {
        super.visible(visible);
        return this;
    }
    @Override public SpaceOption visible(boolean visible) {
        super.visible(visible);
        return this;
    }

    @Override public int height(int width) {
        return 10;
    }

    @Override public int render(GuiGraphicsExtractor graphics, int x, int y, int width/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        return 10;
    }
}
