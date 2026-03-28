package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.game.module.Module;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class KeybindComponent extends SettingComponent {
    private final Module module;

    public KeybindComponent(Module module) {
        super(null);
        this.module = module;
    }

    @Override
    public void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        this.x = x; this.y = y; this.width = width;
        context.fill(x, y, x + width, y + height, 0x99050505);

        String keyName = module.binding ? "..." : (module.getKey() <= 0 ? "NONE" : GLFW.glfwGetKeyName(module.getKey(), 0));
        if (keyName == null && !module.binding) {
            int k = module.getKey();
            if (k == GLFW.GLFW_KEY_RIGHT_SHIFT) keyName = "RSHIFT";
            else if (k == GLFW.GLFW_KEY_LEFT_SHIFT) keyName = "LSHIFT";
            else if (k == GLFW.GLFW_KEY_SPACE) keyName = "SPACE";
            else keyName = "KEY " + k;
        }

        int color = module.binding ? 0xFF00D4FF : 0xFF888888;
        context.drawText(mc.textRenderer, "Keybind: " + (keyName != null ? keyName.toUpperCase() : "NONE"), x + 10, y + 2, color, false);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height && button == 0) {
            module.binding = !module.binding;
        }
    }
}