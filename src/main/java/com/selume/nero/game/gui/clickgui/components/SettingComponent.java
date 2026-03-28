package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.game.setting.Setting;
import net.minecraft.client.MinecraftClient; // 导入
import net.minecraft.client.gui.DrawContext;

public abstract class SettingComponent {
    // 在基类定义 mc，所有子类 (Slider, Checkbox, Picker) 都能直接用
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    
    protected final Setting<?> setting;
    protected int x, y, width, height = 12;

    public SettingComponent(Setting<?> setting) {
        this.setting = setting;
    }

    public abstract void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY);
    public abstract void mouseClicked(double mouseX, double mouseY, int button);
    
    public int getHeight() {
        return height;
    }
}