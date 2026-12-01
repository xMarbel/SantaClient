package santa;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import java.util.Comparator;

final class Training {

    static long last;

    static boolean allowed(MinecraftClient mc) {
        return mc.isInSingleplayer()
                && mc.getServer() != null
                && !mc.getServer().isRemote();
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null
                || mc.interactionManager == null
                || mc.currentScreen != null
                || !allowed(mc)) return;

        var p = mc.player;

        if (Santa.option("sprint", false)
                && mc.options.forwardKey.isPressed()
                && !p.isSneaking()
                && !p.horizontalCollision) {
            p.setSprinting(true);
        }

        boolean aura = Santa.option("aura", false);
        boolean aim = Santa.option("aim", false);
        boolean trigger = Santa.option("trigger", false);
        boolean click = Santa.option("click", false);

        if (!(aura || aim || trigger || click)) return;

        double range = Santa.number("range", 3, 1, 3);
        LivingEntity target = null;

        if (aura || aim) {
            target = mc.world.getEntitiesByClass(
                    HostileEntity.class,
                    p.getBoundingBox().expand(range),
                    e -> e.isAlive()
                            && p.canSee(e)
                            && p.distanceTo(e) <= range
            ).stream()
                    .min(Comparator.comparingDouble(p::distanceTo))
                    .orElse(null);
        }

        if (target != null && aim) {
            double dx = target.getX() - p.getX();
            double dz = target.getZ() - p.getZ();
            double dy = target.getEyeY() - p.getEyeY();

            float yaw = (float) (
                    Math.toDegrees(Math.atan2(dz, dx)) - 90
            );

            float pitch = (float) -Math.toDegrees(
                    Math.atan2(dy, Math.hypot(dx, dz))
            );

            float step = (float) Santa.number("smooth", 5, 1, 30);

            p.setYaw(p.getYaw() + Math.max(-step, Math.min(step,
                    net.minecraft.util.math.MathHelper.wrapDegrees(
                            yaw - p.getYaw()))));

            p.setPitch(p.getPitch() + Math.max(-step,
                    Math.min(step, pitch - p.getPitch())));
        }

        if (!aura) {
            target = null;

            if (mc.crosshairTarget instanceof EntityHitResult hit
                    && hit.getEntity() instanceof HostileEntity mob
                    && mob.isAlive()
                    && p.canSee(mob)
                    && p.distanceTo(mob) <= range) {
                target = mob;
            }
        }

        if (target != null
                && (aura || trigger
                || (click && mc.options.attackKey.isPressed()))
                && p.getAttackCooldownProgress(0.5f) >= 0.95f
                && System.currentTimeMillis() - last
                >= 1000 / Santa.number("cps", 8, 1, 12)) {

            mc.interactionManager.attackEntity(p, target);
            p.swingHand(Hand.MAIN_HAND);
            last = System.currentTimeMillis();
        }
    }
}
