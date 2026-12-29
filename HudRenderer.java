package com.example.pulsevisuals.render;

import com.example.pulsevisuals.PulseVisualsClient;
import com.example.pulsevisuals.config.VisualConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class HudRenderer implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter tickCounter) {
        VisualConfig cfg = PulseVisualsClient.CONFIG;
        if (!cfg.hudEnabled) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        int x = 10;
        int y = 10;

        if (cfg.showWatermark) {
            String title = "PulseVisuals Lite";
            int w = tr.getWidth(title) + 12;
            ctx.fill(x, y, x + w, y + 16, 0x9012121A);
            ctx.fill(x, y, x + 2, y + 16, cfg.accentColor);
            ctx.drawTextWithShadow(tr, title, x + 6, y + 4, 0xFFFFFFFF);
            y += 20;
        }

        if (cfg.showFps) {
            String fps = "FPS: " + mc.getCurrentFps();
            int w = tr.getWidth(fps) + 12;
            ctx.fill(x, y, x + w, y + 14, 0x8012121A);
            ctx.drawTextWithShadow(tr, fps, x + 6, y + 3, 0xFFE0E0FF);
            y += 17;
        }

        if (cfg.showCoords) {
            String coords = String.format("XYZ: %.0f / %.0f / %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            int w = tr.getWidth(coords) + 12;
            ctx.fill(x, y, x + w, y + 14, 0x8012121A);
            ctx.drawTextWithShadow(tr, coords, x + 6, y + 3, 0xFFD0D5E8);
        }
    }
}
