package com.selume.nero.game.setting.impl;

import com.selume.nero.game.setting.Setting;
import java.awt.Color;

public class ColorSetting extends Setting<Integer> {
    private float hue, saturation, brightness, alpha;
    private boolean rainbow = false;
    private float rainbowSpeed = 5.0f;

    public ColorSetting(String name, Color defaultColor) {
        super(name, defaultColor.getRGB());
        float[] hsb = Color.RGBtoHSB(defaultColor.getRed(), defaultColor.getGreen(), defaultColor.getBlue(), null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        this.alpha = defaultColor.getAlpha() / 255f;
    }

    public int getRGB() {
        if (rainbow) {
            // 彩虹算法：根据系统时间动态计算色相
            float h = (System.currentTimeMillis() % (int)(10000 / rainbowSpeed)) / (10000 / rainbowSpeed);
            return Color.HSBtoRGB(h, 0.8f, 1.0f);
        }
        int rgb = Color.HSBtoRGB(hue, saturation, brightness);
        int a = (int) (alpha * 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    // Alien 调色盘交互接口
    public float getHue() { return hue; }
    public void setHue(float h) { this.hue = h; }
    public float getSaturation() { return saturation; }
    public void setSaturation(float s) { this.saturation = s; }
    public float getBrightness() { return brightness; }
    public void setBrightness(float b) { this.brightness = b; }
    public float getAlpha() { return alpha; }
    public void setAlpha(float a) { this.alpha = a; }
    public boolean isRainbow() { return rainbow; }
    public void setRainbow(boolean rainbow) { this.rainbow = rainbow; }
    public void setRainbowSpeed(float speed) { this.rainbowSpeed = speed; }
}