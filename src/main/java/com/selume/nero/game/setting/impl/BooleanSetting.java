package com.selume.nero.game.setting.impl;

import com.selume.nero.game.setting.Setting;

/**
 * 布尔值设置 (开关)
 */
public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public void toggle() {
        this.value = !this.value;
    }
}