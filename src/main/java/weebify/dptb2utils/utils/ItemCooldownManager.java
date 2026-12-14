package weebify.dptb2utils.utils;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.gui.screen.HudLayoutScreen;
import weebify.dptb2utils.gui.screen.ItemCooldownConfigScreen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ItemCooldownManager {
    public enum Items {
        BEAR_TRAP("Bear Trap", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/trap.png")),
        LANDMINE("Landmine", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/landmine.png")),
        BIRD("Bird", 400, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/bird.png")),
        GROUND_POUND("Ground Pound", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/pound.png")),
        EXPLOSIVE_CAKE("Explosive Cake", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/cake.png")),
        REMOTE_ACTIVATION("Remote Activation", 400, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/remote.png")),
        SMOKE_BOMB("Smoke Bomb", 400, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/smoke.png")),
        FREEZE_RAY("Freeze Ray", 400, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/freeze.png")),
        SWAP_CRYSTAL("Swap Crystal", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/swap.png")),
        IMMUNE_APPLE("Immune Apple", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/immune.png")),
        LASSO("Lasso", 400, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/lasso.png")),
        FIREWORK("Firework", 600, ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "textures/items/firework.png"));

        public final String name;
        public final int cooldown;
        public final ResourceLocation texture;
        public static final Map<String, Items> NAME_MAP = new HashMap<>();

        static {
            for (Items item : values()) {
                NAME_MAP.put(item.name, item);
            }
        }

        Items(String name, int cooldown, ResourceLocation texture) {
            this.name = name;
            this.cooldown = cooldown;
            this.texture = texture;
        }
    }

    public static Map<String, Integer> currentCooldowns = new LinkedHashMap<>();
    public static String lastAdded = "";
    public static String lastRaycast = "";
    public static final List<String> RAYCAST_ITEMS = Arrays.asList("Freeze Ray", "Swap Crystal", "Lasso");

    public static void reset() {
        currentCooldowns.clear();
        lastAdded = "";
        lastRaycast = "";
    }

    public static boolean isInMap(double x, double y, double z) {
        if (x >= -1 && x <= 124 && y >= 7 && y <= 72 && z >= -113 && z <= 140) {
            return true;
        }
        if (x >= -105 && x <= -18 && y >= 120 && y <= 195 && z >= -108 && z <= 138) {
            return true;
        }
        return false;
    }

    public static boolean isInSpawn(double x, double y, double z) {
        if (x >= -1 && x <= 123 && y >= 13 && y <= 72 && z >= -115 && z <= -85) {
            return true;
        }
        if (x >= 56 && x <= 66 && y >= 17 && y <= 31 && z >= -85 && z <= -66) {
            return true;
        }
        if (x >= -105 && x <= -19 && y >= 144 && y <= 194 && z >= -115 && z <= -80) {
            return true;
        }
        if (x >= -67 && x <= -57 && y >= 144 && y <= 158 && z >= -80 && z <= -60) {
            return true;
        }
        return false;
    }

    public static boolean isInPkCiv(double x, double y, double z) {
        if (x >= -1 && x <= 55 && y >= 19 && y <= 72 && z >= -85 && z <= -67) {
            return true;
        }
        if (x >= -105 && x <= -68 && y >= 144 && y <= 194 && z >= -75 && z <= -62) {
            return true;
        }
        return false;
    }

    public static void addCooldown(String itemName) {
        if (Items.NAME_MAP.containsKey(itemName) && !currentCooldowns.containsKey(itemName)) {
            currentCooldowns.put(itemName, Items.NAME_MAP.get(itemName).cooldown);
            lastAdded = itemName;
        }
    }

    public static Map<String, Integer> generateRandomCooldowns() {
        Map<String, Integer> randomCooldowns = new LinkedHashMap<>();
        for (String itemName : Items.NAME_MAP.keySet()) {
            if (Math.random() > 0.6) {
                randomCooldowns.put(itemName, (int) (Items.NAME_MAP.get(itemName).cooldown * Math.random()));
            }
        }
        if (randomCooldowns.isEmpty()) {
            String itemName = Items.NAME_MAP.get(Items.NAME_MAP.keySet().stream().toList().get((int) (Math.random() * Items.NAME_MAP.size()))).name;
            int randomTicks = (int) (Math.random() * 400);
            randomCooldowns.put(itemName, randomTicks);
        }
        return randomCooldowns;
    }

    public static List<Map.Entry<String, Integer>> getOrderedCooldowns(Map<String, Integer> source, String sortOrder) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(source.entrySet());
        if ("shortest".equals(sortOrder)) {
            list.sort(Comparator.comparingInt(Map.Entry::getValue));
        } else if ("longest".equals(sortOrder)) {
            list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        }
        return list;
    }

    public static int[] computeDimensions(Font font, Map<String, Integer> cooldowns, DPTB2Utils mod) {
        int padding = Mth.clamp(mod.getIntConfig("itemCooldown.padding"), 0, 12);
        int lineSpacing = Mth.clamp(mod.getIntConfig("itemCooldown.lineSpacing"), 16, 28);
        boolean showIcons = mod.getBoolConfig("itemCooldown.showIcons");
        boolean showBars = mod.getBoolConfig("itemCooldown.showBars");
        boolean showText = mod.getBoolConfig("itemCooldown.showText");
        boolean showDecimals = mod.getBoolConfig("itemCooldown.showDecimals");
        float barScale = Mth.clamp(mod.getFloatConfig("itemCooldown.barWidthScale"), 0.5f, 2.0f);

        int maxWidth = padding * 2;
        for (Map.Entry<String, Integer> entry : cooldowns.entrySet()) {
            Items item = Items.NAME_MAP.get(entry.getKey());
            if (item == null) continue;
            int rowWidth = padding * 2;
            if (showIcons) {
                rowWidth += 16;
                if (showBars || showText) rowWidth += 4;
            }
            if (showBars) {
                int barWidth = Math.max(10, Math.round(0.2f * item.cooldown * barScale));
                rowWidth += barWidth;
                if (showText) rowWidth += 6;
            }
            if (showText) {
                rowWidth += font.width(HudStyle.formatSeconds(entry.getValue(), showDecimals));
            }
            maxWidth = Math.max(maxWidth, rowWidth);
        }
        if (maxWidth < 20) maxWidth = 20;
        int totalHeight = Math.max(16, cooldowns.size() * lineSpacing + padding * 2 - (lineSpacing - 16));
        return new int[]{maxWidth, totalHeight};
    }

    public static void renderCooldownRows(GuiGraphics graphics, Font font, Map<String, Integer> cooldowns, DPTB2Utils mod, int maxWidth, int totalHeight) {
        int padding = Mth.clamp(mod.getIntConfig("itemCooldown.padding"), 0, 12);
        int lineSpacing = Mth.clamp(mod.getIntConfig("itemCooldown.lineSpacing"), 16, 28);
        boolean alignLeft = "left".equals(mod.getStringConfig("itemCooldown.textAlign"));
        boolean showIcons = mod.getBoolConfig("itemCooldown.showIcons");
        boolean showBars = mod.getBoolConfig("itemCooldown.showBars");
        boolean showText = mod.getBoolConfig("itemCooldown.showText");
        boolean showDecimals = mod.getBoolConfig("itemCooldown.showDecimals");
        boolean textShadow = mod.getBoolConfig("itemCooldown.textShadow");
        float barScale = Mth.clamp(mod.getFloatConfig("itemCooldown.barWidthScale"), 0.5f, 2.0f);
        int barHeight = Mth.clamp(mod.getIntConfig("itemCooldown.barHeight"), 4, 14);
        int barStartColor = HudStyle.parseArgb(mod.getStringConfig("itemCooldown.barColorStart"), 0x55FF55);
        int barEndColor = HudStyle.parseArgb(mod.getStringConfig("itemCooldown.barColorEnd"), 0xFF5555);
        int barBgColor = HudStyle.parseArgb(mod.getStringConfig("itemCooldown.barBgColor"), 0x555555);
        int textColor = HudStyle.getTextColor(mod, "itemCooldown");

        if (mod.getBoolConfig("itemCooldown.renderBackground")) {
            graphics.fill(
                    alignLeft ? 0 : -maxWidth,
                    0,
                    alignLeft ? maxWidth : 0,
                    totalHeight,
                    HudStyle.getBgColor(mod, "itemCooldown")
            );
        }

        if (mod.getBoolConfig("itemCooldown.renderBorder")) {
            int left = alignLeft ? 0 : -maxWidth;
            int right = alignLeft ? maxWidth : 0;
            int borderColor = HudStyle.getBorderColor(mod, "itemCooldown");
            graphics.fill(left, 0, right, 1, borderColor);
            graphics.fill(left, totalHeight - 1, right, totalHeight, borderColor);
            graphics.fill(left, 0, left + 1, totalHeight, borderColor);
            graphics.fill(right - 1, 0, right, totalHeight, borderColor);
        }

        List<Map.Entry<String, Integer>> ordered = getOrderedCooldowns(cooldowns, mod.getStringConfig("itemCooldown.sortOrder"));
        int i = 0;
        for (Map.Entry<String, Integer> entry : ordered) {
            Items item = Items.NAME_MAP.get(entry.getKey());
            if (item == null) continue;
            int ticksLeft = entry.getValue();

            int y = padding + i * lineSpacing;
            int cursorX = alignLeft ? padding : -padding;

            if (showIcons) {
                int iconX = alignLeft ? cursorX : cursorX - 16;
                graphics.blit(RenderType::guiTextured, item.texture, iconX, y, 0, 0, 16, 16, 16, 16);
                cursorX = alignLeft ? iconX + 20 : iconX - 4;
            }

            if (showBars) {
                int barWidth = Math.max(10, Math.round(0.2f * item.cooldown * barScale));
                int barX = alignLeft ? cursorX : cursorX - barWidth;
                int barY = y + (16 - barHeight) / 2;
                float progress = (float) ticksLeft / item.cooldown;
                int filled = Math.round(barWidth * progress);
                int barColor = HudStyle.lerpColor(barStartColor, barEndColor, progress);

                graphics.fill(barX, barY, barX + barWidth, barY + barHeight, barBgColor);
                if (alignLeft) {
                    graphics.fill(barX, barY, barX + filled, barY + barHeight, barColor);
                } else {
                    graphics.fill(barX + barWidth - filled, barY, barX + barWidth, barY + barHeight, barColor);
                }
                cursorX = alignLeft ? barX + barWidth + 6 : barX - 6;
            }

            if (showText) {
                String text = HudStyle.formatSeconds(ticksLeft, showDecimals);
                int textX = alignLeft ? cursorX : cursorX - font.width(text);
                int glyphH = Math.max(1, font.lineHeight - 2);
                int textY = y + (16 - glyphH) / 2;
                graphics.drawString(font, text, textX, textY, textColor, textShadow);
            }

            i++;
        }
    }

    public static void initialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!player.getItemInHand(hand).isEmpty() && DPTB2Utils.getInstance().isInDPTB2) {
                ItemStack stack = player.getItemInHand(hand);
                String itemName = stack.getHoverName().getString();
                if (Items.NAME_MAP.containsKey(itemName)) {
                    double x = player.getX();
                    double y = player.getY();
                    double z = player.getZ();
                    if (!isInPkCiv(x, y, z)) {
                        if ((itemName.equals("Immune Apple") || !isInSpawn(x, y, z)) && isInMap(x, y, z)) {
                            if (RAYCAST_ITEMS.contains(itemName)) {
                                lastRaycast = itemName;
                            } else {
                                addCooldown(itemName);
                            }
                        }
                    }
                }
            }

            return InteractionResult.PASS;
        });
        ClientTickEvents.START_CLIENT_TICK.register((mc) -> {
            if (!DPTB2Utils.getInstance().isInDPTB2) return;

            for (String itemName : currentCooldowns.keySet().toArray(new String[0])) {
                int timeLeft = currentCooldowns.get(itemName);
                if (timeLeft > 0) {
                    currentCooldowns.put(itemName, timeLeft - 1);
                } else {
                    currentCooldowns.remove(itemName);
                    if (ItemCooldownManager.RAYCAST_ITEMS.contains(itemName)) {
                        lastRaycast = "";
                    }
                }
            }
        });

        HudLayerRegistrationCallback.EVENT.register((drawer) -> {
            drawer.attachLayerAfter(
                    IdentifiedLayer.HOTBAR_AND_BARS,
                    ResourceLocation.fromNamespaceAndPath(DPTB2Utils.MOD_ID, "item_cooldowns"),
                    ItemCooldownManager::renderItemCooldowns
            );
        });
    }

    private static void renderItemCooldowns(GuiGraphics graphics, DeltaTracker renderTickCounter) {
        Minecraft mc = Minecraft.getInstance();
        DPTB2Utils mod = DPTB2Utils.getInstance();

        if (mod.isInDPTB2 && mod.getBoolConfig("itemCooldown.enabled")
                && !currentCooldowns.isEmpty()
                && !(mc.screen instanceof ItemCooldownConfigScreen)
                && !(mc.screen instanceof HudLayoutScreen)) {
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            int posX = (int) (mod.getFloatConfig("itemCooldown.posX") * width);
            int posY = (int) (mod.getFloatConfig("itemCooldown.posY") * height);
            float scale = Math.max(0.5f, Math.min(2.5f, mod.getFloatConfig("itemCooldown.scale")));

            int[] dims = computeDimensions(mc.font, currentCooldowns, mod);

            graphics.pose().pushPose();
            graphics.pose().translate(posX, posY, 0);
            graphics.pose().scale(scale, scale, 1.0f);

            renderCooldownRows(graphics, mc.font, currentCooldowns, mod, dims[0], dims[1]);

            graphics.pose().popPose();
        }
    }
}
