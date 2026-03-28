package com.selume.nero.core.mixin;

import com.selume.nero.Nero;
import com.selume.nero.game.gui.hud.HudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        
        // --- 强力兼容逻辑 ---
        // 1. 如果 mc 环境还没准备好，不渲染
        if (mc == null || mc.options == null) return;

        // 2. 这里的 check 如果报错，你可以直接改为 if (true) 暂时跳过 F3 判定
        // 在 1.21.1 中，最稳妥的逻辑是直接渲染，我们的 HUD 即使盖住 F3 也没关系
        boolean isF3Open = mc.getDebugHud().shouldShowDebugHud();
        
        if (!isF3Open) {
            HudRenderer.render(context);
        }
    }
}