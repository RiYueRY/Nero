package com.selume.nero.game.module.impl.render;

import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import org.lwjgl.glfw.GLFW; // 确保导入了这个类

public class FullBright extends Module {
    public FullBright() {
        // 修复：将 GLFW_KEY_NONE 修改为 GLFW_KEY_UNKNOWN
        super("FullBright", "Brightens the world", Category.RENDER, GLFW.GLFW_KEY_F);
    }

    @Override
    public void onEnable() {
        // 开启逻辑
    }

    @Override
    public void onDisable() {
        // 关闭逻辑
    }
}