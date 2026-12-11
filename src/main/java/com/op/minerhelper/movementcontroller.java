package com.op.minerhelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class MovementController {

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;
        if (Config.currentTarget == null || Config.currentPath.isEmpty()) return;

        if (Config.pathAge-- <= 0) {
            Config.pathAge = Config.pathRecalcTicks;
            List<BlockPos> path = Pathfinder.findPath(p.blockPosition(), Config.currentTarget);
            if (!path.isEmpty()) {
                Config.currentPath = path;
                Config.pathIndex = 0;
            }
        }

        if (Config.pathIndex >= Config.currentPath.size()) { stop(); return; }

        BlockPos next = Config.currentPath.get(Config.pathIndex);
        Vec3 target = new Vec3(next.getX() + 0.5, next.getY(), next.getZ() + 0.5);
        Vec3 diff = target.subtract(p.position());
        double horizDist = Math.sqrt(diff.x*diff.x + diff.z*diff.z);

        if (horizDist < 0.35) { Config.pathIndex++; return; }

        float yaw = (float)(Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
        p.setYRot(yaw);
        p.yRotO = yaw;
        p.setYHeadRot(yaw);

        double len = Math.max(horizDist, 0.001);
        double dx = diff.x / len;
        double dz = diff.z / len;

        float yawRad = (float)Math.toRadians(yaw + 90.0);
        double forwardX = Math.cos(yawRad);
        double forwardZ = Math.sin(yawRad);
        double strafeX  = -Math.sin(yawRad);
        double strafeZ  =  Math.cos(yawRad);

        float forward = (float)(dx*forwardX + dz*forwardZ);
        float strafe  = (float)(dx*strafeX  + dz*strafeZ);

        p.input.forwardImpulse = forward > 0.3f ? 1.0f : (forward < -0.3f ? -1.0f : 0.0f);
        p.input.leftImpulse    = strafe  > 0.3f ? 1.0f : (strafe  < -0.3f ? -1.0f : 0.0f);
        p.setSprinting(false);

        if (p.horizontalCollision && p.onGround()) {
            p.setJumping(true);
        } else {
            p.setJumping(false);
        }
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.input.forwardImpulse = 0.0f;
        mc.player.input.leftImpulse    = 0.0f;
        mc.player.setJumping(false);
    }
}
