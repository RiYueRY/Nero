package com.selume.nero.util.render;

import java.awt.Color;

public class ColorUtil {
    // Vape V4 核心颜色
    public static final int VAPE_CYAN = 0xFF00D4FF;
    public static final int VAPE_DARK = 0xFF0B0B0B;
    public static final int VAPE_BLACK = 0xFF080808;
    public static final int TEXT_DIM = 0xFF707070;

    /**
     * 获取带有透明度的颜色
     * @param hex 颜色代码
     * @param alpha 0-255
     */
    public static int getColorWithAlpha(int hex, int alpha) {
        return (alpha << 24) | (hex & 0x00FFFFFF);
    }
}