package weebify.dptb2utils.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import com.mojang.blaze3d.platform.InputConstants;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.gui.widget.DraggableItemCooldown;
import weebify.dptb2utils.gui.widget.FloatSliderWidget;
import weebify.dptb2utils.gui.widget.HudScaleSliderWidget;
import weebify.dptb2utils.gui.widget.IntSliderWidget;
import weebify.dptb2utils.utils.HudStyle;
import weebify.dptb2utils.utils.ItemCooldownManager;

import java.util.ArrayList;
import java.util.List;

public class ItemCooldownConfigScreen extends Screen {
    private final DPTB2Utils mod;
    public Screen parent;
    public DraggableItemCooldown textWidget;
    private HudScaleSliderWidget scaleSlider;
    private final List<String> alignOptions = List.of("left", "right");
    private final List<String> sortOptions = List.of("added", "shortest", "longest");

    private int activeTab = 0; // 0 = General, 1 = Style
    private boolean hideUI = false;

    private final List<AbstractWidget> generalWidgets = new ArrayList<>();
    private final List<AbstractWidget> styleWidgets = new ArrayList<>();
    private final List<AbstractWidget> chromeWidgets = new ArrayList<>();

    private EditBox bgColorInput;
    private EditBox borderColorInput;
    private EditBox textColorInput;
    private EditBox barStartInput;
    private EditBox barEndInput;
    private EditBox barBgInput;

    public ItemCooldownConfigScreen(Screen parent, DPTB2Utils mod) {
        super(Component.literal("Item Cooldown HUD Config"));
        this.parent = parent;
        this.mod = mod;
    }

