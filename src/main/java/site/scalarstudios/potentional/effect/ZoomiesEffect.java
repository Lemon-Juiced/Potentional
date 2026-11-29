package site.scalarstudios.potentional.effect;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * Sprinting becomes incredibly fast and hunger drains quickly.
 *
 * The fast arm swinging and the restless idle jitter are client side, see ClientEffectEvents.
 */
public class ZoomiesEffect extends MobEffect {
    private static final double SPRINT_BOOST_PER_LEVEL = 1.5;
    private static final float EXHAUSTION_SPRINTING = 0.05F;
    private static final float EXHAUSTION_IDLE = 0.01F;

    private final Identifier sprintModifierId;

    public ZoomiesEffect(MobEffectCategory category, int color, Identifier id) {
        super(category, color);
        this.sprintModifierId = id.withSuffix("_sprint");
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplifier) {
        AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            // The boost only exists while sprinting, so walking speed stays normal
            boolean boosted = speed.hasModifier(this.sprintModifierId);
            if (mob.isSprinting() && !boosted) {
                speed.addTransientModifier(new AttributeModifier(this.sprintModifierId, SPRINT_BOOST_PER_LEVEL * (amplifier + 1), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!mob.isSprinting() && boosted) {
                speed.removeModifier(this.sprintModifierId);
            }
        }

        if (mob instanceof Player player) {
            player.causeFoodExhaustion(player.isSprinting() ? EXHAUSTION_SPRINTING * (amplifier + 1) : EXHAUSTION_IDLE);
        }
        return true;
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        super.removeAttributeModifiers(attributes);
        AttributeInstance speed = attributes.getInstance(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(this.sprintModifierId);
        }
    }
}
