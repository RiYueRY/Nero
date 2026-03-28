package com.selume.nero.game.gui.clickgui.components;

import com.selume.nero.Nero;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import com.selume.nero.game.setting.impl.BooleanSetting;
import net.minecraft.client.gui.DrawContext;

public class Checkbox extends SettingComponent {
    private final BooleanSetting boolSetting;

    public Checkbox(BooleanSetting setting) {
        super(setting);
        this.boolSetting = setting;
    }

    @Override
    public void render(DrawContext context, int x, int y, int width, int mouseX, int mouseY) {
        this.x = x; this.y = y; this.width = width;

        ClickGuiModule guiMod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
        int accent = guiMod.getAccentColor();
        int alpha = guiMod.alpha.getValue().intValue();

        // 哑光背景：开启时色值稍深，形成层级感
        int bgColor = boolSetting.getValue() ? ((alpha / 2) << 24 | (accent & 0xFFFFFF)) : 0x00000000;
        
        // 设置项背景稍深于模块
        context.fill(x, y, x + width, y + height, 0xAA080808);
        if (boolSetting.getValue()) {
            context.fill(x, y, x + width, y + height, bgColor);
        }

        int textColor = boolSetting.getValue() ? 0xFFFFFFFF : 0xFF707070;
        context.drawText(mc.textRenderer, boolSetting.getName(), x + 10, y + 2, textColor, false);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height && button == 0) {
            boolSetting.setValue(!boolSetting.getValue());
        }
    }
}