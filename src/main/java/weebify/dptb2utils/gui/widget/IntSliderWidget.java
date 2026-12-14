package weebify.dptb2utils.gui.widget;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public class IntSliderWidget extends AbstractSliderButton {
    private final String label;
    private final String suffix;
    private final int min;
    private final int max;
    private final Consumer<Integer> onChange;
    private int currentValue;

    public IntSliderWidget(int x, int y, int width, int height, String label, String suffix, int min, int max, int initial, Consumer<Integer> onChange) {
        super(x, y, width, height, Component.empty(), toSliderValue(initial, min, max));
        this.label = label;
        this.suffix = suffix;
        this.min = min;
        this.max = max;
        this.onChange = onChange;
        this.currentValue = Mth.clamp(initial, min, max);
        this.updateMessage();
    }

    private static double toSliderValue(int val, int min, int max) {
        if (max <= min) return 0.0;
        int clamped = Mth.clamp(val, min, max);
        return (double) (clamped - min) / (max - min);
    }

    public void setIntValue(int val) {
        this.currentValue = Mth.clamp(val, min, max);
        this.value = toSliderValue(this.currentValue, min, max);
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        this.setMessage(Component.literal(this.label + ": " + this.currentValue + this.suffix));
    }

    @Override
    protected void applyValue() {
        int raw = (int) Math.round(min + this.value * (max - min));
        this.currentValue = Mth.clamp(raw, min, max);
        this.value = toSliderValue(this.currentValue, min, max);
        this.updateMessage();
        if (this.onChange != null) {
            this.onChange.accept(this.currentValue);
        }
    }
}
