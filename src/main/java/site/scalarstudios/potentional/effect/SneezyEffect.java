package site.scalarstudios.potentional.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Random sneezes: a sneeze sound and spray, a little knockback for the sneezer, and anyone right in front of them
 * gets blown back. Level II sneezes more often and harder.
 */
public class SneezyEffect extends MobEffect {
    // About one sneeze every 15 seconds at level I and every 6 seconds at level II
    private static final int SNEEZE_CHANCE = 300;
    private static final int STRONG_SNEEZE_CHANCE = 120;
    private static final double BLAST_RANGE = 4.0;

    public SneezyEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplifier) {
        if (mob.getRandom().nextInt(amplifier >= 1 ? STRONG_SNEEZE_CHANCE : SNEEZE_CHANCE) == 0) {
            sneeze(level, mob, amplifier);
        }
        return true;
    }

    /**
     * Makes an entity sneeze
     *
     * @param level the level the entity is in
     * @param mob the entity sneezing
     * @param amplifier the Sneezy amplifier, which makes the blast stronger
     */
    private static void sneeze(ServerLevel level, LivingEntity mob, int amplifier) {
        Vec3 look = mob.getLookAngle();
        Vec3 nose = mob.getEyePosition().add(look.scale(0.5));
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PANDA_SNEEZE, mob.getSoundSource(), 1.0F, 1.1F + mob.getRandom().nextFloat() * 0.3F);
        level.sendParticles(ParticleTypes.SNEEZE, nose.x, nose.y, nose.z, 12 + amplifier * 8, look.x * 0.3, 0.1, look.z * 0.3, 0.15);

        // The sneezer recoils backwards a little. Players move on their own client, so syncVelocity is needed to
        // actually send them the push (push alone only updates what other players see)
        mob.push(-look.x * 0.4, 0.15, -look.z * 0.4);
        mob.syncVelocity = true;

        // Anyone close in front of the sneeze gets blown away
        double strength = amplifier >= 1 ? 1.4 : 0.8;
        for (Entity target : level.getEntities(mob, new AABB(nose, nose).inflate(BLAST_RANGE), entity -> entity instanceof LivingEntity && !entity.isSpectator())) {
            Vec3 toTarget = target.position().subtract(mob.position());
            if (toTarget.lengthSqr() > 0.01 && toTarget.normalize().dot(look) > 0.4) {
                target.push(look.x * strength, 0.3, look.z * strength);
                target.syncVelocity = true;
            }
        }
    }
}
