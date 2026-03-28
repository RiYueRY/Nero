package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.game.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class SettingComponent {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    protected final Setting<?> setting;
    protected int x, y, width, height = 12;

    public SettingComponent(Setting<?> setting) {
        this.setting = setting;
    }

    public abstract void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY);
    public abstract void mouseClicked(double mouseX, double mouseY, int button);
    
    // --- 核心修复：添加释放鼠标的方法定义 ---
    public void mouseReleased() {
    }

    public int getHeight() {
        return height;
    }
}