package com.selume.nero.game.setting.impl;

import com.selume.nero.game.setting.Setting;

/**
 * 数值设置项
 */
public class NumberSetting extends Setting<Double> {
    private final double min, max;
    private final int precision;

    public NumberSetting(String name, double defaultValue, double min, double max, int precision) {
        super(name, defaultValue);
        this.min = min;
        this.max = max;
        this.precision = precision;
    }

    public double getMin() { return min; }
    public double getMax() { return max; }

    public double getPrecisionValue() {
        double p = Math.pow(10, precision);
        return Math.round(value * p) / p;
    }
}