    @Override
    protected void init() {
        generalWidgets.clear();
        styleWidgets.clear();
        chromeWidgets.clear();

        int col1 = this.width / 2 - 155;
        int col2 = this.width / 2 + 5;
        int row1 = 68;
        int row2 = 92;
        int row3 = 116;
        int row4 = 140;
        int row5 = 164;

        Button generalTabBtn = Button.builder(Component.literal("General"), (btn) -> {
            this.activeTab = 0;
            updateVisibility();
        }).bounds(this.width / 2 - 102, 42, 100, 18).build();
        Button styleTabBtn = Button.builder(Component.literal("Style"), (btn) -> {
            this.activeTab = 1;
            updateVisibility();
        }).bounds(this.width / 2 + 2, 42, 100, 18).build();
        this.addRenderableWidget(generalTabBtn);
        this.addRenderableWidget(styleTabBtn);
        chromeWidgets.add(generalTabBtn);
        chromeWidgets.add(styleTabBtn);

        this.textWidget = new DraggableItemCooldown(
                mod.getFloatConfig("itemCooldown.posX"),
                mod.getFloatConfig("itemCooldown.posY"),
                mod.getFloatConfig("itemCooldown.scale"),
                ItemCooldownManager.generateRandomCooldowns()
        );

        // General Tab
        addGeneral(Button.builder(Component.literal("Enabled: " + (mod.getBoolConfig("itemCooldown.enabled") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Enabled: " + (mod.toggleBoolConfig("itemCooldown.enabled") ? "ON" : "OFF")));
        }).bounds(col1, row1, 150, 20).build());

        this.scaleSlider = new HudScaleSliderWidget(
                col2, row1, 150, 20,
                mod.getFloatConfig("itemCooldown.scale"),
                (newScale) -> {
                    mod.setFloatConfig("itemCooldown.scale", newScale);
                    this.textWidget.setScale(newScale);
                }
        );
        this.textWidget.setOnScaleChange((newScale) -> {
            mod.setFloatConfig("itemCooldown.scale", newScale);
            this.scaleSlider.setScale(newScale);
        });
        addGeneral(this.scaleSlider);

        addGeneral(Button.builder(Component.literal("Align: " + mod.getStringConfig("itemCooldown.textAlign")), (btn) -> {
            String next = alignOptions.get((alignOptions.indexOf(mod.getStringConfig("itemCooldown.textAlign")) + 1) % alignOptions.size());
            mod.setStringConfig("itemCooldown.textAlign", next);
            btn.setMessage(Component.literal("Align: " + next));
            this.textWidget.updatePosition(this.width, this.height);
        }).bounds(col1, row2, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Sort: " + mod.getStringConfig("itemCooldown.sortOrder")), (btn) -> {
            String next = sortOptions.get((sortOptions.indexOf(mod.getStringConfig("itemCooldown.sortOrder")) + 1) % sortOptions.size());
            mod.setStringConfig("itemCooldown.sortOrder", next);
            btn.setMessage(Component.literal("Sort: " + next));
        }).bounds(col2, row2, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Icons: " + (mod.getBoolConfig("itemCooldown.showIcons") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Icons: " + (mod.toggleBoolConfig("itemCooldown.showIcons") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row3, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Bars: " + (mod.getBoolConfig("itemCooldown.showBars") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Bars: " + (mod.toggleBoolConfig("itemCooldown.showBars") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col2, row3, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Text: " + (mod.getBoolConfig("itemCooldown.showText") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Text: " + (mod.toggleBoolConfig("itemCooldown.showText") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row4, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Decimals: " + (mod.getBoolConfig("itemCooldown.showDecimals") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Decimals: " + (mod.toggleBoolConfig("itemCooldown.showDecimals") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col2, row4, 150, 20).build());

        addGeneral(new FloatSliderWidget(col1, row5, 150, 20, "Bar Width", "x", 0.5f, 2.0f, 0.05f, mod.getFloatConfig("itemCooldown.barWidthScale"), (val) -> {
            mod.setFloatConfig("itemCooldown.barWidthScale", val);
            this.textWidget.refreshDimensions();
        }));

        addGeneral(new IntSliderWidget(col2, row5, 150, 20, "Bar Height", "px", 4, 14, mod.getIntConfig("itemCooldown.barHeight"), (val) -> {
            mod.setIntConfig("itemCooldown.barHeight", val);
        }));

        // Style Tab
        addStyle(Button.builder(Component.literal("Background: " + (mod.getBoolConfig("itemCooldown.renderBackground") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Background: " + (mod.toggleBoolConfig("itemCooldown.renderBackground") ? "ON" : "OFF")));
        }).bounds(col1, row1, 150, 20).build());

        addStyle(new IntSliderWidget(col2, row1, 150, 20, "BG Opacity", "%", 0, 100, mod.getIntConfig("itemCooldown.bgOpacity"), (val) -> {
            mod.setIntConfig("itemCooldown.bgOpacity", val);
        }));

        this.bgColorInput = createHexBox(col1, row2, 130, mod.getStringConfig("itemCooldown.bgColor"), "itemCooldown.bgColor");
        addStyle(this.bgColorInput);

        addStyle(Button.builder(Component.literal("Text Shadow: " + (mod.getBoolConfig("itemCooldown.textShadow") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Text Shadow: " + (mod.toggleBoolConfig("itemCooldown.textShadow") ? "ON" : "OFF")));
        }).bounds(col2, row2, 150, 20).build());

        addStyle(Button.builder(Component.literal("Border: " + (mod.getBoolConfig("itemCooldown.renderBorder") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Border: " + (mod.toggleBoolConfig("itemCooldown.renderBorder") ? "ON" : "OFF")));
        }).bounds(col1, row3, 150, 20).build());

        this.borderColorInput = createHexBox(col2, row3, 130, mod.getStringConfig("itemCooldown.borderColor"), "itemCooldown.borderColor");
        addStyle(this.borderColorInput);

        this.textColorInput = createHexBox(col1, row4, 130, mod.getStringConfig("itemCooldown.textColor"), "itemCooldown.textColor");
        addStyle(this.textColorInput);

        addStyle(new IntSliderWidget(col2, row4, 150, 20, "Padding", "px", 0, 12, mod.getIntConfig("itemCooldown.padding"), (val) -> {
            mod.setIntConfig("itemCooldown.padding", val);
            this.textWidget.refreshDimensions();
        }));

        addStyle(new IntSliderWidget(col1, row5, 150, 20, "Row Spacing", "px", 16, 28, mod.getIntConfig("itemCooldown.lineSpacing"), (val) -> {
            mod.setIntConfig("itemCooldown.lineSpacing", val);
            this.textWidget.refreshDimensions();
        }));

        this.barStartInput = createHexBox(col2, row5, 62, mod.getStringConfig("itemCooldown.barColorStart"), "itemCooldown.barColorStart");
        addStyle(this.barStartInput);

        this.barEndInput = createHexBox(col2 + 86, row5, 62, mod.getStringConfig("itemCooldown.barColorEnd"), "itemCooldown.barColorEnd");
        addStyle(this.barEndInput);

        this.barBgInput = createHexBox(col1, row5 + 24, 130, mod.getStringConfig("itemCooldown.barBgColor"), "itemCooldown.barBgColor");
        addStyle(this.barBgInput);

        this.textWidget.updatePosition(this.width, this.height);
        this.addRenderableWidget(this.textWidget);

        Button hideUiBtn = Button.builder(Component.literal(hideUI ? "Show UI" : "Hide UI"), (btn) -> {
            this.hideUI = !this.hideUI;
            btn.setMessage(Component.literal(hideUI ? "Show UI" : "Hide UI"));
            updateVisibility();
        }).bounds(this.width / 2 - 205, this.height - 32, 95, 20).build();
        this.addRenderableWidget(hideUiBtn);

        Button doneBtn = Button.builder(Component.translatable("gui.done"), (btn) -> {
            assert this.minecraft != null;
            savePositions();
            this.mod.saveSettings();
            this.minecraft.gui.setScreen(parent);
        }).bounds(this.width / 2 - 75, this.height - 32, 150, 20).build();
        this.addRenderableWidget(doneBtn);
        chromeWidgets.add(doneBtn);

        Button resetBtn = Button.builder(Component.literal("Reset Defaults"), (btn) -> {
            this.mod.config.resetCategory("itemCooldown");
            this.mod.saveSettings();
            this.rebuildWidgets();
        }).bounds(this.width / 2 + 110, this.height - 32, 95, 20).build();
        this.addRenderableWidget(resetBtn);
        chromeWidgets.add(resetBtn);

        updateVisibility();
    }

    private EditBox createHexBox(int x, int y, int width, String initial, String configKey) {
        EditBox box = new EditBox(this.font, x, y, width, 20, Component.literal(configKey));
        box.setMaxLength(7);
        box.setValue(initial);
        box.setResponder((val) -> {
            if (HudStyle.isValidHex(val)) {
                mod.setStringConfig(configKey, HudStyle.normalizeHex(val));
            }
        });
        return box;
    }

    private void addGeneral(AbstractWidget w) {
        generalWidgets.add(w);
        this.addRenderableWidget(w);
    }

    private void addStyle(AbstractWidget w) {
        styleWidgets.add(w);
        this.addRenderableWidget(w);
    }

    private void updateVisibility() {
        for (AbstractWidget w : chromeWidgets) w.visible = !hideUI;
        for (AbstractWidget w : generalWidgets) w.visible = !hideUI && activeTab == 0;
        for (AbstractWidget w : styleWidgets) w.visible = !hideUI && activeTab == 1;
    }

    private void savePositions() {
        if (this.textWidget != null) {
            this.mod.setFloatConfig("itemCooldown.posX", this.textWidget.relX);
            this.mod.setFloatConfig("itemCooldown.posY", this.textWidget.relY);
            this.mod.setFloatConfig("itemCooldown.scale", this.textWidget.scale);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (!(this.getFocused() instanceof EditBox)) {
            int step = input.hasShiftDown() ? 5 : 1;
            switch (input.key()) {
                case InputConstants.KEY_LEFT -> { textWidget.nudge(-step, 0, this.width, this.height); return true; }
                case InputConstants.KEY_RIGHT -> { textWidget.nudge(step, 0, this.width, this.height); return true; }
                case InputConstants.KEY_UP -> { textWidget.nudge(0, -step, this.width, this.height); return true; }
                case InputConstants.KEY_DOWN -> { textWidget.nudge(0, step, this.width, this.height); return true; }
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        savePositions();
        this.mod.saveSettings();
        super.onClose();
    }

    private void drawSwatch(GuiGraphicsExtractor graphics, EditBox box, int fallbackRgb) {
        if (!box.visible) return;
        int sx = box.getX() + box.getWidth() + 4;
        int sy = box.getY() + 3;
        boolean valid = HudStyle.isValidHex(box.getValue());
        int border = valid ? 0xFFFFFFFF : 0xFFFF5555;
        int fill = HudStyle.parseArgb(box.getValue(), fallbackRgb);
        graphics.fill(sx - 1, sy - 1, sx + 15, sy + 15, border);
        graphics.fill(sx, sy, sx + 14, sy + 14, fill);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (!hideUI) {
            graphics.centeredText(this.font, this.title, this.width / 2, 14, CommonColors.WHITE);
            graphics.centeredText(this.font, Component.literal("(Drag HUD, resize corners, or use Arrow keys to nudge)"), this.width / 2, 26, CommonColors.GRAY);
            if (activeTab == 1) {
                drawSwatch(graphics, bgColorInput, 0x000000);
                drawSwatch(graphics, borderColorInput, 0xFFFFFF);
                drawSwatch(graphics, textColorInput, 0xFFFFFF);
                drawSwatch(graphics, barStartInput, 0x55FF55);
                drawSwatch(graphics, barEndInput, 0xFF5555);
                drawSwatch(graphics, barBgInput, 0x555555);
            }
        }
    }
}
