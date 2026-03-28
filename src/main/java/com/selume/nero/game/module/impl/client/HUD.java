package com.selume.nero.game.module.impl.client;

import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.setting.impl.BooleanSetting;
import com.selume.nero.game.setting.impl.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class HUD extends Module {
    
    // HUD 专属设置
    public final BooleanSetting watermark = new BooleanSetting("Watermark", true);
    public final BooleanSetting arrayList = new BooleanSetting("Active Modules", true);
    public final BooleanSetting tooltips = new BooleanSetting("Description", true);
    
    // 渲染精调
    public final NumberSetting rainbowSpeed = new NumberSetting("Rainbow Speed", 5.0, 1.0, 20.0, 1);

    public HUD() {
        super("HUD", "Displays information on your screen.", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(watermark);
        addSetting(arrayList);
        addSetting(tooltips);
        addSetting(rainbowSpeed);
        // 默认开启 HUD
        this.setEnabled(true);
    }
}