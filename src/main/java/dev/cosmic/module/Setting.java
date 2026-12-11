package dev.cosmic.module;

public class Setting {
    public final String name;
    public final boolean isBool;
    public double value, min, max, step;
    public Runnable onChange;

    public Setting(String name, boolean on) { this.name = name; this.isBool = true; this.value = on ? 1 : 0; }
    public Setting(String name, double v, double min, double max, double step) {
        this.name = name; this.isBool = false; this.value = v; this.min = min; this.max = max; this.step = step;
    }
    public boolean on() { return value != 0; }
    public int i() { return (int) value; }
    public void adjust(int dir) {
        if (isBool) value = on() ? 0 : 1;
        else value = Math.max(min, Math.min(max, Math.round((value + dir * step) * 1000.0) / 1000.0));
        if (onChange != null) onChange.run();
    }
    public String display() { return isBool ? (on() ? "ON" : "OFF") : (step >= 1 ? String.valueOf(i()) : String.valueOf(value)); }
}
