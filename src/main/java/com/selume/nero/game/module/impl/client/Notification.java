package com.selume.nero.game.module.impl.client;

import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.setting.impl.BooleanSetting;
import com.selume.nero.game.setting.impl.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class Notification extends Module {
    
    public final BooleanSetting moduleToggle = new BooleanSetting("Module Toggle", true);
    public final NumberSetting stayTime = new NumberSetting("Stay Time", 2.5, 1.0, 5.0, 1);

    public Notification() {
        super("Notification", "Shows fancy rounded notifications.", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(moduleToggle);
        addSetting(stayTime);
        this.setEnabled(true);
    }
}