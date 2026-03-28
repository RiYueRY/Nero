package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.game.setting.impl.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;

public class ColorPickerComponent extends SettingComponent {
    private final ColorSetting colorSetting;
    private boolean expanded = false;
    private boolean draggingHue = false;
    private boolean draggingSB = false;

    public ColorPickerComponent(ColorSetting setting) {
        super(setting);
        this.colorSetting = setting;
        this.height = 14;
    }

    @Override
    public void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        this.x = x; this.y = y; this.width = width;
        
        // 1. 基础条目
        context.fill(x, y, x + width, y + height, 0x99050505);
        context.drawText(mc.textRenderer, colorSetting.getName(), x + 10, y + 3, 0xFFBBBBBB, false);
        
        // 右侧颜色预览
        int previewBoxX = x + width - 12;
        context.fill(previewBoxX, y + 3, previewBoxX + 8, y + 11, colorSetting.getRGB() | 0xFF000000);

        if (expanded) {
            int pickerY = y + height + 2;
            int pWidth = width - 20;   // 调色盘宽度
            int pHeight = 45;          // --- 关键修改：高度改小，做成矩形 ---

            // 2. 绘制 SB (饱和度/亮度) 矩形选区
            int baseColor = Color.HSBtoRGB(colorSetting.getHue(), 1f, 1f) | 0xFF000000;
            context.fill(x + 10, pickerY, x + 10 + pWidth, pickerY + pHeight, baseColor);
            context.fillGradient(x + 10, pickerY, x + 10 + pWidth, pickerY + pHeight, 0xFFFFFFFF, 0x00FFFFFF);
            context.fillGradient(x + 10, pickerY, x + 10 + pWidth, pickerY + pHeight, 0x00000000, 0xFF000000);

            // 3. 绘制 Hue (色相) 条
            int hueY = pickerY + pHeight + 5;
            for (int i = 0; i < pWidth; i++) {
                float h = i / (float) pWidth;
                context.fill(x + 10 + i, hueY, x + 11 + i, hueY + 6, Color.HSBtoRGB(h, 1f, 1f) | 0xFF000000);
            }

            // 4. 绘制 Rainbow 开关 (Alien 风格：简单的文字开关)
            int rainbowY = hueY + 12;
            int rainbowColor = colorSetting.isRainbow() ? 0xFF00D4FF : 0xFF888888;
            context.drawText(mc.textRenderer, "Rainbow", x + 10, rainbowY, rainbowColor, false);

            // 5. 处理拖拽逻辑
            if (draggingSB) {
                float s = Math.min(1f, Math.max(0f, (float)(mouseX - (x + 10)) / pWidth));
                float b = 1f - Math.min(1f, Math.max(0f, (float)(mouseY - pickerY)) / pHeight);
                colorSetting.setSaturation(s);
                colorSetting.setBrightness(b);
                colorSetting.setRainbow(false); // 手动选色时关闭彩虹
            }
            if (draggingHue) {
                float h = Math.min(1f, Math.max(0f, (float)(mouseX - (x + 10)) / pWidth));
                colorSetting.setHue(h);
                colorSetting.setRainbow(false);
            }

            // 6. 绘制游标
            int cursorX = x + 10 + (int)(colorSetting.getSaturation() * pWidth);
            int cursorY = pickerY + (int)((1f - colorSetting.getBrightness()) * pHeight);
            context.fill(cursorX - 1, cursorY - 1, cursorX + 1, cursorY + 1, 0xFFFFFFFF); // SB点
            
            int hCursorX = x + 10 + (int)(colorSetting.getHue() * pWidth);
            context.fill(hCursorX, hueY - 1, hCursorX + 1, hueY + 7, 0xFFFFFFFF); // Hue线
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + height) {
            if (button == 1) expanded = !expanded; // 右键展开
        } else if (expanded) {
            int pickerY = y + height + 2;
            int pWidth = width - 20;
            int pHeight = 45;
            int hueY = pickerY + pHeight + 5;
            int rainbowY = hueY + 12;

            // 点击 SB 区
            if (mouseX >= x + 10 && mouseX <= x + 10 + pWidth && mouseY >= pickerY && mouseY <= pickerY + pHeight) {
                draggingSB = true;
            }
            // 点击 Hue 条
            if (mouseX >= x + 10 && mouseX <= x + 10 + pWidth && mouseY >= hueY && mouseY <= hueY + 6) {
                draggingHue = true;
            }
            // 点击 Rainbow 文字开关
            if (mouseX >= x + 10 && mouseX <= x + 50 && mouseY >= rainbowY && mouseY <= rainbowY + 10) {
                colorSetting.setRainbow(!colorSetting.isRainbow());
            }
        }
    }

    public void mouseReleased() {
        draggingHue = false;
        draggingSB = false;
    }

    @Override
    public int getHeight() {
        // 总高度 = 标题(14) + 间隙(2) + SB矩形(45) + 间隙(5) + Hue条(6) + 间隙(5) + Rainbow文字(10)
        return expanded ? 87 : height;
    }
}