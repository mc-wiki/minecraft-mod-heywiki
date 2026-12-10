package wiki.minecraft.heywiki.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A copy of {@code LocalPlayer#pick} with custom interaction range
 */
public final class ClientRaycast {
    private ClientRaycast() {
    }

    public static HitResult pick(Entity entity, double blockInteractionRange, double entityInteractionRange,
                                 float tickDelta) {
        double maxDistance = Math.max(blockInteractionRange, entityInteractionRange);
        double maxDistanceSq = Mth.square(maxDistance);
        Vec3 eyePosition = entity.getEyePosition(tickDelta);
        HitResult blockHit = entity.pick(maxDistance, tickDelta, false);
        double blockDistanceSq = blockHit.getLocation().distanceToSqr(eyePosition);

        if (blockHit.getType() != HitResult.Type.MISS) {
            maxDistanceSq = blockDistanceSq;
            maxDistance = Math.sqrt(maxDistanceSq);
        }

        Vec3 viewVector = entity.getViewVector(tickDelta);
        Vec3 end = eyePosition.add(viewVector.x * maxDistance, viewVector.y * maxDistance, viewVector.z * maxDistance);
        AABB searchBox = entity.getBoundingBox()
                               .expandTowards(viewVector.scale(maxDistance))
                               .inflate(1.0, 1.0, 1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                entity, eyePosition, end, searchBox, EntitySelector.CAN_BE_PICKED, maxDistanceSq);

        if (entityHit != null && entityHit.getLocation().distanceToSqr(eyePosition) < blockDistanceSq) {
            return filterHitResult(entityHit, eyePosition, entityInteractionRange);
        }

        return filterHitResult(blockHit, eyePosition, blockInteractionRange);
    }

    private static HitResult filterHitResult(HitResult hit, Vec3 eyePosition, double reach) {
        Vec3 location = hit.getLocation();
        if (!location.closerThan(eyePosition, reach)) {
            Direction direction = Direction.getApproximateNearest(
                    location.x - eyePosition.x, location.y - eyePosition.y, location.z - eyePosition.z);
            return BlockHitResult.miss(location, direction, BlockPos.containing(location));
        }

        return hit;
    }
}
