package weebify.dptb2utils.utils;

import net.minecraft.util.Mth;
import weebify.dptb2utils.DPTB2Utils;

public class HudStyle {
    public static boolean isValidHex(String hex) {
        if (hex == null) return false;
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        if (clean.length() != 6) return false;
        for (int i = 0; i < 6; i++) {
            char c = clean.charAt(i);
            boolean isHex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!isHex) return false;
        }
        return true;
    }

    public static String normalizeHex(String hex) {
        if (hex == null) return "FFFFFF";
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        return clean.toUpperCase();
    }

    public static int parseRgb(String hex, int fallbackRgb) {
        if (!isValidHex(hex)) return fallbackRgb & 0x00FFFFFF;
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            return Integer.parseInt(clean, 16) & 0x00FFFFFF;
        } catch (NumberFormatException e) {
            return fallbackRgb & 0x00FFFFFF;
        }
    }

    public static int parseArgb(String hex, int fallbackRgb) {
        return 0xFF000000 | parseRgb(hex, fallbackRgb);
    }

    public static int withOpacity(int rgb, int opacityPercent) {
        int clamped = Mth.clamp(opacityPercent, 0, 100);
        int alpha = Math.round(clamped * 255.0f / 100.0f);
        return (alpha << 24) | (rgb & 0x00FFFFFF);
    }

    public static int getBgColor(DPTB2Utils mod, String category) {
        int rgb = parseRgb(mod.getStringConfig(category + ".bgColor"), 0x000000);
        int opacity = mod.getIntConfig(category + ".bgOpacity");
        return withOpacity(rgb, opacity);
    }

    public static int getBorderColor(DPTB2Utils mod, String category) {
        return parseArgb(mod.getStringConfig(category + ".borderColor"), 0xFFFFFF);
    }

    public static int getTextColor(DPTB2Utils mod, String category) {
        return parseArgb(mod.getStringConfig(category + ".textColor"), 0xFFFFFF);
    }

    public static int lerpColor(int startColor, int endColor, float t) {
        t = Mth.clamp(t, 0.0f, 1.0f);
        int a1 = (startColor >> 24) & 0xFF;
        int r1 = (startColor >> 16) & 0xFF;
        int g1 = (startColor >> 8) & 0xFF;
        int b1 = startColor & 0xFF;

        int a2 = (endColor >> 24) & 0xFF;
        int r2 = (endColor >> 16) & 0xFF;
        int g2 = (endColor >> 8) & 0xFF;
        int b2 = endColor & 0xFF;

        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static String formatTicks(int ticks, boolean showDecimals) {
        int safeTicks = Math.max(0, ticks);
        int totalSeconds = safeTicks / 20;
        int seconds = totalSeconds % 60;
        int minutes = (totalSeconds / 60) % 60;
        int hours = totalSeconds / 3600;

        String base = hours > 0
                ? String.format("%02d:%02d:%02d", hours, minutes, seconds)
                : String.format("%02d:%02d", minutes, seconds);

        if (showDecimals) {
            int tenths = (safeTicks % 20) / 2;
            return base + "." + tenths;
        }
        return base;
    }

    public static String formatSeconds(int ticks, boolean showDecimals) {
        int safeTicks = Math.max(0, ticks);
        if (showDecimals) {
            return String.format("%.1fs", safeTicks / 20.0f);
        }
        return (safeTicks / 20) + "s";
    }
}
