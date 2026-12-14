package weebify.dptb2utils.gui.widget;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public class FloatSliderWidget extends AbstractSliderButton {
    private final String label;
    private final String suffix;
    private final float min;
    private final float max;
    private final float step;
    private final Consumer<Float> onChange;
    private float currentValue;

    public FloatSliderWidget(int x, int y, int width, int height, String label, String suffix, float min, float max, float step, float initial, Consumer<Float> onChange) {
        super(x, y, width, height, Component.empty(), toSliderValue(initial, min, max, step));
        this.label = label;
        this.suffix = suffix;
        this.min = min;
        this.max = max;
        this.step = step;
        this.onChange = onChange;
        this.currentValue = snapAndClamp(initial, min, max, step);
        this.updateMessage();
    }

    private static float snapAndClamp(float val, float min, float max, float step) {
        float clamped = Mth.clamp(val, min, max);
        return Math.round(clamped / step) * step;
    }

    private static double toSliderValue(float val, float min, float max, float step) {
        if (max <= min) return 0.0;
        float clamped = snapAndClamp(val, min, max, step);
        return (clamped - min) / (max - min);
    }

    public void setFloatValue(float val) {
        this.currentValue = snapAndClamp(val, min, max, step);
        this.value = toSliderValue(this.currentValue, min, max, step);
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        this.setMessage(Component.literal(String.format("%s: %.2f%s", this.label, this.currentValue, this.suffix)));
    }

    @Override
    protected void applyValue() {
        float raw = (float) (min + this.value * (max - min));
        this.currentValue = snapAndClamp(raw, min, max, step);
        this.value = toSliderValue(this.currentValue, min, max, step);
        this.updateMessage();
        if (this.onChange != null) {
            this.onChange.accept(this.currentValue);
        }
    }
}
