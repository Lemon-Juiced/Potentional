package site.scalarstudios.potentional.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Heavy as an anchor: the entity sinks in water and can't swim up. Each level doubles how fast they sink.
 *
 * Players move on their own client, so their sinking runs client side (ClientEffectEvents);
 * every other entity sinks server side (EffectEvents). Both use sink().
 */
public class AnchorEffect extends MobEffect {
    // Blocks per tick at level I (2 blocks a second); level II is twice that, and so on
    private static final double SINK_SPEED = 0.1;

    public AnchorEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * Pulls an entity with Anchor down while it's in water
     *
     * @param entity the entity to sink
     */
    public static void sink(LivingEntity entity) {
        MobEffectInstance anchor = entity.getEffect(PotentionalEffects.ANCHOR);
        if (anchor == null || !entity.isInWater()) {
            return;
        }

        // Doubles with each level: 1x, 2x, 4x...
        double sinkSpeed = SINK_SPEED * (1 << Math.min(anchor.getAmplifier(), 4));
        Vec3 motion = entity.getDeltaMovement();
        if (motion.y > -sinkSpeed) {
            entity.setDeltaMovement(motion.x, -sinkSpeed, motion.z);
        }
    }
}
