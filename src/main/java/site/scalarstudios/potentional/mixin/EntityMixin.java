package site.scalarstudios.potentional.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import site.scalarstudios.potentional.effect.IncorporealEffect;

/**
 * Incorporeal: keeps the vertical collision but drops the horizontal collision, so players walk through walls
 * while still standing on floors and bumping ceilings.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    /**
     * Swaps the collided horizontal movement back to the wanted movement for Incorporeal players
     *
     * @param movement the movement the entity wanted to make
     * @param cir the callback holding the movement after collisions
     */
    @Inject(method = "collide", at = @At("RETURN"), cancellable = true)
    private void potentional$phaseThroughWalls(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if ((Object) this instanceof Player player && IncorporealEffect.isIncorporeal(player)) {
            Vec3 phased = new Vec3(movement.x, cir.getReturnValue().y, movement.z);
            // Never through the world border
            if (player.level().getWorldBorder().isWithinBounds(player.getBoundingBox().move(phased))) {
                cir.setReturnValue(phased);
            }
        }
    }
}
