package dev.cosmic.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class KillAura extends Module {
    private final Setting range = num("Range", 3.5, 2, 6, 0.1);
    private final Setting players = bool("Players", true);
    private final Setting mobs = bool("Mobs", true);
    private final Setting rotate = bool("Rotate", true);
    private final Setting crits = bool("Crits", true);

    public KillAura() { super("KillAura", "Combat", "Attacks nearby targets"); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p.getAttackCooldownProgress(0.5f) < 0.95f) return;
        if (crits.on() && !p.isOnGround() && p.getVelocity().y >= 0 && !p.isTouchingWater()) return; // wait for the fall
        Entity best = null; double bd = range.value;
        for (Entity e : mc.world.getEntities()) {
            if (e == p || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
            boolean ok = (players.on() && e instanceof PlayerEntity) || (mobs.on() && e instanceof HostileEntity);
            if (!ok) continue;
            double d = p.distanceTo(e);
            if (d < bd) { bd = d; best = e; }
        }
        if (best == null) return;
        if (rotate.on()) {
            Vec3d to = best.getEyePos().subtract(p.getEyePos());
            p.setYaw((float) (MathHelper.atan2(to.z, to.x) * 180 / Math.PI) - 90f);
            p.setPitch((float) -(MathHelper.atan2(to.y, Math.hypot(to.x, to.z)) * 180 / Math.PI));
        }
        mc.interactionManager.attackEntity(p, best);
        p.swingHand(Hand.MAIN_HAND);
    }
}
