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

        int color = module.isEnabled() ? (alpha << 24 | (accent & 0xFFFFFF)) : (alpha << 24 | 0x121212);
        context.fill(x, y, x + width, y + height, color);

        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + height) {
            context.fill(x, y, x + width, y + height, 0x25FFFFFF);
        }

        int textColor = module.isEnabled() ? 0xFFFFFFFF : 0xFFBBBBBB;
        context.drawText(MinecraftClient.getInstance().textRenderer, module.getName(), x + 5, y + 3, textColor, false);

        if (module.expanded) {
            int currentY = y + height;
            for (SettingComponent sc : components) {
                sc.render(context, x, currentY, width, mouseX, mouseY);
                currentY += sc.getHeight();
            }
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
        // 现在基类有了这个方法，forEach 调用将不再报错
        for (SettingComponent sc : components) {
            sc.mouseReleased();
        }
    }

    public int getHeight() { return height; }
    public int getTotalHeight() {
        int h = height;
        if (module.expanded) for (SettingComponent sc : components) h += sc.getHeight();
        return h;
    }
}