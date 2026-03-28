package com.selume.nero.manager;

import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import com.selume.nero.game.module.impl.client.HUD;
import com.selume.nero.game.module.impl.render.FullBright;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // --- 1. 注册客户端基础模块 ---
        add(new ClickGuiModule());
        add(new HUD()); // 必须注册，否则 HUD 不显示

        // --- 2. 注册功能模块 ---
        add(new FullBright());
        
        // 以后新的功能在这里添加，例如：
        // add(new Sprint());
        // add(new Velocity());
    }

    private void add(Module m) {
        modules.add(m);
    }

    public List<Module> getModules() {
        return modules;
    }

    /**
     * 获取指定分类下的模块，用于 ClickGUI 窗口渲染
     */
    public List<Module> getModulesByCategory(Category c) {
        return modules.stream()
                .filter(m -> m.getCategory() == c)
                .collect(Collectors.toList());
    }

    /**
     * 根据类名获取模块实例 (用于 Mixin 和 HUD 调用)
     */
    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        return (T) modules.stream()
                .filter(m -> m.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    /**
     * 驱动所有开启模块的 tick 逻辑
     */
    public void onTick() {
        modules.stream()
                .filter(Module::isEnabled)
                .forEach(Module::onTick);
    }
}