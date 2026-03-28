package com.selume.nero.core.mixin;

import com.selume.nero.Nero;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MixinMinecraftClient {

    // 将这里的 END 改为 TAIL
    @Inject(method = "tick", at = @At("TAIL"))
    private void onTick(CallbackInfo ci) {
        // 只有当玩家在世界中时才执行模块逻辑
        if (MinecraftClient.getInstance().player != null) {
            if (Nero.INSTANCE.moduleManager != null) {
                Nero.INSTANCE.moduleManager.onTick();
            }
        }
    }
}