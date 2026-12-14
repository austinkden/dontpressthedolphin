package weebify.dptb2utils.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import weebify.dptb2utils.DPTB2Utils;
import weebify.dptb2utils.utils.MicroTimerManager;

import java.util.List;
import java.util.function.Consumer;

public class DraggableMicroTimer extends AbstractWidget {
    private enum Corner { NONE, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private static final int HANDLE_RADIUS = 5;
    private static final int HANDLE_DRAW = 2;
    private static final int SNAP_THRESHOLD = 4;

    private boolean dragging = false;
    private Corner resizingCorner = Corner.NONE;
    private final int eventTicks, trafficTicks, doorTicks, blessingTicks, bankTicks;
    private final String eventName, trafficStatus, doorStatus, bankStatus;
    private int dragOffsetX, dragOffsetY;
    private float anchorCornerX, anchorCornerY;
    private boolean snappedX = false;
    private boolean snappedY = false;

    public int baseWidth;
    public int baseHeight;
    public float relX, relY;
    public float scale;
    private Consumer<Float> onScaleChange;

    public DraggableMicroTimer(float relX, float relY, float scale,
                               int eventTicks, String eventName,
                               int blessingTicks,
                               int trafficTicks, String trafficStatus,
                               int doorTicks, String doorStatus,
                               int bankTicks, String bankStatus) {
        super(0, 0, 20, 20, Component.empty());
        this.relX = relX;
        this.relY = relY;
        this.scale = HudScaleSliderWidget.snapAndClamp(scale);
        this.eventTicks = eventTicks;
        this.eventName = eventName;
        this.blessingTicks = blessingTicks;
        this.trafficTicks = trafficTicks;
        this.trafficStatus = trafficStatus;
        this.doorTicks = doorTicks;
        this.doorStatus = doorStatus;
        this.bankTicks = bankTicks;
        this.bankStatus = bankStatus;
        this.refreshDimensions();
    }

    private List<Component> getPreviewLines() {
        return MicroTimerManager.buildLines(
                DPTB2Utils.getInstance(),
                0,
                eventTicks, eventName,
                blessingTicks,
                trafficTicks, trafficStatus,
                doorTicks, doorStatus,
                bankTicks, bankStatus,
                true
        );
    }

    public void refreshDimensions() {
        DPTB2Utils mod = DPTB2Utils.getInstance();
        Font font = Minecraft.getInstance().font;
        int padding = Mth.clamp(mod.getIntConfig("microTimer.padding"), 0, 12);
        int lineSpacing = Mth.clamp(mod.getIntConfig("microTimer.lineSpacing"), 0, 10);
        List<Component> lines = getPreviewLines();
        if (lines.isEmpty()) {
            this.baseWidth = 60;
            this.baseHeight = Math.max(1, font.lineHeight - 2 + padding * 2);
        } else {
            int maxW = 0;
            for (Component line : lines) {
                maxW = Math.max(maxW, font.width(line));
            }
            this.baseWidth = Math.max(1, maxW + padding * 2);
            this.baseHeight = Math.max(1, lines.size() * font.lineHeight + Math.max(0, lines.size() - 1) * lineSpacing - 2 + padding * 2);
        }
        this.setWidth(this.baseWidth);
        this.setHeight(this.baseHeight);
    }

    public void setOnScaleChange(Consumer<Float> onScaleChange) {
        this.onScaleChange = onScaleChange;
    }

