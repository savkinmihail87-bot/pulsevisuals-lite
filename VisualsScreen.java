package com.example.pulsevisuals.gui;

import com.example.pulsevisuals.PulseVisualsClient;
import com.example.pulsevisuals.config.VisualConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class VisualsScreen extends Screen {
    private final VisualConfig cfg = PulseVisualsClient.CONFIG;

    public VisualsScreen() {
        super(Text.literal("PulseVisuals Lite"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2 - 100;
        int y = this.height / 2 - 90;

        addToggle(centerX, y, "HUD: ", () -> cfg.hudEnabled, v -> cfg.hudEnabled = v);
        addToggle(centerX, y + 26, "Watermark: ", () -> cfg.showWatermark, v -> cfg.showWatermark = v);
        addToggle(centerX, y + 52, "FPS: ", () -> cfg.showFps, v -> cfg.showFps = v);
        addToggle(centerX, y + 78, "Coords: ", () -> cfg.showCoords, v -> cfg.showCoords = v);
        addToggle(centerX, y + 104, "Target Ring: ", () -> cfg.targetRing, v -> cfg.targetRing = v);
        addToggle(centerX, y + 130, "China Hat: ", () -> cfg.chinaHat, v -> cfg.chinaHat = v);
        addToggle(centerX, y + 156, "Jump Circles: ", () -> cfg.jumpCircles, v -> cfg.jumpCircles = v);

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), btn -> close())
                .dimensions(centerX, y + 190, 200, 20)
                .build());
    }

    private void addToggle(int x, int y, String label, Getter getter, Setter setter) {
        addDrawableChild(ButtonWidget.builder(
                Text.literal(label + (getter.get() ? "ON" : "OFF")),
                btn -> {
                    boolean next = !getter.get();
                    setter.set(next);
                    btn.setMessage(Text.literal(label + (next ? "ON" : "OFF")));
                    cfg.save();
                }
        ).dimensions(x, y, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 112, cfg.accentColor);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        cfg.save();
        super.close();
    }

    private interface Getter { boolean get(); }
    private interface Setter { void set(boolean val); }
}
