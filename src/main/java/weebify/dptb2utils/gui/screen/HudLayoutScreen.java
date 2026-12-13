package weebify.dptb2utils.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.gui.widget.DraggableButtonTimer;
import weebify.dptb2utils.gui.widget.DraggableItemCooldown;
import weebify.dptb2utils.gui.widget.DraggableMicroTimer;
import weebify.dptb2utils.utils.ButtonTimerManager;
import weebify.dptb2utils.utils.ItemCooldownManager;
import weebify.dptb2utils.utils.MicroTimerManager;

import java.util.Random;

public class HudLayoutScreen extends Screen {
    private final DPTB2Utils mod;
    public final Screen parent;

    private DraggableButtonTimer buttonWidget;
    private DraggableItemCooldown cooldownWidget;
    private DraggableMicroTimer microWidget;

    public HudLayoutScreen(Screen parent, DPTB2Utils mod) {
        super(Component.literal("Edit All HUDs Layout"));
        this.parent = parent;
        this.mod = mod;
    }

    @Override
    protected void init() {
        Random r = new Random();

        int buttonTicks = (!mod.isInDPTB2 || ButtonTimerManager.buttonTimer < 0)
                ? r.nextInt(401)
                : ButtonTimerManager.buttonTimer;
        this.buttonWidget = new DraggableButtonTimer(
                mod.getFloatConfig("buttonTimer.posX"),
                mod.getFloatConfig("buttonTimer.posY"),
                mod.getFloatConfig("buttonTimer.scale"),
                buttonTicks
        );
        this.buttonWidget.updatePosition(this.width, this.height);
        this.addRenderableWidget(this.buttonWidget);

        this.cooldownWidget = new DraggableItemCooldown(
                mod.getFloatConfig("itemCooldown.posX"),
                mod.getFloatConfig("itemCooldown.posY"),
                mod.getFloatConfig("itemCooldown.scale"),
                ItemCooldownManager.generateRandomCooldowns()
        );
        this.cooldownWidget.updatePosition(this.width, this.height);
        this.addRenderableWidget(this.cooldownWidget);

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

        this.microWidget = new DraggableMicroTimer(
                mod.getFloatConfig("microTimer.posX"),
                mod.getFloatConfig("microTimer.posY"),
                mod.getFloatConfig("microTimer.scale"),
                eventTicks, eventName,
                blessingTicks,
                trafficTicks, trafficStatus,
                doorTicks, doorStatus,
                bankTicks, bankStatus
        );
        this.microWidget.updatePosition(this.width, this.height);
        this.addRenderableWidget(this.microWidget);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (btn) -> {
            assert this.minecraft != null;
            saveLayout();
            this.mod.saveSettings();
            this.minecraft.gui.setScreen(parent);
        }).bounds(this.width / 2 - 155, this.height - 32, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Reset Positions"), (btn) -> {
            mod.setFloatConfig("buttonTimer.posX", mod.config.getDefaultConfig("buttonTimer.posX"));
            mod.setFloatConfig("buttonTimer.posY", mod.config.getDefaultConfig("buttonTimer.posY"));
            mod.setFloatConfig("buttonTimer.scale", mod.config.getDefaultConfig("buttonTimer.scale"));
            mod.setFloatConfig("itemCooldown.posX", mod.config.getDefaultConfig("itemCooldown.posX"));
            mod.setFloatConfig("itemCooldown.posY", mod.config.getDefaultConfig("itemCooldown.posY"));
            mod.setFloatConfig("itemCooldown.scale", mod.config.getDefaultConfig("itemCooldown.scale"));
            mod.setFloatConfig("microTimer.posX", mod.config.getDefaultConfig("microTimer.posX"));
            mod.setFloatConfig("microTimer.posY", mod.config.getDefaultConfig("microTimer.posY"));
            mod.setFloatConfig("microTimer.scale", mod.config.getDefaultConfig("microTimer.scale"));
            this.mod.saveSettings();
            this.rebuildWidgets();
        }).bounds(this.width / 2 + 5, this.height - 32, 150, 20).build());
    }

    private void saveLayout() {
        if (buttonWidget != null) {
            mod.setFloatConfig("buttonTimer.posX", buttonWidget.relX);
            mod.setFloatConfig("buttonTimer.posY", buttonWidget.relY);
            mod.setFloatConfig("buttonTimer.scale", buttonWidget.scale);
        }
        if (cooldownWidget != null) {
            mod.setFloatConfig("itemCooldown.posX", cooldownWidget.relX);
            mod.setFloatConfig("itemCooldown.posY", cooldownWidget.relY);
            mod.setFloatConfig("itemCooldown.scale", cooldownWidget.scale);
        }
        if (microWidget != null) {
            mod.setFloatConfig("microTimer.posX", microWidget.relX);
            mod.setFloatConfig("microTimer.posY", microWidget.relY);
            mod.setFloatConfig("microTimer.scale", microWidget.scale);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        saveLayout();
        this.mod.saveSettings();
        super.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 14, CommonColors.WHITE);
        graphics.centeredText(this.font, Component.literal("(Drag any HUD to move, drag corners to resize)"), this.width / 2, 26, CommonColors.GRAY);
    }
}
