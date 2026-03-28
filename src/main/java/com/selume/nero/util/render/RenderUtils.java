package com.selume.nero.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import org.joml.Matrix4f;

public class RenderUtils {

    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        // 画中间的矩形
        context.fill((int)(x + radius), (int)y, (int)(x + width - radius), (int)(y + height), color);
        context.fill((int)x, (int)(y + radius), (int)(x + width), (int)(y + height - radius), color);

        // 画四个圆角
        drawArc(matrix, x + radius, y + radius, radius, r, g, b, a, 180);
        drawArc(matrix, x + width - radius, y + radius, radius, r, g, b, a, 270);
        drawArc(matrix, x + radius, y + height - radius, radius, r, g, b, a, 90);
        drawArc(matrix, x + width - radius, y + height - radius, radius, r, g, b, a, 0);

        RenderSystem.disableBlend();
    }

    private static void drawArc(Matrix4f matrix, float cx, float cy, float r, float red, float green, float blue, float alpha, int startAngle) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, cx, cy, 0).color(red, green, blue, alpha);
        for (int i = 0; i <= 10; i++) {
            double angle = Math.toRadians(startAngle + (i * 9));
            buffer.vertex(matrix, (float)(cx + Math.cos(angle) * r), (float)(cy + Math.sin(angle) * r), 0).color(red, green, blue, alpha);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void drawShadow(DrawContext context, float x, float y, float width, float height, float radius, int shadowAlpha) {
        for (int i = 1; i <= 3; i++) {
            drawRoundedRect(context, x - i, y - i, width + (i * 2), height + (i * 2), radius + i, (shadowAlpha / (i * 3) << 24));
        }
    }
}