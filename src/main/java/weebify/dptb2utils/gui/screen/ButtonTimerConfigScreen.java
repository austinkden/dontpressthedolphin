package weebify.dptb2utils.gui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import com.mojang.blaze3d.platform.InputConstants;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.gui.widget.DraggableButtonTimer;
import weebify.dptb2utils.gui.widget.HudScaleSliderWidget;
import weebify.dptb2utils.gui.widget.IntSliderWidget;
import weebify.dptb2utils.utils.ButtonTimerManager;
import weebify.dptb2utils.utils.HudStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ButtonTimerConfigScreen extends Screen {
    private final DPTB2Utils mod;
    public Screen parent;
    public DraggableButtonTimer textWidget;
    private HudScaleSliderWidget scaleSlider;

    private int activeTab = 0; // 0 = General, 1 = Style, 2 = Colors
    private boolean hideUI = false;

    private final List<AbstractWidget> generalWidgets = new ArrayList<>();
    private final List<AbstractWidget> styleWidgets = new ArrayList<>();
    private final List<AbstractWidget> colorWidgets = new ArrayList<>();
    private final List<AbstractWidget> chromeWidgets = new ArrayList<>();

    private EditBox labelInput;
    private EditBox bgColorInput;
    private EditBox borderColorInput;
    private EditBox textColorInput;
    private EditBox warn1ColorInput;
    private EditBox warn2ColorInput;
    private EditBox warn3ColorInput;
    private EditBox mayhemColorInput;
    private EditBox chaos1ColorInput;
    private EditBox chaos2ColorInput;
    private EditBox chaos3ColorInput;

    public ButtonTimerConfigScreen(Screen parent, DPTB2Utils mod) {
        super(Component.literal("Button Timer HUD Config"));
        this.parent = parent;
        this.mod = mod;
    }

    @Override
    protected void init() {
        generalWidgets.clear();
        styleWidgets.clear();
        colorWidgets.clear();
        chromeWidgets.clear();

        int col1 = this.width / 2 - 155;
        int col2 = this.width / 2 + 5;
        int row1 = 68;
        int row2 = 92;
        int row3 = 116;
        int row4 = 140;
        int row5 = 164;

        // Tab buttons
        Button generalTabBtn = Button.builder(Component.literal("General"), (btn) -> {
            this.activeTab = 0;
            updateVisibility();
        }).bounds(this.width / 2 - 154, 42, 100, 18).build();
        Button styleTabBtn = Button.builder(Component.literal("Style"), (btn) -> {
            this.activeTab = 1;
            updateVisibility();
        }).bounds(this.width / 2 - 50, 42, 100, 18).build();
        Button colorTabBtn = Button.builder(Component.literal("Colors"), (btn) -> {
            this.activeTab = 2;
            updateVisibility();
        }).bounds(this.width / 2 + 54, 42, 100, 18).build();
        this.addRenderableWidget(generalTabBtn);
        this.addRenderableWidget(styleTabBtn);
        this.addRenderableWidget(colorTabBtn);
        chromeWidgets.add(generalTabBtn);
        chromeWidgets.add(styleTabBtn);
        chromeWidgets.add(colorTabBtn);

        // Preview widget
        int previewTicks = (!mod.isInDPTB2 || ButtonTimerManager.buttonTimer < 0)
                ? new Random().nextInt(401)
                : ButtonTimerManager.buttonTimer;
        this.textWidget = new DraggableButtonTimer(
                mod.getFloatConfig("buttonTimer.posX"),
                mod.getFloatConfig("buttonTimer.posY"),
                mod.getFloatConfig("buttonTimer.scale"),
                previewTicks
        );

        // General Tab
        addGeneral(Button.builder(Component.literal("Enabled: " + (mod.getBoolConfig("buttonTimer.enabled") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Enabled: " + (mod.toggleBoolConfig("buttonTimer.enabled") ? "ON" : "OFF")));
        }).bounds(col1, row1, 150, 20).build());

        this.scaleSlider = new HudScaleSliderWidget(
                col2, row1, 150, 20,
                mod.getFloatConfig("buttonTimer.scale"),
                (newScale) -> {
                    mod.setFloatConfig("buttonTimer.scale", newScale);
                    this.textWidget.setScale(newScale);
                }
        );
        this.textWidget.setOnScaleChange((newScale) -> {
            mod.setFloatConfig("buttonTimer.scale", newScale);
            this.scaleSlider.setScale(newScale);
        });
        addGeneral(this.scaleSlider);

        addGeneral(Button.builder(Component.literal("Show Label: " + (mod.getBoolConfig("buttonTimer.showLabel") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Label: " + (mod.toggleBoolConfig("buttonTimer.showLabel") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row2, 150, 20).build());

        this.labelInput = new EditBox(this.font, col2, row2, 150, 20, Component.literal("Label Text"));
        this.labelInput.setMaxLength(24);
        this.labelInput.setValue(mod.getStringConfig("buttonTimer.labelText"));
        this.labelInput.setResponder((val) -> {
            mod.setStringConfig("buttonTimer.labelText", val);
            this.textWidget.refreshDimensions();
        });
        addGeneral(this.labelInput);

        addGeneral(Button.builder(Component.literal("Show Decimals: " + (mod.getBoolConfig("buttonTimer.showDecimals") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Decimals: " + (mod.toggleBoolConfig("buttonTimer.showDecimals") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row3, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Color Coding: " + (mod.getBoolConfig("buttonTimer.colorCoding") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Color Coding: " + (mod.toggleBoolConfig("buttonTimer.colorCoding") ? "ON" : "OFF")));
        }).bounds(col2, row3, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Hide When N/A: " + (mod.getBoolConfig("buttonTimer.hideWhenNA") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Hide When N/A: " + (mod.toggleBoolConfig("buttonTimer.hideWhenNA") ? "ON" : "OFF")));
        }).bounds(col1, row4, 150, 20).build());

        // Style Tab
        addStyle(Button.builder(Component.literal("Background: " + (mod.getBoolConfig("buttonTimer.renderBackground") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Background: " + (mod.toggleBoolConfig("buttonTimer.renderBackground") ? "ON" : "OFF")));
        }).bounds(col1, row1, 150, 20).build());

        addStyle(new IntSliderWidget(col2, row1, 150, 20, "BG Opacity", "%", 0, 100, mod.getIntConfig("buttonTimer.bgOpacity"), (val) -> {
            mod.setIntConfig("buttonTimer.bgOpacity", val);
        }));

        this.bgColorInput = createHexBox(col1, row2, 130, mod.getStringConfig("buttonTimer.bgColor"), "buttonTimer.bgColor");
        addStyle(this.bgColorInput);

        addStyle(Button.builder(Component.literal("Text Shadow: " + (mod.getBoolConfig("buttonTimer.textShadow") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Text Shadow: " + (mod.toggleBoolConfig("buttonTimer.textShadow") ? "ON" : "OFF")));
        }).bounds(col2, row2, 150, 20).build());

        addStyle(Button.builder(Component.literal("Border: " + (mod.getBoolConfig("buttonTimer.renderBorder") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Border: " + (mod.toggleBoolConfig("buttonTimer.renderBorder") ? "ON" : "OFF")));
        }).bounds(col1, row3, 150, 20).build());

        this.borderColorInput = createHexBox(col2, row3, 130, mod.getStringConfig("buttonTimer.borderColor"), "buttonTimer.borderColor");
        addStyle(this.borderColorInput);

        this.textColorInput = createHexBox(col1, row4, 130, mod.getStringConfig("buttonTimer.textColor"), "buttonTimer.textColor");
        addStyle(this.textColorInput);

        addStyle(new IntSliderWidget(col2, row4, 150, 20, "Padding", "px", 0, 12, mod.getIntConfig("buttonTimer.padding"), (val) -> {
            mod.setIntConfig("buttonTimer.padding", val);
            this.textWidget.refreshDimensions();
        }));

        // Colors Tab
        addColor(new IntSliderWidget(col1, row1, 150, 20, "Warn 1", "s", 1, 30, mod.getIntConfig("buttonTimer.warn1Seconds"), (val) -> {
            mod.setIntConfig("buttonTimer.warn1Seconds", val);
            this.textWidget.refreshDimensions();
        }));
        this.warn1ColorInput = createHexBox(col2 + 52, row1, 80, mod.getStringConfig("buttonTimer.warn1Color"), "buttonTimer.warn1Color");
        addColor(this.warn1ColorInput);

        addColor(new IntSliderWidget(col1, row2, 150, 20, "Warn 2", "s", 1, 30, mod.getIntConfig("buttonTimer.warn2Seconds"), (val) -> {
            mod.setIntConfig("buttonTimer.warn2Seconds", val);
            this.textWidget.refreshDimensions();
        }));
        this.warn2ColorInput = createHexBox(col2 + 52, row2, 80, mod.getStringConfig("buttonTimer.warn2Color"), "buttonTimer.warn2Color");
        addColor(this.warn2ColorInput);

        addColor(new IntSliderWidget(col1, row3, 150, 20, "Warn 3", "s", 1, 30, mod.getIntConfig("buttonTimer.warn3Seconds"), (val) -> {
            mod.setIntConfig("buttonTimer.warn3Seconds", val);
            this.textWidget.refreshDimensions();
        }));
        this.warn3ColorInput = createHexBox(col2 + 52, row3, 80, mod.getStringConfig("buttonTimer.warn3Color"), "buttonTimer.warn3Color");
        addColor(this.warn3ColorInput);

        this.mayhemColorInput = createHexBox(col1 + 52, row4, 80, mod.getStringConfig("buttonTimer.mayhemColor"), "buttonTimer.mayhemColor");
        addColor(this.mayhemColorInput);
        this.chaos1ColorInput = createHexBox(col2 + 52, row4, 80, mod.getStringConfig("buttonTimer.chaos1Color"), "buttonTimer.chaos1Color");
        addColor(this.chaos1ColorInput);

        this.chaos2ColorInput = createHexBox(col1 + 52, row5, 80, mod.getStringConfig("buttonTimer.chaos2Color"), "buttonTimer.chaos2Color");
        addColor(this.chaos2ColorInput);
        this.chaos3ColorInput = createHexBox(col2 + 52, row5, 80, mod.getStringConfig("buttonTimer.chaos3Color"), "buttonTimer.chaos3Color");
        addColor(this.chaos3ColorInput);

        this.textWidget.updatePosition(this.width, this.height);
        this.addRenderableWidget(this.textWidget);

        // Bottom bar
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
            this.minecraft.setScreen(parent);
        }).bounds(this.width / 2 - 75, this.height - 32, 150, 20).build();
        this.addRenderableWidget(doneBtn);
        chromeWidgets.add(doneBtn);

        Button resetBtn = Button.builder(Component.literal("Reset Defaults"), (btn) -> {
            this.mod.config.resetCategory("buttonTimer");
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
                this.textWidget.refreshDimensions();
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

    private void addColor(AbstractWidget w) {
        colorWidgets.add(w);
        this.addRenderableWidget(w);
    }

    private void updateVisibility() {
        for (AbstractWidget w : chromeWidgets) w.visible = !hideUI;
        for (AbstractWidget w : generalWidgets) w.visible = !hideUI && activeTab == 0;
        for (AbstractWidget w : styleWidgets) w.visible = !hideUI && activeTab == 1;
        for (AbstractWidget w : colorWidgets) w.visible = !hideUI && activeTab == 2;
    }

    private void savePositions() {
        if (this.textWidget != null) {
            this.mod.setFloatConfig("buttonTimer.posX", this.textWidget.relX);
            this.mod.setFloatConfig("buttonTimer.posY", this.textWidget.relY);
            this.mod.setFloatConfig("buttonTimer.scale", this.textWidget.scale);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!(this.getFocused() instanceof EditBox)) {
            int step = Screen.hasShiftDown() ? 5 : 1;
            switch (keyCode) {
                case InputConstants.KEY_LEFT -> { textWidget.nudge(-step, 0, this.width, this.height); return true; }
                case InputConstants.KEY_RIGHT -> { textWidget.nudge(step, 0, this.width, this.height); return true; }
                case InputConstants.KEY_UP -> { textWidget.nudge(0, -step, this.width, this.height); return true; }
                case InputConstants.KEY_DOWN -> { textWidget.nudge(0, step, this.width, this.height); return true; }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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

    private void drawSwatch(GuiGraphics graphics, EditBox box, int fallbackRgb) {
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        if (!hideUI) {
            graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, CommonColors.WHITE);
            graphics.drawCenteredString(this.font, Component.literal("(Drag HUD, resize corners, or use Arrow keys to nudge)"), this.width / 2, 26, CommonColors.GRAY);
            if (activeTab == 1) {
                drawSwatch(graphics, bgColorInput, 0x000000);
                drawSwatch(graphics, borderColorInput, 0xFFFFFF);
                drawSwatch(graphics, textColorInput, 0xFFFFFF);
            } else if (activeTab == 2) {
                int col1 = this.width / 2 - 155;
                int col2 = this.width / 2 + 5;
                graphics.drawString(this.font, "Color 1:", col2, 68 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.drawString(this.font, "Color 2:", col2, 92 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.drawString(this.font, "Color 3:", col2, 116 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.drawString(this.font, "Mayhem:", col1, 140 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.drawString(this.font, "Chaos 1:", col2, 140 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.drawString(this.font, "Chaos 2:", col1, 164 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.drawString(this.font, "Chaos 3:", col2, 164 + 6, CommonColors.LIGHT_GRAY, false);
                drawSwatch(graphics, warn1ColorInput, 0xFFFF55);
                drawSwatch(graphics, warn2ColorInput, 0xFFAA00);
                drawSwatch(graphics, warn3ColorInput, 0xFF5555);
                drawSwatch(graphics, mayhemColorInput, 0xFF5555);
                drawSwatch(graphics, chaos1ColorInput, 0x00AAAA);
                drawSwatch(graphics, chaos2ColorInput, 0xFF55FF);
                drawSwatch(graphics, chaos3ColorInput, 0xAA00AA);
            }
        }
    }
}
