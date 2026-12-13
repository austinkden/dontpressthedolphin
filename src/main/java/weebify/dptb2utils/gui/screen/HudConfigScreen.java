package weebify.dptb2utils.gui.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import weebify.dptb2utils.DPTB2Utils;

public class HudConfigScreen extends Screen {
    private final DPTB2Utils mod;
    public final Screen parent;

    public HudConfigScreen(Screen parent, DPTB2Utils mod) {
        super(Component.literal("HUD Settings"));
        this.parent = parent;
        this.mod = mod;
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        this.addRenderableWidget(Button.builder(Component.nullToEmpty("Button Timer HUD"), (btn) -> {
            mc.gui.setScreen(new ButtonTimerConfigScreen(this, mod));
        }).bounds(this.width / 2 - 75, 75, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.nullToEmpty("Item Cooldown HUD"), (btn) -> {
            mc.gui.setScreen(new ItemCooldownConfigScreen(this, mod));
        }).bounds(this.width / 2 - 75, 100, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.nullToEmpty("Micro Event Timer HUD"), (btn) -> {
            mc.gui.setScreen(new MicroTimerConfigScreen(this, mod));
        }).bounds(this.width / 2 - 75, 125, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.nullToEmpty("Edit All HUDs Layout"), (btn) -> {
            mc.gui.setScreen(new HudLayoutScreen(this, mod));
        }).bounds(this.width / 2 - 75, 150, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (btn) -> {
            this.mod.saveSettings();
            mc.gui.setScreen(parent);
        }).bounds(this.width / 2 - 75, this.height - 30 - 10, 150, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.mod.saveSettings();
        super.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, CommonColors.WHITE);
    }
}