    public void setScale(float scale) {
        this.scale = HudScaleSliderWidget.snapAndClamp(scale);
        Minecraft client = Minecraft.getInstance();
        clampAndSync(client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
    }

    public void updatePosition(int screenWidth, int screenHeight) {
        refreshDimensions();
        this.setX((int) (screenWidth * relX));
        this.setY((int) (screenHeight * relY));
        clampAndSync(screenWidth, screenHeight);
    }

    public void nudge(int dx, int dy, int screenWidth, int screenHeight) {
        this.setX(this.getX() + dx);
        this.setY(this.getY() + dy);
        clampAndSync(screenWidth, screenHeight);
    }

    private int scaledWidth() {
        return Math.max(1, Math.round(baseWidth * scale));
    }

    private int scaledHeight() {
        return Math.max(1, Math.round(baseHeight * scale));
    }

    private void clampAndSync(int screenWidth, int screenHeight) {
        int sw = scaledWidth();
        int sh = scaledHeight();
        int clampedX = Math.max(0, Math.min(this.getX(), Math.max(0, screenWidth - sw)));
        int clampedY = Math.max(0, Math.min(this.getY(), Math.max(0, screenHeight - sh)));
        this.setX(clampedX);
        this.setY(clampedY);
        if (screenWidth > 0) this.relX = (float) clampedX / screenWidth;
        if (screenHeight > 0) this.relY = (float) clampedY / screenHeight;
    }

    private Corner getCornerAt(double mouseX, double mouseY) {
        int left = getX();
        int top = getY();
        int right = left + scaledWidth();
        int bottom = top + scaledHeight();

        if (Math.abs(mouseX - left) <= HANDLE_RADIUS && Math.abs(mouseY - top) <= HANDLE_RADIUS) return Corner.TOP_LEFT;
        if (Math.abs(mouseX - right) <= HANDLE_RADIUS && Math.abs(mouseY - top) <= HANDLE_RADIUS) return Corner.TOP_RIGHT;
        if (Math.abs(mouseX - left) <= HANDLE_RADIUS && Math.abs(mouseY - bottom) <= HANDLE_RADIUS) return Corner.BOTTOM_LEFT;
        if (Math.abs(mouseX - right) <= HANDLE_RADIUS && Math.abs(mouseY - bottom) <= HANDLE_RADIUS) return Corner.BOTTOM_RIGHT;
        return Corner.NONE;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        refreshDimensions();
        Minecraft mc = Minecraft.getInstance();
        DPTB2Utils mod = DPTB2Utils.getInstance();
        List<Component> lines = getPreviewLines();

        if (dragging) {
            int sw = mc.getWindow().getGuiScaledWidth();
            int sh = mc.getWindow().getGuiScaledHeight();
            if (snappedX) graphics.fill(sw / 2, 0, sw / 2 + 1, sh, 0x6655FFFF);
            if (snappedY) graphics.fill(0, sh / 2, sw, sh / 2 + 1, 0x6655FFFF);
        }

        graphics.pose().pushMatrix();
        graphics.pose().translate(getX(), getY());
        graphics.pose().scale(scale, scale);

        if (lines.isEmpty()) {
            graphics.fill(0, 0, baseWidth, baseHeight, 0x44000000);
            graphics.text(mc.font, "All lines hidden", 4, 4, 0xFFAAAAAA, false);
        } else {
            MicroTimerManager.renderLines(graphics, mc.font, lines, mod, baseWidth, baseHeight);
        }

        graphics.pose().popMatrix();

        int left = getX();
        int top = getY();
        int right = left + scaledWidth();
        int bottom = top + scaledHeight();
        Corner hovered = getCornerAt(mouseX, mouseY);

        graphics.fill(left, top, right, top + 1, 0x55FFFFFF);
        graphics.fill(left, bottom - 1, right, bottom, 0x55FFFFFF);
        graphics.fill(left, top, left + 1, bottom, 0x55FFFFFF);
        graphics.fill(right - 1, top, right, bottom, 0x55FFFFFF);

        drawHandle(graphics, left, top, hovered == Corner.TOP_LEFT || resizingCorner == Corner.TOP_LEFT);
        drawHandle(graphics, right, top, hovered == Corner.TOP_RIGHT || resizingCorner == Corner.TOP_RIGHT);
        drawHandle(graphics, left, bottom, hovered == Corner.BOTTOM_LEFT || resizingCorner == Corner.BOTTOM_LEFT);
        drawHandle(graphics, right, bottom, hovered == Corner.BOTTOM_RIGHT || resizingCorner == Corner.BOTTOM_RIGHT);
    }

    private static void drawHandle(GuiGraphicsExtractor graphics, int cx, int cy, boolean active) {
        int color = active ? 0xFFFFFF55 : 0xFFFFFFFF;
        graphics.fill(cx - HANDLE_DRAW, cy - HANDLE_DRAW, cx + HANDLE_DRAW, cy + HANDLE_DRAW, color);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (getCornerAt(mouseX, mouseY) != Corner.NONE) return true;
        return mouseX >= this.getX() && mouseX < this.getX() + scaledWidth() &&
               mouseY >= this.getY() && mouseY < this.getY() + scaledHeight();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        if (button == 0) {
            Corner corner = getCornerAt(mouseX, mouseY);
            if (corner != Corner.NONE) {
                resizingCorner = corner;
                int left = getX();
                int top = getY();
                int right = left + scaledWidth();
                int bottom = top + scaledHeight();
                switch (corner) {
                    case TOP_LEFT -> { anchorCornerX = right; anchorCornerY = bottom; }
                    case TOP_RIGHT -> { anchorCornerX = left; anchorCornerY = bottom; }
                    case BOTTOM_LEFT -> { anchorCornerX = right; anchorCornerY = top; }
                    case BOTTOM_RIGHT -> { anchorCornerX = left; anchorCornerY = top; }
                    default -> {}
                }
                return true;
            }
            if (this.isMouseOver(mouseX, mouseY)) {
                dragging = true;
                dragOffsetX = (int) (mouseX - this.getX());
                dragOffsetY = (int) (mouseY - this.getY());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0 && (dragging || resizingCorner != Corner.NONE)) {
            dragging = false;
            resizingCorner = Corner.NONE;
            snappedX = false;
            snappedY = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double dx, double dy) {
        double mouseX = click.x();
        double mouseY = click.y();
        Minecraft client = Minecraft.getInstance();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();

        if (resizingCorner != Corner.NONE) {
            float sx = (float) Math.abs(mouseX - anchorCornerX) / baseWidth;
            float sy = (float) Math.abs(mouseY - anchorCornerY) / baseHeight;
            float newScale = HudScaleSliderWidget.snapAndClamp(Math.max(sx, sy));
            this.scale = newScale;

            int sw = scaledWidth();
            int sh = scaledHeight();
            switch (resizingCorner) {
                case TOP_LEFT -> {
                    this.setX(Math.round(anchorCornerX - sw));
                    this.setY(Math.round(anchorCornerY - sh));
                }
                case TOP_RIGHT -> {
                    this.setX(Math.round(anchorCornerX));
                    this.setY(Math.round(anchorCornerY - sh));
                }
                case BOTTOM_LEFT -> {
                    this.setX(Math.round(anchorCornerX - sw));
                    this.setY(Math.round(anchorCornerY));
                }
                case BOTTOM_RIGHT -> {
                    this.setX(Math.round(anchorCornerX));
                    this.setY(Math.round(anchorCornerY));
                }
                default -> {}
            }
            clampAndSync(screenWidth, screenHeight);
            if (this.onScaleChange != null) {
                this.onScaleChange.accept(this.scale);
            }
            return true;
        }

        if (dragging) {
            int nx = (int) (mouseX - dragOffsetX);
            int ny = (int) (mouseY - dragOffsetY);
            int sw = scaledWidth();
            int sh = scaledHeight();
            int centerX = nx + sw / 2;
            int centerY = ny + sh / 2;
            snappedX = Math.abs(centerX - screenWidth / 2) <= SNAP_THRESHOLD;
            snappedY = Math.abs(centerY - screenHeight / 2) <= SNAP_THRESHOLD;
            if (snappedX) nx = screenWidth / 2 - sw / 2;
            if (snappedY) ny = screenHeight / 2 - sh / 2;
            this.setX(nx);
            this.setY(ny);
            clampAndSync(screenWidth, screenHeight);
            return true;
        }
        return false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {}
}
