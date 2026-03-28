package com.selume.nero.core.mixin;

import com.selume.nero.Nero;
import com.selume.nero.game.module.impl.render.FullBright;

import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public class MixinLightmapTextureManager {

    /**
     * 注入亮度获取方法
     * 如果 FullBright 开启，则强制返回最大亮度值 (15.0f)
     */
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void onGetBrightness(CallbackInfoReturnable<Float> cir) {
        if (Nero.INSTANCE.moduleManager.getModule(FullBright.class).isEnabled()) {
            cir.setReturnValue(15.0f);
        }
    }
}