package dev.cosmic.module;

import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class Freecam extends Module {
    public static Freecam I;
    public static double x, y, z;
    public static float yaw, pitch;
    private final Setting speed = num("Speed", 1.0, 0.1, 5, 0.1);
    private final Setting mining = bool("Mining", true);
    private final Setting reach = num("Mine reach", 5, 2, 8, 0.5);
    private boolean breaking;

    public Freecam() { super("Freecam", "Camera", "Detached camera; optional mining from the camera"); I = this; persist = false; }
    public static boolean active() { return I != null && I.enabled; }
    public static boolean blocksVanillaAttack() { return active() && I.mining.on(); }

    @Override protected void onEnable() {
        if (mc.player == null) { enabled = false; return; }
        x = mc.player.getX(); y = mc.player.getEyeY(); z = mc.player.getZ();
        yaw = mc.player.getYaw(); pitch = mc.player.getPitch();
    }
    @Override protected void onDisable() { if (breaking && mc.interactionManager != null) mc.interactionManager.cancelBlockBreaking(); breaking = false; }

    public static void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    @Override public void onTick() {
        double s = speed.value * 0.5;
        double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
        double fx = -Math.sin(yr) * Math.cos(pr), fy = -Math.sin(pr), fz = Math.cos(yr) * Math.cos(pr);
        double rx = -Math.cos(yr), rz = -Math.sin(yr);
        var o = mc.options;
        double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double r = (o.rightKey.isPressed() ? 1 : 0) - (o.leftKey.isPressed() ? 1 : 0);
        double u = (o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0);
        x += (fx * f + rx * r) * s; y += (fy * f + u) * s; z += (fz * f + rz * r) * s;

        if (!mining.on() || mc.currentScreen != null) return;
        if (o.attackKey.isPressed()) {
            Vec3d start = new Vec3d(x, y, z), end = start.add(fx * reach.value, fy * reach.value, fz * reach.value);
            BlockHitResult hit = mc.world.raycast(new RaycastContext(start, end,
                    RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
            if (hit.getType() == HitResult.Type.BLOCK) {
                mc.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
                breaking = true;
                return;
            }
        }
        if (breaking) { mc.interactionManager.cancelBlockBreaking(); breaking = false; }
    }
}
