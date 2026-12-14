package weebify.dptb2utils.utils;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.gui.screen.HudLayoutScreen;
import weebify.dptb2utils.gui.screen.MicroTimerConfigScreen;

import java.util.ArrayList;
import java.util.List;

public class MicroTimerManager {
    public static final int DOOR_CYCLE_TICKS = 12000;

    public static int eventTimer = -1;
    public static int trafficTimer = -1;
    public static int doorTimer = -1;
    public static int blessingTimer = -1;
    public static int bankTimer = -1;
    public static String lastEvent = "N/A";
    public static String currentTraffic = "N/A";
    public static String currentDoor = "N/A";
    public static String bankStatus = "N/A";

    public static void reset() {
        eventTimer = -1;
        trafficTimer = -1;
        doorTimer = -1;
        blessingTimer = -1;
        bankTimer = -1;
        lastEvent = "N/A";
        currentTraffic = "N/A";
        currentDoor = "N/A";
        bankStatus = "N/A";
    }

    public static final String eventPrefix = "Last event: ";
    public static final String blessingPrefix = "Button Blessing: ";
    public static final String trafficPrefix = "Traffic light: ";
    public static final String doorPrefix = "Door: ";
    public static final String bankPrefix = "Bank: ";

    public static String[] EVENTS_LIST = {
            "§7§lMAYHEM",
            "§f§lDISABLED",
            "§c§lIMMUNITY",
            "§a§lJUMP BOOST",
            "§b§lSLIPPERY ICE",
            "§f§lNOTHING"
    };
    public static String[] LIGHTS_LIST = {
            "§a§lGREEN",
            "§c§lRED"
    };
    public static String[] BANK_LIST = {
            "§a§lOPEN",
            "§c§lCLOSED"
    };

    private static Component coloredTime(String text, String colorKey, int fallbackRgb) {
        DPTB2Utils mod = DPTB2Utils.getInstance();
        if (!mod.getBoolConfig("microTimer.colorCoding")) {
            return Component.literal(text);
        }
        return Component.literal(text).withStyle(Style.EMPTY.withColor(HudStyle.parseRgb(mod.getStringConfig(colorKey), fallbackRgb)));
    }

    public static Component eventTickToTime(int ticks) {
        if (ticks < 0) return Component.literal("N/A");
        String timeString = HudStyle.formatTicks(ticks, false);
        if (ticks >= 6000) return coloredTime(timeString, "microTimer.warn3Color", 0xFF5555);
        if (ticks >= 5100) return coloredTime(timeString, "microTimer.warn2Color", 0xFFAA00);
        if (ticks >= 4200) return coloredTime(timeString, "microTimer.warn1Color", 0xFFFF55);
        return Component.literal(timeString);
    }

    public static Component trafficTickToTime(int ticks, boolean isGreen) {
        if (ticks < 0) return Component.literal("N/A");
        String timeString = HudStyle.formatTicks(ticks, false);
        if (!isGreen) return coloredTime(timeString, "microTimer.warn3Color", 0xFF5555);
        if (ticks <= 160) return coloredTime(timeString, "microTimer.warn2Color", 0xFFAA00);
        if (ticks <= 320) return coloredTime(timeString, "microTimer.warn1Color", 0xFFFF55);
        return Component.literal(timeString);
    }

    public static Component doorTickToTime(int ticks) {
        if (ticks < 0) return Component.literal("N/A");
        boolean countdown = DPTB2Utils.getInstance().getBoolConfig("microTimer.doorCountdown");
        if (countdown) {
            int remaining = Math.max(0, DOOR_CYCLE_TICKS - ticks);
            String timeString = HudStyle.formatTicks(remaining, false);
            if (remaining <= 0) return coloredTime(timeString, "microTimer.warn3Color", 0xFF5555);
            if (remaining <= 900) return coloredTime(timeString, "microTimer.warn2Color", 0xFFAA00);
            if (remaining <= 1800) return coloredTime(timeString, "microTimer.warn1Color", 0xFFFF55);
            return Component.literal(timeString);
        }
        String timeString = HudStyle.formatTicks(ticks, false);
        if (ticks >= 12000) return coloredTime(timeString, "microTimer.warn3Color", 0xFF5555);
        if (ticks >= 11100) return coloredTime(timeString, "microTimer.warn2Color", 0xFFAA00);
        if (ticks >= 10200) return coloredTime(timeString, "microTimer.warn1Color", 0xFFFF55);
        return Component.literal(timeString);
    }

