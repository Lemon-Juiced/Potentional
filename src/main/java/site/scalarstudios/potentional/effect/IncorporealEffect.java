package site.scalarstudios.potentional.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;

/**
 * Lets players walk straight through blocks on the x and z axes. Up and down still collide as normal, so they stand
 * on floors and bump ceilings, but they fall if they walk over a hole hidden inside a wall.
 *
 * Collision is changed by EntityMixin, LocalPlayerMixin stops vanilla shoving the player out of walls, and
 * EffectEvents keeps the server from rejecting the movement and cancels suffocation.
 */
public class IncorporealEffect extends MobEffect {
    public IncorporealEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * Checks whether a player can currently walk through blocks
     *
     * @param player the player to check
     * @return whether the player has Incorporeal (spectators already have no collision)
     */
    public static boolean isIncorporeal(Player player) {
        return !player.isSpectator() && player.hasEffect(PotentionalEffects.INCORPOREAL);
    }
}
