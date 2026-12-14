package weebify.dptb2utils.utils;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.gui.screen.ButtonTimerConfigScreen;
import weebify.dptb2utils.gui.screen.HudLayoutScreen;

public class ButtonTimerManager {
    public static int buttonTimer = -1;

    public static boolean isMayhem;
    public static boolean isDisabled;
    public static boolean isChaos;
    public static int chaosCounter = 0;
    public static int mayhemGen = 0;
    public static int disabledGen = 0;

    public static Component tickToTime(int ticks) {
        DPTB2Utils mod = DPTB2Utils.getInstance();
        boolean showLabel = mod.getBoolConfig("buttonTimer.showLabel");
        String label = mod.getStringConfig("buttonTimer.labelText");
        boolean showDecimals = mod.getBoolConfig("buttonTimer.showDecimals");
        boolean colorCoding = mod.getBoolConfig("buttonTimer.colorCoding");

        MutableComponent result = Component.empty();
        if (showLabel && label != null && !label.isEmpty()) {
            result.append(Component.literal(label));
        }

        if (ticks < 0) {
            result.append(Component.literal("N/A"));
            return result;
        }

        String timeString = HudStyle.formatTicks(ticks, showDecimals);
        MutableComponent timeText = Component.literal(timeString);
        if (ticks >= 230) isChaos = false;

        if (colorCoding) {
            if (isMayhem) {
                timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.mayhemColor"), 0xFF5555)));
            } else if (isChaos) {
                if (ticks >= 140) timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.chaos3Color"), 0xAA00AA)));
                else if (ticks >= 120) timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.chaos2Color"), 0xFF55FF)));
                else if (ticks >= 100) timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.chaos1Color"), 0x00AAAA)));
            } else if (!isDisabled) {
                int t3 = mod.getIntConfig("buttonTimer.warn3Seconds") * 20;
                int t2 = mod.getIntConfig("buttonTimer.warn2Seconds") * 20;
                int t1 = mod.getIntConfig("buttonTimer.warn1Seconds") * 20;
                if (ticks >= t3) timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.warn3Color"), 0xFF5555)));
                else if (ticks >= t2) timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.warn2Color"), 0xFFAA00)));
                else if (ticks >= t1) timeText = timeText.withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig("buttonTimer.warn1Color"), 0xFFFF55)));
            }
        }

        result.append(timeText);
        return result;
    }

    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register((mc) -> {
            if (DPTB2Utils.getInstance().isInDPTB2) {
                if (ButtonTimerManager.buttonTimer >= 0) {
                    ButtonTimerManager.buttonTimer += 1;
                }
            }
        });

        HudLayerRegistrationCallback.EVENT.register((drawer) -> {
            drawer.attachLayerAfter(
                    IdentifiedLayer.HOTBAR_AND_BARS,
                    ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "button_timer"),
                    ButtonTimerManager::renderButtonTimer
            );
        });
    }

    private static void renderButtonTimer(GuiGraphics graphics, DeltaTracker renderTickCounter) {
        Minecraft mc = Minecraft.getInstance();
        DPTB2Utils mod = DPTB2Utils.getInstance();

        if (mod.isInDPTB2 && mod.getBoolConfig("buttonTimer.enabled")
                && !(mc.screen instanceof ButtonTimerConfigScreen)
                && !(mc.screen instanceof HudLayoutScreen)) {
            if (mod.getBoolConfig("buttonTimer.hideWhenNA") && ButtonTimerManager.buttonTimer < 0) {
                return;
            }

            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            int posX = (int) (mod.getFloatConfig("buttonTimer.posX") * width);
            int posY = (int) (mod.getFloatConfig("buttonTimer.posY") * height);
            float scale = Math.max(0.5f, Math.min(2.5f, mod.getFloatConfig("buttonTimer.scale")));
            int padding = Mth.clamp(mod.getIntConfig("buttonTimer.padding"), 0, 12);

            Component text = ButtonTimerManager.tickToTime(ButtonTimerManager.buttonTimer);
            int textWidth = mc.font.width(text);
            int glyphH = Math.max(1, mc.font.lineHeight - 2);
            int boxW = Math.max(1, textWidth + padding * 2);
            int boxH = Math.max(1, glyphH + padding * 2);

            graphics.pose().pushPose();
            graphics.pose().translate(posX, posY, 0);
            graphics.pose().scale(scale, scale, 1.0f);

            if (mod.getBoolConfig("buttonTimer.renderBackground")) {
                graphics.fill(0, 0, boxW, boxH, HudStyle.getBgColor(mod, "buttonTimer"));
            }

            if (mod.getBoolConfig("buttonTimer.renderBorder")) {
                int borderColor = HudStyle.getBorderColor(mod, "buttonTimer");
                graphics.fill(0, 0, boxW, 1, borderColor);
                graphics.fill(0, boxH - 1, boxW, boxH, borderColor);
                graphics.fill(0, 0, 1, boxH, borderColor);
                graphics.fill(boxW - 1, 0, boxW, boxH, borderColor);
            }

            graphics.drawString(
                    mc.font, text,
                    padding,
                    padding,
                    HudStyle.getTextColor(mod, "buttonTimer"),
                    mod.getBoolConfig("buttonTimer.textShadow")
            );

            graphics.pose().popPose();
        }
    }
}
