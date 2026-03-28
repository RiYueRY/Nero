package com.selume.nero;

import com.selume.nero.core.config.ConfigManager;
import com.selume.nero.game.gui.clickgui.NeroClickGui;
import com.selume.nero.manager.ModuleManager;
import com.selume.nero.manager.NotificationManager;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Nero implements ModInitializer {
    public static final String MOD_ID = "nero";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static Nero INSTANCE;

    public final MinecraftClient mc = MinecraftClient.getInstance();
    public ModuleManager moduleManager;
    public ConfigManager configManager;
    public NeroClickGui clickGui;
    public NotificationManager notificationManager;

    @Override
    public void onInitialize() {
        INSTANCE = this;
        LOGGER.info("Nero Initializing...");

        // 1. 注册所有模块
        moduleManager = new ModuleManager();

        // 2. 加载配置文件 (确保在 GUI 创建前填充好数据)
        configManager = new ConfigManager();
        configManager.load();

        // 初始化通知管理器
        notificationManager = new NotificationManager();

        LOGGER.info("Nero Initialized Successfully.");
    }

    public void openGui() {
        MinecraftClient mc = MinecraftClient.getInstance();
        // 懒加载：确保渲染线程安全
        mc.execute(() -> {
            if (this.clickGui == null) {
                this.clickGui = new NeroClickGui();
            }
            if (mc.currentScreen == null) {
                mc.setScreen(this.clickGui);
            }
        });
    }
}