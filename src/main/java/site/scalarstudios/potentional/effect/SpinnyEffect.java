package site.scalarstudios.potentional.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * You can't stop spinning: the entity turns left or right on its own and the mouse can't turn it.
 * Level I spins at a reasonable pace, level II is absurd.
 *
 * Players turn on their own client (ClientEffectEvents); other entities spin server side (EffectEvents).
 */
public class SpinnyEffect extends MobEffect {
    // Degrees per tick: one turn every 3 seconds at level I, more than 3 turns a second at level II
    private static final float SPIN_SPEED = 6.0F;
    private static final float ABSURD_SPIN_SPEED = 65.0F;

    public SpinnyEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * Gets how fast an entity with Spinny turns
     *
     * @param amplifier the Spinny amplifier
     * @return the spin speed in degrees per tick
     */
    public static float spinSpeed(int amplifier) {
        return amplifier >= 1 ? ABSURD_SPIN_SPEED : SPIN_SPEED;
    }

    /**
     * Turns an entity by a number of degrees, keeping its head and body with it
     *
     * @param entity the entity to turn
     * @param degrees how far to turn, negative for left
     */
    public static void turn(LivingEntity entity, float degrees) {
        float yaw = entity.getYRot() + degrees;
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        entity.setYBodyRot(yaw);
    }
}
