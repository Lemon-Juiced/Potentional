package site.scalarstudios.potentional.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import site.scalarstudios.potentional.effect.IncorporealEffect;

/**
 * Incorporeal: stops vanilla pushing the player out of the blocks they're walking through.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    /**
     * Skips the push out of blocks while the player is Incorporeal
     *
     * @param x the x position being checked
     * @param z the z position being checked
     * @param ci the callback used to skip the push
     */
    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void potentional$stayInWalls(double x, double z, CallbackInfo ci) {
        if (IncorporealEffect.isIncorporeal((LocalPlayer) (Object) this)) {
            ci.cancel();
        }
    }
}
