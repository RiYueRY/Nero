package com.selume.nero.game.setting;

import java.util.function.Supplier;

public abstract class Setting<T> {
    private final String name;
    protected T value;
    private Supplier<Boolean> visible = () -> true;

    public Setting(String name, T defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    public String getName() { return name; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }

    public boolean isVisible() { return visible.get(); }
    public void setVisible(Supplier<Boolean> visible) { this.visible = visible; }
}