    public static Component blessingTickToTime(int ticks) {
        if (ticks < 0) return Component.literal("N/A");
        String timeString = HudStyle.formatTicks(ticks, false);
        if (ticks <= 60) return coloredTime(timeString, "microTimer.warn3Color", 0xFF5555);
        if (ticks <= 100) return coloredTime(timeString, "microTimer.warn2Color", 0xFFAA00);
        if (ticks <= 200) return coloredTime(timeString, "microTimer.warn1Color", 0xFFFF55);
        return Component.literal(timeString);
    }

    public static Component bankTickToTime(int ticks) {
        if (ticks < 0) return Component.literal("N/A");
        String timeString = HudStyle.formatTicks(ticks, false);
        if (ticks <= 20) return coloredTime(timeString, "microTimer.goodColor", 0x55FF55);
        return Component.literal(timeString);
    }

    private static String stripFormattingIfDisabled(String s, boolean colorCoding) {
        return colorCoding ? s : s.replaceAll("§.", "");
    }

    public static List<Component> buildLines(
            DPTB2Utils mod,
            int currentMap,
            int eventTicks, String eventName,
            int blessingTicks,
            int trafficTicks, String trafficStatus,
            int doorTicks, String doorStatus,
            int bankTicks, String bankStatusStr,
            boolean previewMode
    ) {
        boolean compact = mod.getBoolConfig("microTimer.compactMode");
        boolean hideNA = !previewMode && mod.getBoolConfig("microTimer.hideWhenNA");
        boolean colorCoding = mod.getBoolConfig("microTimer.colorCoding");

        String ePrefix = compact ? "Event: " : eventPrefix;
        String bPrefix = compact ? "Blessing: " : blessingPrefix;
        String tPrefix = compact ? "Traffic: " : trafficPrefix;
        String dPrefix = compact ? "Door: " : doorPrefix;
        String kPrefix = compact ? "Bank: " : bankPrefix;

        List<Component> lines = new ArrayList<>();

        if (mod.getBoolConfig("microTimer.showEvent") && (!hideNA || eventTicks >= 0)) {
            MutableComponent line = Component.literal(ePrefix + stripFormattingIfDisabled(eventName, colorCoding) + "§r (");
            line.append(eventTickToTime(eventTicks));
            line.append(Component.literal("§r)"));
            lines.add(line);
        }
        if (mod.getBoolConfig("microTimer.showBlessing") && (!hideNA || blessingTicks >= 0)) {
            MutableComponent line = Component.literal(bPrefix);
            line.append(blessingTickToTime(blessingTicks));
            lines.add(line);
        }

        boolean showTrafficDoor = previewMode || currentMap == 2;
        boolean showBank = previewMode || currentMap == 1;

        if (showTrafficDoor) {
            if (mod.getBoolConfig("microTimer.showTraffic") && (!hideNA || trafficTicks >= 0)) {
                MutableComponent line = Component.literal(tPrefix + stripFormattingIfDisabled(trafficStatus, colorCoding) + "§r (");
                line.append(trafficTickToTime(trafficTicks, !"§c§lRED".equals(trafficStatus)));
                line.append(Component.literal("§r)"));
                lines.add(line);
            }
            if (mod.getBoolConfig("microTimer.showDoor") && (!hideNA || doorTicks >= 0)) {
                MutableComponent line = Component.literal(dPrefix + stripFormattingIfDisabled(doorStatus, colorCoding) + "§r (");
                line.append(doorTickToTime(doorTicks));
                line.append(Component.literal("§r)"));
                lines.add(line);
            }
        }
        if (showBank) {
            if (mod.getBoolConfig("microTimer.showBank") && (!hideNA || bankTicks >= 0)) {
                MutableComponent line = Component.literal(kPrefix);
                line.append(bankTickToTime(bankTicks));
                line.append(Component.literal("§r (" + stripFormattingIfDisabled(bankStatusStr, colorCoding) + "§r)"));
                lines.add(line);
            }
        }

        return lines;
    }

