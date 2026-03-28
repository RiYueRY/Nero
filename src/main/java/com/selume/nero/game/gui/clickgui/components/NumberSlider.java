package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.Nero;
import com.selume.nero.game.setting.impl.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class NumberSlider extends SettingComponent {
    private final NumberSetting numSetting;
    private boolean dragging = false;
    
    // 输入模式逻辑
    public boolean typing = false;
    private String inputBuffer = "";

    public NumberSlider(NumberSetting setting) {
        super(setting);
        this.numSetting = setting;
    }

    @Override
    public void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        this.x = x; this.y = y; this.width = width;
        
        // 背景
        context.fill(x, y, x + width, y + height, 0x99050505);

        if (typing) {
            // 输入模式：高亮边框和光标显示
            context.fill(x, y, x + width, y + height, 0x44FFFFFF);
            String display = inputBuffer + "_";
            context.drawText(mc.textRenderer, numSetting.getName() + ": " + display, x + 10, y + 2, 0xFF00D4FF, false);
        } else {
            // 拖拽逻辑
            if (dragging) {
                double diff = Math.min(width, Math.max(0, mouseX - x));
                double newValue = numSetting.getMin() + (diff / width) * (numSetting.getMax() - numSetting.getMin());
                numSetting.setValue(newValue);
            }
            
            // 绘制滑动条进度
            double renderWidth = width * (numSetting.getValue() - numSetting.getMin()) / (numSetting.getMax() - numSetting.getMin());
            context.fill(x, y, (int)(x + renderWidth), y + height, 0x7700D4FF);
            
            // 绘制文字
            context.drawText(mc.textRenderer, numSetting.getName() + ": " + numSetting.getPrecisionValue(), x + 10, y + 2, 0xFFFFFFFF, false);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            if (button == 0) { // 左键拖动
                dragging = true;
                typing = false;
            } else if (button == 1) { // 右键输入
                typing = true;
                dragging = false;
                inputBuffer = ""; // 清空并准备输入
            }
        } else {
            if (typing) applyInput();
            typing = false;
        }
    }

    // 由 NeroClickGui 转发字符输入
    public void onCharTyped(char codePoint) {
        if (typing && (Character.isDigit(codePoint) || codePoint == '.' || codePoint == '-')) {
            inputBuffer += codePoint;
        }
    }

    // 由 NeroClickGui 转发功能按键
    public void onKeyPressed(int key) {
        if (typing) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !inputBuffer.isEmpty()) {
                inputBuffer = inputBuffer.substring(0, inputBuffer.length() - 1);
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                applyInput();
                typing = false;
            } else if (key == GLFW.GLFW_KEY_ESCAPE) {
                typing = false;
            }
        }
    }

    private void applyInput() {
        try {
            double val = Double.parseDouble(inputBuffer);
            numSetting.setValue(Math.min(numSetting.getMax(), Math.max(numSetting.getMin(), val)));
            Nero.INSTANCE.configManager.save();
        } catch (Exception ignored) {}
    }

    @Override
    public void mouseReleased() { dragging = false; }
}