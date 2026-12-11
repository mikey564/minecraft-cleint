package dev.cosmic.module;

import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;

public class Freelook extends Module {
    public static Freelook I;
    public static float yaw, pitch;
    private Perspective old;

    public Freelook() { super("Freelook", "Camera", "Look around without turning your player"); I = this; }
    public static boolean active() { return I != null && I.enabled; }

    @Override protected void onEnable() {
        if (mc.player == null) { enabled = false; return; }
        yaw = mc.player.getYaw(); pitch = mc.player.getPitch();
        old = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    }
    @Override protected void onDisable() { if (old != null) mc.options.setPerspective(old); }

    public static void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }
}
