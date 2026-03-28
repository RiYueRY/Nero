package com.selume.nero.game.gui.hud;

import com.selume.nero.Nero;
import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.*;
import com.selume.nero.manager.NotificationManager;
import com.selume.nero.util.render.RenderUtils;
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

        // 1. Watermark
        if (hudMod.watermark.getValue()) {
            context.drawTextWithShadow(mc.textRenderer, "Nero §f1.21.1", 4, 4, accent);
        }

        // 2. ArrayList
        if (hudMod.arrayList.getValue()) {
            renderArrayList(context, accent);
        }

        // 3. Notifications
        renderNotifications(context, guiMod);
    }

    private static void renderArrayList(DrawContext context, int accent) {
        List<Module> activeModules = Nero.INSTANCE.moduleManager.getModules().stream()
                .filter(Module::isEnabled)
                .filter(m -> m.getCategory() != Category.CLIENT)
                .sorted(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(m.getName())).reversed())
                .collect(Collectors.toList());

        int yOffset = 4;
        int sw = mc.getWindow().getScaledWidth();

        for (Module m : activeModules) {
            int tw = mc.textRenderer.getWidth(m.getName());
            context.fill(sw - tw - 6, yOffset - 1, sw, yOffset + 10, 0x90000000);
            context.fill(sw - 1, yOffset - 1, sw, yOffset + 10, accent);
            context.drawTextWithShadow(mc.textRenderer, m.getName(), sw - tw - 4, yOffset, accent);
            yOffset += 11;
        }
    }

    private static void renderNotifications(DrawContext context, ClickGuiModule guiMod) {
        Notification notifMod = Nero.INSTANCE.moduleManager.getModule(Notification.class);
        if (notifMod == null || !notifMod.isEnabled()) return;

        Nero.INSTANCE.notificationManager.update();
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        int y = sh - 40;

        for (NotificationManager.NotificationInstance n : Nero.INSTANCE.notificationManager.getNotifications()) {
            double anim = n.getAnimProgress();
            if (anim <= 0) continue;

            float xOffset = (float) ((1.0 - anim) * 180);
            int width = 140;
            int height = 28;
            float x = sw - width - 10 + xOffset;

            // HTML 风格阴影与圆角
            RenderUtils.drawShadow(context, x, y, width, height, 6, 30);
            RenderUtils.drawRoundedRect(context, x, y, width, height, 6, 0xE60F0F0F);

            int typeColor = (n.type == NotificationManager.Type.ENABLE) ? guiMod.getAccentColor() : 0xFFFF4444;
            RenderUtils.drawRoundedRect(context, x + 4, y + 6, 2, height - 12, 1, typeColor);

            context.drawText(mc.textRenderer, n.title, (int)x + 12, y + 5, 0xFFFFFFFF, false);
            context.drawText(mc.textRenderer, "§7" + n.message, (int)x + 12, y + 16, 0xFFaaaaaa, false);

            long elapsed = System.currentTimeMillis() - n.start;
            float progress = Math.max(0, 1.0f - (elapsed / (float) n.duration));
            RenderUtils.drawRoundedRect(context, x + 10, y + height - 3, (width - 20) * progress, 1, 0.5f, typeColor);

            y -= (height + 6) * anim;
        }
    }
}