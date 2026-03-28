package com.selume.nero.game.gui.clickgui;

import com.selume.nero.Nero;
import com.selume.nero.game.gui.clickgui.components.*;
import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class NeroClickGui extends Screen {
    private final List<Frame> frames = new ArrayList<>();
    private long openTime;

    public NeroClickGui() {
        super(Text.literal("Nero ClickGUI"));
        int xOffset = 10;
        for (Category category : Category.values()) {
            frames.add(new Frame(category, xOffset, 10));
            xOffset += 110;
        }
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();
        ClickGuiModule mod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
        if (mod != null) mod.setEnabled(true);
    }

    @Override
    public void removed() {
        ClickGuiModule mod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
        if (mod != null) mod.setEnabled(false);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        for (Frame f : frames) {
            for (ModuleButton mb : f.getButtons()) {
                if (mb.getModule().expanded) {
                    for (SettingComponent sc : mb.getComponents()) {
                        if (sc instanceof NumberSlider && ((NumberSlider) sc).typing) {
                            ((NumberSlider) sc).onCharTyped(codePoint);
                            return true;
                        }
                    }
                }
            }
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // 1. 处理数值输入劫持
        for (Frame f : frames) {
            for (ModuleButton mb : f.getButtons()) {
                if (mb.getModule().expanded) {
                    for (SettingComponent sc : mb.getComponents()) {
                        if (sc instanceof NumberSlider && ((NumberSlider) sc).typing) {
                            ((NumberSlider) sc).onKeyPressed(keyCode);
                            return true;
                        }
                    }
                }
            }
        }

        // 2. 处理按键绑定劫持
        for (Module m : Nero.INSTANCE.moduleManager.getModules()) {
            if (m.binding) {
                if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) m.setKey(-1);
                else m.setKey(keyCode);
                m.binding = false;
                Nero.INSTANCE.configManager.save();
                return true;
            }
        }

        // 3. 关闭逻辑 (时间锁保护)
        if (System.currentTimeMillis() - openTime > 200) {
            ClickGuiModule guiMod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || (guiMod != null && keyCode == guiMod.getKey())) {
                this.close();
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x44000000);
        for (Frame frame : frames) frame.render(context, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = frames.size() - 1; i >= 0; i--) {
            if (frames.get(i).mouseClicked(mouseX, mouseY, button)) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        frames.forEach(Frame::mouseReleased);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}