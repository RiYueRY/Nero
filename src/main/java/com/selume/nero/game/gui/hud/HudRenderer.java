package com.selume.nero.game.gui.hud;

import com.selume.nero.Nero;
import com.selume.nero.game.module.Category; // 补全导入
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import com.selume.nero.game.module.impl.client.HUD;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class HudRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static void render(DrawContext context) {
        ClickGuiModule guiMod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
        HUD hudMod = Nero.INSTANCE.moduleManager.getModule(HUD.class);
        
        if (guiMod == null || hudMod == null || !hudMod.isEnabled()) return;

        int accent = guiMod.getAccentColor();

        // 1. 绘制 Watermark
        if (hudMod.watermark.getValue()) {
            String title = "Nero §f1.21.1";
            context.drawTextWithShadow(mc.textRenderer, title, 4, 4, accent);
        }

        // 2. 绘制 ArrayList
        if (hudMod.arrayList.getValue()) {
            renderArrayList(context, accent);
        }
    }

    private static void renderArrayList(DrawContext context, int accent) {
        List<Module> activeModules = Nero.INSTANCE.moduleManager.getModules().stream()
                .filter(Module::isEnabled)
                .filter(m -> m.getCategory() != Category.CLIENT) // 现在可以正确识别了
                .sorted(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(m.getName())).reversed())
                .collect(Collectors.toList());

        int yOffset = 4;
        int screenWidth = mc.getWindow().getScaledWidth();

        for (Module m : activeModules) {
            String name = m.getName();
            int textWidth = mc.textRenderer.getWidth(name);
            int x = screenWidth - textWidth - 6;

            context.fill(x - 2, yOffset - 1, screenWidth, yOffset + mc.textRenderer.fontHeight + 1, 0x90000000);
            context.fill(screenWidth - 1, yOffset - 1, screenWidth, yOffset + mc.textRenderer.fontHeight + 1, accent);
            context.drawTextWithShadow(mc.textRenderer, name, x, yOffset, accent);

            yOffset += mc.textRenderer.fontHeight + 2;
        }
    }
}