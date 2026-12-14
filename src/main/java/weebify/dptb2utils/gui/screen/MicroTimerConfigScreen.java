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
import weebify.dptb2utils.gui.widget.DraggableMicroTimer;
import weebify.dptb2utils.gui.widget.HudScaleSliderWidget;
import weebify.dptb2utils.gui.widget.IntSliderWidget;
import weebify.dptb2utils.utils.HudStyle;
import weebify.dptb2utils.utils.MicroTimerManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MicroTimerConfigScreen extends Screen {
    private final DPTB2Utils mod;
    public Screen parent;
    public DraggableMicroTimer textWidget;
    private HudScaleSliderWidget scaleSlider;
    private final List<String> alignOptions = List.of("left", "center", "right");

    private int activeTab = 0; // 0 = General, 1 = Style, 2 = Colors
    private boolean hideUI = false;

    private final List<AbstractWidget> generalWidgets = new ArrayList<>();
    private final List<AbstractWidget> styleWidgets = new ArrayList<>();
    private final List<AbstractWidget> colorWidgets = new ArrayList<>();
    private final List<AbstractWidget> chromeWidgets = new ArrayList<>();

    private EditBox bgColorInput;
    private EditBox borderColorInput;
    private EditBox textColorInput;
    private EditBox warn1ColorInput;
    private EditBox warn2ColorInput;
    private EditBox warn3ColorInput;
    private EditBox goodColorInput;

    public MicroTimerConfigScreen(Screen parent, DPTB2Utils mod) {
        super(Component.literal("Micro Event Timer HUD Config"));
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
        int row6 = 188;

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

        Random r = new Random();
        int eventTicks = (!mod.isInDPTB2 || MicroTimerManager.eventTimer < 0) ? r.nextInt(7201) : MicroTimerManager.eventTimer;
        String eventName = (!mod.isInDPTB2 || MicroTimerManager.lastEvent.isBlank())
                ? MicroTimerManager.EVENTS_LIST[r.nextInt(MicroTimerManager.EVENTS_LIST.length)]
                : MicroTimerManager.lastEvent;
        int blessingTicks = (!mod.isInDPTB2 || MicroTimerManager.blessingTimer < 0) ? r.nextInt(201) : MicroTimerManager.blessingTimer;
        int trafficTicks = (!mod.isInDPTB2 || MicroTimerManager.trafficTimer < 0) ? r.nextInt(3441) : MicroTimerManager.trafficTimer;
        String trafficStatus = (!mod.isInDPTB2 || "N/A".equals(MicroTimerManager.currentTraffic))
                ? MicroTimerManager.LIGHTS_LIST[0]
                : MicroTimerManager.currentTraffic;
        int doorTicks = (!mod.isInDPTB2 || MicroTimerManager.doorTimer < 0) ? r.nextInt(12001) : MicroTimerManager.doorTimer;
        String doorStatus = (!mod.isInDPTB2 || MicroTimerManager.currentDoor.isBlank()) ? "N/A" : MicroTimerManager.currentDoor;
        int bankTicks = (!mod.isInDPTB2 || MicroTimerManager.bankTimer < 0) ? r.nextInt(3601) : MicroTimerManager.bankTimer;
        String bankStatus = (!mod.isInDPTB2 || "N/A".equals(MicroTimerManager.bankStatus))
                ? MicroTimerManager.BANK_LIST[1]
                : MicroTimerManager.bankStatus;

        this.textWidget = new DraggableMicroTimer(
                mod.getFloatConfig("microTimer.posX"),
                mod.getFloatConfig("microTimer.posY"),
                mod.getFloatConfig("microTimer.scale"),
                eventTicks, eventName,
                blessingTicks,
                trafficTicks, trafficStatus,
                doorTicks, doorStatus,
                bankTicks, bankStatus
        );

        // General Tab
        addGeneral(Button.builder(Component.literal("Enabled: " + (mod.getBoolConfig("microTimer.enabled") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Enabled: " + (mod.toggleBoolConfig("microTimer.enabled") ? "ON" : "OFF")));
        }).bounds(col1, row1, 150, 20).build());

        this.scaleSlider = new HudScaleSliderWidget(
                col2, row1, 150, 20,
                mod.getFloatConfig("microTimer.scale"),
                (newScale) -> {
                    mod.setFloatConfig("microTimer.scale", newScale);
                    this.textWidget.setScale(newScale);
                }
        );
        this.textWidget.setOnScaleChange((newScale) -> {
            mod.setFloatConfig("microTimer.scale", newScale);
            this.scaleSlider.setScale(newScale);
        });
        addGeneral(this.scaleSlider);

        addGeneral(Button.builder(Component.literal("Door Countdown: " + (mod.getBoolConfig("microTimer.doorCountdown") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Door Countdown: " + (mod.toggleBoolConfig("microTimer.doorCountdown") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row2, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Compact Mode: " + (mod.getBoolConfig("microTimer.compactMode") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Compact Mode: " + (mod.toggleBoolConfig("microTimer.compactMode") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col2, row2, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Align: " + mod.getStringConfig("microTimer.textAlign")), (btn) -> {
            String next = alignOptions.get((alignOptions.indexOf(mod.getStringConfig("microTimer.textAlign")) + 1) % alignOptions.size());
            mod.setStringConfig("microTimer.textAlign", next);
            btn.setMessage(Component.literal("Align: " + next));
        }).bounds(col1, row3, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Hide When N/A: " + (mod.getBoolConfig("microTimer.hideWhenNA") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Hide When N/A: " + (mod.toggleBoolConfig("microTimer.hideWhenNA") ? "ON" : "OFF")));
        }).bounds(col2, row3, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Event: " + (mod.getBoolConfig("microTimer.showEvent") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Event: " + (mod.toggleBoolConfig("microTimer.showEvent") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row4, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Blessing: " + (mod.getBoolConfig("microTimer.showBlessing") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Blessing: " + (mod.toggleBoolConfig("microTimer.showBlessing") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col2, row4, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Traffic: " + (mod.getBoolConfig("microTimer.showTraffic") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Traffic: " + (mod.toggleBoolConfig("microTimer.showTraffic") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row5, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Door: " + (mod.getBoolConfig("microTimer.showDoor") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Door: " + (mod.toggleBoolConfig("microTimer.showDoor") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col2, row5, 150, 20).build());

        addGeneral(Button.builder(Component.literal("Show Bank: " + (mod.getBoolConfig("microTimer.showBank") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Show Bank: " + (mod.toggleBoolConfig("microTimer.showBank") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row6, 150, 20).build());

        // Style Tab
        addStyle(Button.builder(Component.literal("Background: " + (mod.getBoolConfig("microTimer.renderBackground") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Background: " + (mod.toggleBoolConfig("microTimer.renderBackground") ? "ON" : "OFF")));
        }).bounds(col1, row1, 150, 20).build());

        addStyle(new IntSliderWidget(col2, row1, 150, 20, "BG Opacity", "%", 0, 100, mod.getIntConfig("microTimer.bgOpacity"), (val) -> {
            mod.setIntConfig("microTimer.bgOpacity", val);
        }));

        this.bgColorInput = createHexBox(col1, row2, 130, mod.getStringConfig("microTimer.bgColor"), "microTimer.bgColor");
        addStyle(this.bgColorInput);

        addStyle(Button.builder(Component.literal("Text Shadow: " + (mod.getBoolConfig("microTimer.textShadow") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Text Shadow: " + (mod.toggleBoolConfig("microTimer.textShadow") ? "ON" : "OFF")));
        }).bounds(col2, row2, 150, 20).build());

        addStyle(Button.builder(Component.literal("Border: " + (mod.getBoolConfig("microTimer.renderBorder") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Border: " + (mod.toggleBoolConfig("microTimer.renderBorder") ? "ON" : "OFF")));
        }).bounds(col1, row3, 150, 20).build());

        this.borderColorInput = createHexBox(col2, row3, 130, mod.getStringConfig("microTimer.borderColor"), "microTimer.borderColor");
        addStyle(this.borderColorInput);

        this.textColorInput = createHexBox(col1, row4, 130, mod.getStringConfig("microTimer.textColor"), "microTimer.textColor");
        addStyle(this.textColorInput);

        addStyle(new IntSliderWidget(col2, row4, 150, 20, "Padding", "px", 0, 12, mod.getIntConfig("microTimer.padding"), (val) -> {
            mod.setIntConfig("microTimer.padding", val);
            this.textWidget.refreshDimensions();
        }));

        addStyle(new IntSliderWidget(col1, row5, 150, 20, "Line Spacing", "px", 0, 10, mod.getIntConfig("microTimer.lineSpacing"), (val) -> {
            mod.setIntConfig("microTimer.lineSpacing", val);
            this.textWidget.refreshDimensions();
        }));

        // Colors Tab
        addColor(Button.builder(Component.literal("Color Coding: " + (mod.getBoolConfig("microTimer.colorCoding") ? "ON" : "OFF")), (btn) -> {
            btn.setMessage(Component.literal("Color Coding: " + (mod.toggleBoolConfig("microTimer.colorCoding") ? "ON" : "OFF")));
            this.textWidget.refreshDimensions();
        }).bounds(col1, row1, 150, 20).build());
        this.goodColorInput = createHexBox(col2 + 52, row1, 80, mod.getStringConfig("microTimer.goodColor"), "microTimer.goodColor");
        addColor(this.goodColorInput);

        this.warn1ColorInput = createHexBox(col1 + 52, row2, 80, mod.getStringConfig("microTimer.warn1Color"), "microTimer.warn1Color");
        addColor(this.warn1ColorInput);
        this.warn2ColorInput = createHexBox(col2 + 52, row2, 80, mod.getStringConfig("microTimer.warn2Color"), "microTimer.warn2Color");
        addColor(this.warn2ColorInput);

        this.warn3ColorInput = createHexBox(col1 + 52, row3, 80, mod.getStringConfig("microTimer.warn3Color"), "microTimer.warn3Color");
        addColor(this.warn3ColorInput);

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
            this.mod.config.resetCategory("microTimer");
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
            this.mod.setFloatConfig("microTimer.posX", this.textWidget.relX);
            this.mod.setFloatConfig("microTimer.posY", this.textWidget.relY);
            this.mod.setFloatConfig("microTimer.scale", this.textWidget.scale);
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
            } else if (activeTab == 2) {
                int col1 = this.width / 2 - 155;
                int col2 = this.width / 2 + 5;
                graphics.text(this.font, "Good:", col2, 68 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.text(this.font, "Warn 1:", col1, 92 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.text(this.font, "Warn 2:", col2, 92 + 6, CommonColors.LIGHT_GRAY, false);
                graphics.text(this.font, "Warn 3:", col1, 116 + 6, CommonColors.LIGHT_GRAY, false);
                drawSwatch(graphics, goodColorInput, 0x55FF55);
                drawSwatch(graphics, warn1ColorInput, 0xFFFF55);
                drawSwatch(graphics, warn2ColorInput, 0xFFAA00);
                drawSwatch(graphics, warn3ColorInput, 0xFF5555);
            }
        }
    }
}
