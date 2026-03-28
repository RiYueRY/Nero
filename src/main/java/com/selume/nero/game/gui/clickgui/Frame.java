package com.selume.nero.game.gui.clickgui;

import com.selume.nero.Nero;
import com.selume.nero.game.gui.clickgui.components.ModuleButton;
import com.selume.nero.game.module.Category;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class Frame {
    public Category category;
    public int x, y, width = 100, headerHeight = 17;
    private final List<ModuleButton> buttons = new ArrayList<>();
    
    private boolean dragging = false;
    private int dragX, dragY;
    public boolean collapsed = false;

    public Frame(Category category, int x, int y) {
        this.category = category;
        this.x = x; this.y = y;
        Nero.INSTANCE.moduleManager.getModulesByCategory(category).forEach(m -> buttons.add(new ModuleButton(m)));
    }

    public void render(DrawContext context, int mouseX, int mouseY) {
        if (dragging) {
            x = mouseX - dragX;
            y = mouseY - dragY;
        }

        ClickGuiModule guiMod = Nero.INSTANCE.moduleManager.getModule(ClickGuiModule.class);
        int themeColor = (guiMod != null) ? guiMod.getAccentColor() : 0xFF00D4FF;

        // 1. 计算内容总高度
        int contentHeight = 0;
        if (!collapsed) {
            for (ModuleButton b : buttons) {
                contentHeight += b.getTotalHeight();
            }
        }

        // 2. 绘制整体外边框 (Future 风格的 1px 锐利边框)
        // 边框包裹 标题栏 + 内容区
        context.fill(x - 1, y - 1, x + width + 1, y + headerHeight + contentHeight, 0xFF222222);

        // 3. 绘制标题栏 (纯黑背景 + 底部高亮线)
        context.fill(x, y, x + width, y + headerHeight, 0xFF050505);
        context.fill(x, y + headerHeight - 1, x + width, y + headerHeight, themeColor);
        
        String headText = "[" + (collapsed ? "+" : "-") + "] " + category.getName();
        context.drawText(MinecraftClient.getInstance().textRenderer, headText, x + 4, y + 5, 0xFFFFFFFF, false);

        // 4. 渲染模块 (无缝排列)
        if (!collapsed) {
            int currentY = y + headerHeight;
            for (int i = 0; i < buttons.size(); i++) {
                ModuleButton button = buttons.get(i);
                button.setLastRenderY(currentY);
                button.render(context, x, currentY, width, mouseX, mouseY);
                currentY += button.getTotalHeight();

                // 模块间的极细分割线
                if (i < buttons.size() - 1) {
                    context.fill(x, currentY - 1, x + width, currentY, 0xFF151515);
                }
            }
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + headerHeight) {
            if (button == 0) {
                dragging = true;
                dragX = (int) (mouseX - x);
                dragY = (int) (mouseY - y);
            } else if (button == 1) {
                collapsed = !collapsed;
            }
            return true;
        }

        if (!collapsed && mouseX >= x && mouseX <= x + width) {
            int currentY = y + headerHeight;
            for (ModuleButton mb : buttons) {
                if (mouseY >= currentY && mouseY < currentY + mb.getTotalHeight()) {
                    mb.mouseClicked(mouseX, mouseY, button);
                    return true;
                }
                currentY += mb.getTotalHeight();
            }
        }
        return false;
    }

    public void mouseReleased() {
        this.dragging = false;
        buttons.forEach(ModuleButton::mouseReleased);
    }

    public List<ModuleButton> getButtons() { return buttons; }
}