    public static void renderLines(GuiGraphics graphics, Font font, List<Component> lines, DPTB2Utils mod, int boxW, int boxH) {
        int padding = Mth.clamp(mod.getIntConfig("microTimer.padding"), 0, 12);
        int lineSpacing = Mth.clamp(mod.getIntConfig("microTimer.lineSpacing"), 0, 10);
        String align = mod.getStringConfig("microTimer.textAlign");
        int textColor = HudStyle.getTextColor(mod, "microTimer");
        boolean textShadow = mod.getBoolConfig("microTimer.textShadow");

        if (mod.getBoolConfig("microTimer.renderBackground")) {
            graphics.fill(0, 0, boxW, boxH, HudStyle.getBgColor(mod, "microTimer"));
        }

        if (mod.getBoolConfig("microTimer.renderBorder")) {
            int borderColor = HudStyle.getBorderColor(mod, "microTimer");
            graphics.fill(0, 0, boxW, 1, borderColor);
            graphics.fill(0, boxH - 1, boxW, boxH, borderColor);
            graphics.fill(0, 0, 1, boxH, borderColor);
            graphics.fill(boxW - 1, 0, boxW, boxH, borderColor);
        }

        int cursorY = padding;
        for (Component line : lines) {
            int lineW = font.width(line);
            int drawX = switch (align) {
                case "center" -> (boxW - lineW) / 2;
                case "right" -> boxW - padding - lineW;
                default -> padding;
            };
            graphics.drawString(font, line, drawX, cursorY, textColor, textShadow);
            cursorY += font.lineHeight + lineSpacing;
        }
    }

    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register((mc) -> {
            if (!DPTB2Utils.getInstance().isInDPTB2) return;

            if (MicroTimerManager.eventTimer >= 0) {
                MicroTimerManager.eventTimer += 1;
            }
            if (MicroTimerManager.eventTimer >= 6100) {
                MicroTimerManager.eventTimer -= 6000;
                MicroTimerManager.lastEvent = "§f§lNOTHING";
            }

            if (MicroTimerManager.trafficTimer > 0) {
                MicroTimerManager.trafficTimer -= 1;
            }
            if (MicroTimerManager.doorTimer >= 0) {
                MicroTimerManager.doorTimer += 1;
            }

            if (MicroTimerManager.blessingTimer >= 0) {
                MicroTimerManager.blessingTimer -= 1;
            }

            if (MicroTimerManager.bankTimer > 0) {
                MicroTimerManager.bankTimer -= 1;
            }
        });

        HudLayerRegistrationCallback.EVENT.register((drawer) -> {
            drawer.attachLayerAfter(
                    IdentifiedLayer.HOTBAR_AND_BARS,
                    ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "micro_timer"),
                    MicroTimerManager::renderMicroTimer
            );
        });
    }

    private static void renderMicroTimer(GuiGraphics graphics, DeltaTracker renderTickCounter) {
        Minecraft mc = Minecraft.getInstance();
        DPTB2Utils mod = DPTB2Utils.getInstance();

        if (mod.isInDPTB2 && mod.getBoolConfig("microTimer.enabled")
                && !(mc.screen instanceof MicroTimerConfigScreen)
                && !(mc.screen instanceof HudLayoutScreen)) {
            List<Component> lines = buildLines(
                    mod, mod.currentMap,
                    eventTimer, lastEvent,
                    blessingTimer,
                    trafficTimer, currentTraffic,
                    doorTimer, currentDoor,
                    bankTimer, bankStatus,
                    false
            );
            if (lines.isEmpty()) return;

            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            int posX = (int) (mod.getFloatConfig("microTimer.posX") * width);
            int posY = (int) (mod.getFloatConfig("microTimer.posY") * height);
            float scale = Math.max(0.5f, Math.min(2.5f, mod.getFloatConfig("microTimer.scale")));

            int padding = Mth.clamp(mod.getIntConfig("microTimer.padding"), 0, 12);
            int lineSpacing = Mth.clamp(mod.getIntConfig("microTimer.lineSpacing"), 0, 10);

            int maxLineW = 0;
            for (Component line : lines) {
                maxLineW = Math.max(maxLineW, mc.font.width(line));
            }
            int boxW = Math.max(1, maxLineW + padding * 2);
            int boxH = Math.max(1, lines.size() * mc.font.lineHeight + Math.max(0, lines.size() - 1) * lineSpacing - 2 + padding * 2);

            graphics.pose().pushPose();
            graphics.pose().translate(posX, posY, 0);
            graphics.pose().scale(scale, scale, 1.0f);

            renderLines(graphics, mc.font, lines, mod, boxW, boxH);

            graphics.pose().popPose();
        }
    }
}
