package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.game.setting.impl.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;

public class ColorPickerComponent extends SettingComponent {
    private final ColorSetting colorSetting;
    private boolean expanded = false;
    private boolean draggingHue = false, draggingSB = false, draggingSpeed = false;

    public ColorPickerComponent(ColorSetting setting) {
        super(setting);
        this.colorSetting = setting;
        this.height = 14;
    }

    @Override
    public void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        this.x = x; this.y = y; this.width = width;
        context.fill(x, y, x + width, y + height, 0x99050505);
        context.drawText(mc.textRenderer, colorSetting.getName(), x + 10, y + 3, 0xFFBBBBBB, false);
        context.fill(x + width - 12, y + 3, x + width - 4, y + 11, colorSetting.getValue() | 0xFF000000);

        if (expanded) {
            int pY = y + height + 2, pW = width - 20, pH = 45;
            int baseColor = Color.HSBtoRGB(colorSetting.getHue(), 1f, 1f) | 0xFF000000;
            context.fill(x + 10, pY, x + 10 + pW, pY + pH, baseColor);
            context.fillGradient(x + 10, pY, x + 10 + pW, pY + pH, 0xFFFFFFFF, 0x00FFFFFF);
            context.fillGradient(x + 10, pY, x + 10 + pW, pY + pH, 0x00000000, 0xFF000000);

            int hY = pY + pH + 4;
            for (int i = 0; i < pW; i++) {
                context.fill(x + 10 + i, hY, x + 11 + i, hY + 4, Color.HSBtoRGB(i / (float)pW, 1f, 1f) | 0xFF000000);
            }

            int rY = hY + 8;
            int rainbowColor = colorSetting.isRainbow() ? 0xFF00D4FF : 0xFF888888;
            context.drawText(mc.textRenderer, "Rainbow", x + 10, rY, rainbowColor, false);

            if (colorSetting.isRainbow()) {
                int sY = rY + 10;
                context.fill(x + 10, sY, x + 10 + pW, sY + 4, 0xFF202020);
                float speedPercent = (colorSetting.getRainbowSpeed() - 1f) / 19f;
                context.fill(x + 10, sY, x + 10 + (int)(speedPercent * pW), sY + 4, 0xFF00D4FF);
                context.drawText(mc.textRenderer, "Speed: " + String.format("%.1f", colorSetting.getRainbowSpeed()), x + 10, sY + 6, 0xFF707070, false);
                if (draggingSpeed) colorSetting.setRainbowSpeed(1f + Math.min(1f, Math.max(0f, (float)(mouseX - (x + 10)) / pW)) * 19f);
            }

            if (draggingSB) {
                colorSetting.setSaturation(Math.min(1f, Math.max(0f, (float)(mouseX - (x + 10)) / pW)));
                colorSetting.setBrightness(1f - Math.min(1f, Math.max(0f, (float)(mouseY - pY)) / pH));
                colorSetting.setRainbow(false);
            }
            if (draggingHue) {
                colorSetting.setHue(Math.min(1f, Math.max(0f, (float)(mouseX - (x + 10)) / pW)));
                colorSetting.setRainbow(false);
            }

            int cursorX = x + 10 + (int)(colorSetting.getSaturation() * pW);
            int cursorY = pY + (int)((1f - colorSetting.getBrightness()) * pH);
            context.fill(cursorX - 1, cursorY - 1, cursorX + 1, cursorY + 1, 0xFFFFFFFF);
            int hCursorX = x + 10 + (int)(colorSetting.getHue() * pW);
            context.fill(hCursorX, hY - 1, hCursorX + 1, hY + 5, 0xFFFFFFFF);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + height) {
            if (button == 1) expanded = !expanded;
        } else if (expanded) {
            int pY = y + height + 2, pW = width - 20, pH = 45;
            int hY = pY + pH + 4, rY = hY + 8, sY = rY + 10;
            if (mouseX >= x + 10 && mouseX <= x + 10 + pW) {
                if (mouseY >= pY && mouseY <= pY + pH) draggingSB = true;
                else if (mouseY >= hY && mouseY <= hY + 4) draggingHue = true;
                else if (mouseY >= rY && mouseY <= rY + 10) colorSetting.setRainbow(!colorSetting.isRainbow());
                else if (colorSetting.isRainbow() && mouseY >= sY && mouseY <= sY + 4) draggingSpeed = true;
            }
        }
    }

    @Override
    public void mouseReleased() { 
        draggingHue = false; draggingSB = false; draggingSpeed = false; 
    }

    @Override
    public int getHeight() {
        if (!expanded) return height;
        return colorSetting.isRainbow() ? 100 : 82;
    }
}