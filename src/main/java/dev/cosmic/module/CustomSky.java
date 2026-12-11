package dev.cosmic.module;

public class CustomSky extends Module {
    public static CustomSky I;
    public final Setting r = num("Red", 120, 0, 255, 5);
    public final Setting g = num("Green", 40, 0, 255, 5);
    public final Setting b = num("Blue", 220, 0, 255, 5);
    private final Setting forceTime = bool("Force time", true);
    private final Setting time = num("Time", 18000, 0, 24000, 1000);

    public CustomSky() { super("CustomSky", "Visual", "Custom sky colour and time of day"); I = this; }
    public static boolean active() { return I != null && I.enabled; }
    public int rgb() { return (r.i() << 16) | (g.i() << 8) | b.i(); }

    @Override public void onTick() {
if (forceTime.on()) mc.world.setTime(mc.world.getTime(), (long) time.value, false);    }
}
