package com.selume.nero.core.mixin;

import com.selume.nero.Nero;
import com.selume.nero.game.module.Module;
import com.selume.nero.game.module.impl.client.ClickGuiModule;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class MixinKeyboard {
    
    @Inject(method = "onKey", at = @At("HEAD"))
    private void onKey(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
        if (action == 1 && key != GLFW.GLFW_KEY_UNKNOWN) { // 按下动作
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.currentScreen != null) return; // 已经有界面时不处理

            if (Nero.INSTANCE != null && Nero.INSTANCE.moduleManager != null) {
                for (Module module : Nero.INSTANCE.moduleManager.getModules()) {
                    if (module.getKey() == key) {
                        // 特殊处理：如果是 ClickGui 模块绑定的按键
                        if (module instanceof ClickGuiModule) {
                            Nero.INSTANCE.openGui();
                            return;
                        }
                        // 普通模块
                        module.toggle();
                    }
                }
            }
        }
    }
}