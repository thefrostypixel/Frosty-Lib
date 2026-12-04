package frostyLib.option;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;

public class TitledGroup extends Group {
    public TitledGroup() {
        super.indentChildren(true);
        button = Button.builder(Component.literal("▼"), button -> collapsed(!collapsed)).build();
    }

    @Override public TitledGroup visible(BooleanSupplier visible) {
        super.visible(visible);
        return this;
    }
    @Override public TitledGroup visible(boolean visible) {
        super.visible(visible);
        return this;
    }

    @Override public TitledGroup indentChildren(boolean indentChildren) {
        super.indentChildren(indentChildren);
        return this;
    }

    private final Button button;
    private boolean collapsable = true;
    public TitledGroup collapsable(boolean collapsable) {
        this.collapsable = collapsable;
        collapsed(collapsed);
        return this;
    }
    public boolean collapsable() {
        return collapsable;
    }

    private boolean collapsed = false;
    public TitledGroup collapsed(boolean collapsed) {
        this.collapsed = collapsable && collapsed;
        button.setMessage(Component.literal(collapsed ? "▶" : "▼"));
        return this;
    }
    public boolean collapsed() {
        return collapsed;
    }

    private Component title = null;
    public TitledGroup title(Component title) {
        this.title = title;
        return this;
    }
    public TitledGroup translatableTitle(String titleKey, Object... args) {
        this.title = Component.translatable(titleKey, args);
        return this;
    }
    public TitledGroup literalTitle(String titleText) {
        this.title = Component.literal(titleText);
        return this;
    }
    public Component title() {
        return title;
    }

    private Component description = null;
    public TitledGroup description(Component description) {
        this.description = description;
        return this;
    }
    public TitledGroup translatableDescription(String descriptionKey, Object... args) {
        this.description = Component.translatable(descriptionKey, args);
        return this;
    }
    public TitledGroup literalDescription(String descriptionText) {
        this.description = Component.literal(descriptionText);
        return this;
    }
    public Component description() {
        return description;
    }

    private final List<AbstractWidget> widgets = new ArrayList<>();
    private final List<Double> widthWeights = new ArrayList<>();

    public TitledGroup addWidget(AbstractWidget widget) {
        return addWidget(widget, 1);
    }
    public TitledGroup addWidget(AbstractWidget widget, double widthWeight) {
        widgets.add(widget);
        widthWeights.add(widthWeight);
        return this;
    }

    @Override public List<AbstractWidget> widgets() {
        List<AbstractWidget> widgets = new ArrayList<>();
        if (collapsable) {
            widgets.add(button);
        }
        widgets.addAll(this.widgets);
        if (!collapsed) {
            widgets.addAll(super.widgets());
        }
        return widgets;
    }

    @Override public int height(int width) {
        return Math.max(collapsable ? 20 : 0, Math.max(title == null ? 0 : 3 + 9 * Minecraft.getInstance().font.split(title, (widgets.isEmpty() ? width : Math.max(width - 200, width - Minecraft.getInstance()./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/.width / 2 + 32)) - (collapsable ? 26 : 0)).size(), widgets.isEmpty() ? 0 : Math.max(20, widgets.stream().mapToInt(AbstractWidget::getHeight).max().orElse(0))));
    }

    @Override public int render(GuiGraphicsExtractor graphics, int x, int y, int width/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        int titleWidth = widgets.isEmpty() ? width : Math.max(width - 200, width - Minecraft.getInstance()./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/.width / 2 + 32);
        List<FormattedCharSequence> lines = title == null ? null : Minecraft.getInstance().font.split(title, titleWidth - (collapsable ? 26 : 0));
        int height = Math.max(collapsable ? 20 : 0, Math.max(title == null ? 0 : 3 + 9 * lines.size(), widgets.isEmpty() ? 0 : Math.max(20, widgets.stream().mapToInt(AbstractWidget::getHeight).max().orElse(0))));
        if (title != null) {
            double textY = y + (height - 9 * lines.size()) / 2. - 8.5;
            for (FormattedCharSequence line : lines) {
                graphics.text(Minecraft.getInstance().font, line, x + (collapsable ? 26 : 0), (int) Math.ceil(textY += 9), CommonColors.WHITE);
            }
        }
        if (collapsable) {
            button.setWidth(20);
            button.setHeight(20);
            button.setX(x);
            button.setY(y + height / 2 - 10);
            button.extractRenderState(graphics/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
        }
        if (!collapsed) {
            if (!widgets.isEmpty()) {
                int widgetsWidth = width - titleWidth;
                double totalWidthWeights = 0;
                for (int i = 0; i < widgets.size(); i++) {
                    totalWidthWeights += widthWeights.get(i);
                }
                int right = x + width;
                int widgetX = right - widgetsWidth;
                for (int i = 0; i < widgets.size(); i++) {
                    if (widgets.get(i) != null) {
                        widgets.get(i).setWidth(i + 1 == widgets.size() ? right - widgetX : (int) (widgetsWidth * widthWeights.get(i) / totalWidthWeights));
                        widgets.get(i).setX(widgetX);
                        widgets.get(i).setY(y + (height - widgets.get(i).getHeight()) / 2);
                        widgets.get(i).extractRenderState(graphics/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
                        widgetX += widgets.get(i).getWidth();
                    }
                }
            }
            return height + super.render(graphics, x, y + height, width/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
        }
        return height;
    }
}
