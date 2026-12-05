package frostyLib.option;

/*? if <26.4-* {*//*import net.minecraft.client.Minecraft;*//*?}*/
import net.minecraft.client.gui.GuiGraphicsExtractor;
/*? if >=26.4-* {*/import net.minecraft.client.gui.GuiPipeline;/*?}*/
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
/*? if <26.4-* {*//*import net.minecraft.client.renderer.RenderPipelines;*//*?}*/
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

class ListWidget extends AbstractContainerWidget {
    private static final Identifier menuListBackground = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    /*? if <26.4-* {*//*private static final Identifier inworldMenuListBackground = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");*//*?}*/

    public final List<Option> options;

    public ListWidget(List<Option> options) {
        super(0, 0, 0, 0, CommonComponents.EMPTY, AbstractScrollArea.defaultSettings(10));
        this.options = options;
    }
    public ListWidget() {
        this(new ArrayList<>());
    }

    public List<AbstractWidget> widgets() {
        return options.stream().filter(Option::visible).flatMap(option -> option.widgets().stream()).collect(Collectors.toList());
    }

    @Override public @NonNull List<? extends GuiEventListener> children() {
        return widgets();
    }

    private int padding = 3;
    public void setPadding(int padding) {
        this.padding = Math.max(3, padding);
    }
    public int getPadding() {
        return padding;
    }

    @Override public double scrollAmount() {
        setScrollAmount(super.scrollAmount());
        return super.scrollAmount();
    }

    @Override protected int scrollBarX() {
        return this.width - Math.max(scrollbarWidth(), padding) + 3;
    }

    private int contentHeight = 4;
    @Override protected int contentHeight() {
        return contentHeight;
    }

    @Override public void extractWidgetRenderState(GuiGraphicsExtractor graphics/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        graphics.blit(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, /*? if <26.4-* {*//*Minecraft.getInstance().level == null ? *//*?}*/menuListBackground/*? if <26.4-* {*//*: inworldMenuListBackground*//*?}*/, getX(), getY(), getRight(), getBottom() + (int) scrollAmount(), getWidth(), getHeight(), 32, 32);
        graphics.blit(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, /*? if <26.4-* {*//*Minecraft.getInstance().level == null ? *//*?}*/Screen.HEADER_SEPARATOR/*? if <26.4-* {*//*: Screen.INWORLD_HEADER_SEPARATOR*//*?}*/, getX(), getY() - 2, 0, 0, getWidth(), 2, 32, 2);
        graphics.blit(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, /*? if <26.4-* {*//*Minecraft.getInstance().level == null ? *//*?}*/Screen.FOOTER_SEPARATOR/*? if <26.4-* {*//*: Screen.INWORLD_FOOTER_SEPARATOR*//*?}*/, getX(), getBottom(), 0, 0, getWidth(), 2, 32, 2);
        graphics.enableScissor(getX(), getY(), getRight(), getBottom());
        int height = 4;
        boolean overflows = false;
        for (Option option : options) {
            if (option.visible()) {
                height += option.height(getWidth() - 2 * padding);
                if (height > getHeight()) {
                    overflows = true;
                    break;
                }
            }
        }
        int width = getWidth() - padding - Math.max(overflows ? scrollbarWidth() : 0, padding);
        height = 4;
        int y = getY() - (int) scrollAmount() - 2;
        for (Option option : options) {
            if (option.visible()) {
                if (y + height <= getY() + getHeight()) {
                    if (getY() <= y + height) {
                        height += option.render(graphics, padding, y + height, width/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
                    } else {
                        int optionHeight = option.height(width);
                        height += 0 <= y + height + optionHeight ? option.render(graphics, padding, y + height, width/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/) : optionHeight;
                    }
                } else {
                    height += option.height(width);
                }
            }
        }
        contentHeight = height;
        graphics.disableScissor();
        extractScrollbar(graphics/*? if <26.4-* {*//*, mouseX, mouseY*//*?}*/);
    }

    @Override public void updateWidgetNarration(@NonNull NarrationElementOutput output) {}

    public static class Option {
        private BooleanSupplier visible = () -> true;
        public Option visible(BooleanSupplier visible) {
            this.visible = visible;
            return this;
        }
        public Option visible(boolean visible) {
            return visible(() -> visible);
        }
        public boolean visible() {
            return this.visible.getAsBoolean();
        }

        public List<AbstractWidget> widgets() {
            return List.of();
        }

        public int height(int width) {
            return 0;
        }

        public int render(GuiGraphicsExtractor graphics, int x, int y, int width/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
            for (AbstractWidget widget : widgets()) {
                widget.extractRenderState(graphics/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
            }
            return 0;
        }
    }
}
