package frostyLib.option;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import frostyLib.widget.ButtonWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
/*? if >=26.4-* {*/import net.minecraft.client.gui.GuiPipeline;/*?}*/
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
/*? if <26.4-* {*//*import net.minecraft.client.renderer.RenderPipelines;*//*?}*/
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TabbedOptionListScreen extends Screen {
    private static final Identifier tab = Identifier.withDefaultNamespace("widget/tab");
    private static final Identifier tabHighlighted = Identifier.withDefaultNamespace("widget/tab_highlighted");
    private static final Identifier tabActive = Identifier.withDefaultNamespace("widget/tab_selected");
    private static final Identifier tabActiveHighlighted = Identifier.withDefaultNamespace("widget/tab_selected_highlighted");

    private final Screen parent;
    public TabbedOptionListScreen(Screen parent, Component title) {
        super(title);
        this.parent = parent;
    }
    public TabbedOptionListScreen(Screen parent, String titleKey) {
        super(Component.translatable(titleKey));
        this.parent = parent;
    }

    private final List<Tab> tabs = new ArrayList<>();

    public TabbedOptionListScreen tabs(Tab... tabs) {
        return tabs(Arrays.asList(tabs));
    }
    public TabbedOptionListScreen tabs(List<Tab> tabs) {
        this.tabs.clear();
        this.tabs.addAll(tabs);
        scrollIntoView();
        return this;
    }

    public Tab leadingTab() {
        tabs.addFirst(new Tab());
        scrollIntoView();
        return tabs.getFirst();
    }
    public TabbedOptionListScreen leadingTab(Tab tab) {
        return leadingTabs(tab);
    }
    public TabbedOptionListScreen leadingTabs(Tab... tabs) {
        return leadingTabs(Arrays.asList(tabs));
    }
    public TabbedOptionListScreen leadingTabs(List<Tab> tabs) {
        this.tabs.addAll(0, tabs);
        scrollIntoView();
        return this;
    }

    public Tab trailingTab() {
        tabs.add(new Tab());
        scrollIntoView();
        return tabs.getLast();
    }
    public TabbedOptionListScreen trailingTab(Tab tab) {
        return trailingTabs(tab);
    }
    public TabbedOptionListScreen trailingTabs(Tab... tabs) {
        return trailingTabs(Arrays.asList(tabs));
    }
    public TabbedOptionListScreen trailingTabs(List<Tab> tabs) {
        this.tabs.addAll(tabs);
        scrollIntoView();
        return this;
    }

    private Tab shown = null;
    public Tab shown() {
        if (tabs.isEmpty()) {
            return shown = null;
        } else if (!tabs.contains(shown)) {
            return shown = tabs.getFirst();
        }
        return shown;
    }
    public TabbedOptionListScreen show(Tab tab) {
        if (tabs.isEmpty()) {
            shown = null;
        } else if (tabs.contains(tab)) {
            shown = tab;
        }
        scrollIntoView();
        return this;
    }

    public final List<ButtonWidget> buttons = new ArrayList<>(List.of(new ButtonWidget().label(CommonComponents.GUI_DONE).onPress(this::onClose)));

    public TabbedOptionListScreen buttons(ButtonWidget... buttons) {
        return buttons(Arrays.asList(buttons));
    }
    public TabbedOptionListScreen buttons(List<ButtonWidget> buttons) {
        this.buttons.clear();
        this.buttons.addAll(buttons);
        return this;
    }

    public TabbedOptionListScreen leadingButton(ButtonWidget button) {
        return leadingButtons(button);
    }
    public TabbedOptionListScreen leadingButtons(ButtonWidget... buttons) {
        return leadingButtons(Arrays.asList(buttons));
    }
    public TabbedOptionListScreen leadingButtons(List<ButtonWidget> buttons) {
        this.buttons.addAll(0, buttons);
        return this;
    }

    public TabbedOptionListScreen trailingButton(ButtonWidget button) {
        return trailingButtons(button);
    }
    public TabbedOptionListScreen trailingButtons(ButtonWidget... buttons) {
        return trailingButtons(Arrays.asList(buttons));
    }
    public TabbedOptionListScreen trailingButtons(List<ButtonWidget> buttons) {
        this.buttons.addAll(buttons);
        return this;
    }

    private int tabScroll = 0;
    private void scrollIntoView() {
        if (shown() != null) {
            int[] tabWidths = tabWidths();
            int tabsWidth = 0;
            for (int width : tabWidths) {
                tabsWidth += width;
            }
            int x = (int) (.5 * width - .5 * tabsWidth);
            for (int i = 0; i < tabs.size(); i++) {
                if (tabs.get(i) == shown) {
                    tabScroll = Math.max(Math.min(tabScroll, x - 18), x + tabWidths[i] - width + 18);
                    return;
                }
                x += tabWidths[i];
            }
        }
    }

    private int[] tabWidths() {
        int tabsWidth = tabs.stream().mapToInt(tab -> tab.label == null ? 0 : font.width(tab.label)).sum();
        return tabs.stream().mapToInt(tab -> tab.label == null ? 0 : font.width(tab.label) + Math.clamp((width - tabsWidth) / tabs.size(), 14, 100) - 1).toArray();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics/*? if <26.4-* {*//*, int mouseX, int mouseY, float deltaTicks*//*?}*/) {
        clearWidgets();
        graphics.centeredText(font, getTitle(), width / 2, 10, CommonColors.WHITE);
        if (shown() != null) {
            int[] tabWidths = tabWidths();
            int tabsWidth = 0;
            for (int width : tabWidths) {
                tabsWidth += width;
            }
            tabScroll = tabsWidth < width ? 0 : Math.clamp(tabScroll, -(tabsWidth - width + 3) / 2, ((tabsWidth - width + 3) / 2));
            int x = (int) (.5 * width - .5 * tabsWidth - tabScroll);
            for (int i = 0; i < tabs.size(); i++) {
                if (Math.abs(minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()) - 38) < 12 && /*Math.abs(minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()) - x - .5 * tabWidths[i]) < .5 * tabWidths[i]*/x <= minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()) && minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()) < x + tabWidths[i]) {
                    graphics.requestCursor(CursorTypes.POINTING_HAND);
                    graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, tabs.get(i) == shown ? tabActiveHighlighted : tabHighlighted, x, 26, tabWidths[i], 22);
                } else {
                    graphics.blitSprite(/*? if <26.4-* {*//*RenderPipelines.GUI_TEXTURED*//*?} else {*/GuiPipeline.TEXTURED/*?}*/, tabs.get(i) == shown ? tabActive : tab, x, 26, tabWidths[i], 22);
                }
                graphics.centeredText(font, tabs.get(i).label, x + (tabWidths[i] + 1) / 2, (tabs.get(i) == shown ? 38 : 40) - font.lineHeight / 2, CommonColors.WHITE);
                x += tabWidths[i];
            }

            shown.setPosition(0, 50);
            shown.setSize(width, height - 84);
            shown.setPadding(32);
            shown.extractRenderState(graphics/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
            addWidget(shown);
            for (AbstractWidget child : shown.widgets()) {
                addWidget(child);
            }
        }
        int buttonWidth = Math.min(200, (width - 40 - (buttons.size() - 1) * 6) / buttons.size());
        int x = (width - buttons.size() * buttonWidth - (buttons.size() - 1) * 6) / 2;
        for (ButtonWidget button : buttons) {
            button.setPosition(x, height - 26);
            button.setWidth(Math.min(width - 40, 200));
            button.setHeight(20);
            button.extractRenderState(graphics/*? if <26.4-* {*//*, mouseX, mouseY, deltaTicks*//*?}*/);
            addWidget(button);
            x += buttonWidth + 6;
        }
    }

    @Override public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        int[] tabWidths = tabWidths();
        int tabsWidth = 0;
        for (int width : tabWidths) {
            tabsWidth += width;
        }
        int x = (int) (event.x() - .5 * width + .5 * tabsWidth + tabScroll);
        if (Math.abs(event.y() - 38) < 12 && x > 0) {
            for (int i = 0; i < tabWidths.length; i++) {
                x -= tabWidths[i];
                if (x < 0) {
                    if (shown() != tabs.get(i)) {
                        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK/*? if <26.4-* {*//*, 1*//*?}*/));
                        show(tabs.get(i));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (Math.abs(y - 38) < 12) {
            tabScroll += (int) (10 * (scrollX - scrollY));
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override public void onClose() {
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    public class Tab extends ListWidget {
        public Tab() {
            super(new ArrayList<>());
        }

        public TabbedOptionListScreen screen() {
            return TabbedOptionListScreen.this;
        }

        private Component label = null;
        public Tab label(Component label) {
            this.setMessage((this.label = label) == null ? Component.empty() : label);
            return this;
        }
        public Tab translatableLabel(String labelKey, Object... args) {
            this.setMessage((this.label = Component.translatable(labelKey, args)) == null ? Component.empty() : label);
            return this;
        }
        public Tab literalLabel(String labelText) {
            this.setMessage((this.label = Component.literal(labelText)) == null ? Component.empty() : label);
            return this;
        }
        public Component label() {
            return label;
        }

        public Tab show() {
            TabbedOptionListScreen.this.show(this);
            return this;
        }
    }
}
