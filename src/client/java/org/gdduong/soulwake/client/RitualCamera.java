package org.gdduong.soulwake.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.gdduong.soulwake.RitualScene;

public final class RitualCamera {
    private static RitualScene scene;
    private static long start;
    private static double bearing;

    public record Shot(Vec3 position, float yaw, float pitch) {}

    public static boolean active() {
        return scene != null && Minecraft.getInstance().player != null;
    }

    public static int barHeight(int height, float partial) {
        double age = Minecraft.getInstance().player.tickCount - start + partial;
        double t = Math.clamp(Math.min(age, scene.duration() - age) / 9.0, 0, 1);
        return (int) Math.round(height * 0.12 * t * t * (3 - 2 * t));
    }

    public static void start(Minecraft client, RitualScene next) {
        scene = null;
        if (next.duration() == 0 || client.player == null) return;
        scene = next;
        start = client.player.tickCount;
        Vec3 offset = client.player.position().subtract(Vec3.atCenterOf(next.altar()));
        bearing = Math.atan2(offset.z, offset.x);
    }

    public static Shot sample(float partial) {
        if (scene == null) return null;
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.level == null || !player.isAlive()
                || player.tickCount < start || player.tickCount >= start + scene.duration()
                || player.distanceToSqr(Vec3.atCenterOf(scene.altar())) > 81) {
            scene = null;
            return null;
        }
        double t = Math.clamp((player.tickCount - start + partial) / scene.duration(), 0, 1);
        double ease = t * t * (3 - 2 * t);
        boolean rebirth = scene.rebirth();
        Vec3 focus = Vec3.atBottomCenterOf(scene.altar().above()).add(0, rebirth ? 1.1 : 0.45, 0);
        double angle = bearing + (rebirth ? 0.55 + ease * 1.65 : -0.9 + ease * 1.45);
        double radius = rebirth ? 1.7 + ease * 3.2 : 4.6 - ease * 2.2;
        Vec3 eye = focus.add(radius * Math.cos(angle), rebirth ? -0.5 + ease * 2.5 : 2.6 - ease * 2,
                radius * Math.sin(angle));
        var hit = client.level.clip(new ClipContext(focus, eye, ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) {
            eye = hit.getLocation().lerp(focus, 0.15);
            if (eye.distanceToSqr(focus) < 0.8) return null;
        }
        Vec3 look = focus.subtract(eye);
        return new Shot(eye, (float) Math.toDegrees(Math.atan2(-look.x, look.z)),
                (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())));
    }
}
