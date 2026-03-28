package com.selume.nero.game.module.impl.client;

import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.setting.impl.BooleanSetting;
import com.selume.nero.game.setting.impl.ColorSetting;
import com.selume.nero.game.setting.impl.NumberSetting;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class ClickGuiModule extends Module {
    
    public final ColorSetting themeColor = new ColorSetting("Theme Color", new Color(0, 212, 255));
    public final NumberSetting alpha = new NumberSetting("UI Alpha", 180.0, 0.0, 255.0, 0);
    public final BooleanSetting gradient = new BooleanSetting("Gradient Header", false);

    public ClickGuiModule() {
        super("ClickGui", "Main settings for the Nero interface.", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);
        addSetting(themeColor);
        addSetting(alpha);
        addSetting(gradient);
        this.setEnabled(true);
    }

    public int getAccentColor() {
        return themeColor.getRGB() | 0xFF000000;
    }
}