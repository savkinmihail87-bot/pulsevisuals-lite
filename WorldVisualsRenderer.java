package com.example.pulsevisuals.render;

import com.example.pulsevisuals.PulseVisualsClient;
import com.example.pulsevisuals.config.VisualConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WorldVisualsRenderer implements WorldRenderEvents.AfterTranslucent {
    private static class Circle {
        final Vec3d pos;
        final long startMs;

        Circle(Vec3d pos) {
            this.pos = pos;
            this.startMs = System.currentTimeMillis();
        }
    }

    private static final List<Circle> CIRCLES = new ArrayList<>();
    private static boolean wasOnGround = true;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (PulseVisualsClient.CONFIG.jumpCircles && wasOnGround && !onGround && mc.player.getVelocity().y > 0.1) {
            CIRCLES.add(new Circle(mc.player.getPos()));
        }
        wasOnGround = onGround;

        long now = System.currentTimeMillis();
        Iterator<Circle> it = CIRCLES.iterator();
        while (it.hasNext()) {
            if (now - it.next().startMs > 900) it.remove();
        }
    }

    @Override
    public void afterTranslucent(WorldRenderContext context) {
        VisualConfig cfg = PulseVisualsClient.CONFIG;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        Vec3d cam = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        float r = ((cfg.accentColor >> 16) & 0xFF) / 255f;
        float g = ((cfg.accentColor >> 8) & 0xFF) / 255f;
        float b = (cfg.accentColor & 0xFF) / 255f;

        if (cfg.jumpCircles) {
            long now = System.currentTimeMillis();
            for (Circle c : CIRCLES) {
                float progress = (now - c.startMs) / 900f;
                float radius = 0.25f + progress * 1.4f;
                float alpha = (1f - progress) * 0.8f;
                drawRing(matrices, cam, c.pos.x, c.pos.y + 0.05, c.pos.z, radius, r, g, b, alpha);
            }
        }

        if (cfg.targetRing && mc.targetedEntity != null) {
            Entity target = mc.targetedEntity;
            double offset = Math.sin(System.currentTimeMillis() / 220.0) * 0.45 + 0.9;
            drawRing(matrices, cam, target.getX(), target.getY() + offset, target.getZ(),
                    target.getWidth() * 0.85f, r, g, b, 0.9f);
        }

        if (cfg.chinaHat && !mc.options.getPerspective().isFirstPerson()) {
            drawChinaHat(matrices, cam, mc.player.getX(), mc.player.getY() + mc.player.getHeight() + 0.08,
                    mc.player.getZ(), 0.58f, 0.28f, r, g, b, 0.45f);
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private void drawRing(MatrixStack matrices, Vec3d cam, double x, double y, double z,
                          float radius, float r, float g, float b, float a) {
        matrices.push();
        matrices.translate(x - cam.x, y - cam.y, z - cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        int segs = 40;
        for (int i = 0; i <= segs; i++) {
            double ang = (Math.PI * 2 * i) / segs;
            buf.vertex(mat, (float) (Math.cos(ang) * radius), 0, (float) (Math.sin(ang) * radius))
               .color(r, g, b, a);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private void drawChinaHat(MatrixStack matrices, Vec3d cam, double x, double y, double z,
                              float radius, float height, float r, float g, float b, float a) {
        matrices.push();
        matrices.translate(x - cam.x, y - cam.y, z - cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        buf.vertex(mat, 0, height, 0).color(r, g, b, a + 0.25f);
        int segs = 36;
        for (int i = 0; i <= segs; i++) {
            double ang = (Math.PI * 2 * i) / segs;
            buf.vertex(mat, (float) (Math.cos(ang) * radius), 0, (float) (Math.sin(ang) * radius))
               .color(r, g, b, a * 0.6f);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }
}
