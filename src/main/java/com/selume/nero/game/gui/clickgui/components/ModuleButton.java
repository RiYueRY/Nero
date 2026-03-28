package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.Nero;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import com.selume.nero.game.setting.Setting;
import com.selume.nero.game.setting.impl.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class ModuleButton {
    private final Module module;
    private final int height = 14; 
    private final List<SettingComponent> components = new ArrayList<>();
    private int lastRenderY;

    public ModuleButton(Module module) {
        this.module = module;
        for (Setting<?> s : module.getSettings()) {
            if (s instanceof NumberSetting) components.add(new NumberSlider((NumberSetting) s));
            if (s instanceof BooleanSetting) components.add(new Checkbox((BooleanSetting) s));
            if (s instanceof ColorSetting) components.add(new ColorPickerComponent((ColorSetting) s));
        }
        components.add(new KeybindComponent(module));
    }

    public void setLastRenderY(int y) { this.lastRenderY = y; }
    public int getLastRenderY() { return lastRenderY; }
    public Module getModule() { return module; }
    public List<SettingComponent> getComponents() { return components; }

    public void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        ClickGuiModule guiMod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
        int alpha = (guiMod != null) ? guiMod.alpha.getValue().intValue() : 200;
        int accent = (guiMod != null) ? guiMod.getAccentColor() : 0xFF00D4FF;

        // 1. 背景绘制 (开启时哑光主色，关闭时深色)
        int bgColor = module.isEnabled() ? (alpha << 24 | (accent & 0xFFFFFF)) : (alpha << 24 | 0x0F0F0F);
        context.fill(x, y, x + width, y + height, bgColor);

        // 2. 悬停反馈 (极其细微的提亮)
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + height) {
            context.fill(x, y, x + width, y + height, 0x15FFFFFF);
        }

        // 3. 文字 (白色/浅灰色)
        int textColor = module.isEnabled() ? 0xFFFFFFFF : 0xFF909090;
        context.drawText(MinecraftClient.getInstance().textRenderer, module.getName(), x + 5, y + 3, textColor, false);

        // 4. 展开设置 (Mio 风格垂直嵌套)
        if (module.expanded) {
            int currentY = y + height;
            for (SettingComponent sc : components) {
                sc.render(context, x, currentY, width, mouseX, mouseY);
                currentY += sc.getHeight();
            }
            // Alien 风格侧边引导线 (紧贴左侧边缘)
            context.fill(x, y + height, x + 1, currentY, accent);
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY >= lastRenderY && mouseY < lastRenderY + height) {
            if (button == 0) {
                module.toggle();
                if (module instanceof ClickGuiModule && !module.isEnabled()) MinecraftClient.getInstance().setScreen(null);
            } else if (button == 1) {
                module.expanded = !module.expanded;
            }
        } else if (module.expanded && mouseY >= lastRenderY + height) {
            components.forEach(sc -> sc.mouseClicked(mouseX, mouseY, button));
        }
    }

    public void mouseReleased() {
        components.forEach(sc -> {
            if (sc instanceof NumberSlider) ((NumberSlider) sc).mouseReleased();
            if (sc instanceof ColorPickerComponent) ((ColorPickerComponent) sc).mouseReleased();
        });
    }

    public int getHeight() { return height; }
    public int getTotalHeight() {
        int h = height;
        if (module.expanded) for (SettingComponent sc : components) h += sc.getHeight();
        return h;
    }
}