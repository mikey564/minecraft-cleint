package dev.cosmic.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * ESP drawn as a 2D overlay: world positions are projected to the screen by hand.
 * Because it never touches the 3D render pipeline, it shows through walls and survives render API changes.
 */
public class Esp2D {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static Vec3d cam; private static double yaw, pitch, tanHalf, aspect; private static int sw, sh;

    public static boolean begin(DrawContext c) {
        if (mc.gameRenderer == null || mc.player == null) return false;
        Camera camera = mc.gameRenderer.getCamera();
        cam = camera.getCameraPos();
        yaw = Math.toRadians(camera.getYaw()); pitch = Math.toRadians(camera.getPitch());
        sw = c.getScaledWindowWidth(); sh = c.getScaledWindowHeight();
        aspect = (double) sw / sh;
        tanHalf = Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);
        return true;
    }

    public static double distance(Vec3d p) { return cam.distanceTo(p); }

    /** Returns {screenX, screenY} or null if behind the camera. */
    public static double[] project(Vec3d p) {
        double vx = p.x - cam.x, vy = p.y - cam.y, vz = p.z - cam.z;
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        double fwd = vx * (-sy * cp) + vy * (-sp) + vz * (cy * cp);
        if (fwd < 0.05) return null;
        double right = vx * (-cy) + vz * (-sy);
        double up = vx * (-sy * sp) + vy * cp + vz * (cy * sp);
        double x = sw / 2.0 + (right / fwd) / (tanHalf * aspect) * (sw / 2.0);
        double y = sh / 2.0 - (up / fwd) / tanHalf * (sh / 2.0);
        return new double[]{x, y};
    }

    public static void box(DrawContext c, Box b, int rgb) {
        double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
        for (int i = 0; i < 8; i++) {
            double[] p = project(new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ));
            if (p == null) return;
            minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
        }
        if (maxX < 0 || maxY < 0 || minX > sw || minY > sh || maxX - minX > sw * 2) return;
        int x1 = (int) minX, y1 = (int) minY, x2 = (int) maxX, y2 = (int) maxY, col = 0xFF000000 | rgb;
        c.fill(x1, y1, x2, y2, 0x33000000 | rgb);
        c.fill(x1, y1, x2, y1 + 1, col); c.fill(x1, y2 - 1, x2, y2, col);
        c.fill(x1, y1, x1 + 1, y2, col); c.fill(x2 - 1, y1, x2, y2, col);
    }

    public static void label(DrawContext c, Vec3d pos, String text, int rgb) {
        double[] p = project(pos);
        if (p == null || p[0] < -50 || p[0] > sw + 50 || p[1] < -20 || p[1] > sh + 20) return;
        int w = mc.textRenderer.getWidth(text);
        c.fill((int) p[0] - w / 2 - 2, (int) p[1] - 2, (int) p[0] + w / 2 + 2, (int) p[1] + 10, 0x99000000);
        c.drawTextWithShadow(mc.textRenderer, text, (int) p[0] - w / 2, (int) p[1], 0xFF000000 | rgb);
    }
}
