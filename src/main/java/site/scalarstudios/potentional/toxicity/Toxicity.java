package site.scalarstudios.potentional.toxicity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.bean.PotentionalAttachments;

/**
 * The hidden per-player Toxicity meter.
 *
 * Toxicity is counted in points out of MAX_TOXICITY (20), so every point is 5%. Drinking a potion adds points
 * (see ofPotion), it slowly drains over time, reaching 100% kills the player, and dying resets the meter.
 */
public class Toxicity {
    public static final int MAX_TOXICITY = 20;
    private static final int TICKS_PER_MINUTE = 1200;
    private static final int MINUTES_PER_DURATION_POINT = 4;
    private static final int MIXING_SURCHARGE = 1;

    public static final ResourceKey<DamageType> TOXICITY_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Potentional.MODID, "toxicity"));

    /**
     * Gets a player's toxicity
     *
     * @param player the player
     * @return the player's toxicity in points, from 0 to MAX_TOXICITY
     */
    public static int get(ServerPlayer player) {
        return player.getData(PotentionalAttachments.TOXICITY);
    }

    /**
     * Gets a player's toxicity as a percentage
     *
     * @param player the player
     * @return the player's toxicity from 0 to 100
     */
    public static int getPercent(ServerPlayer player) {
        return get(player) * 100 / MAX_TOXICITY;
    }

    /**
     * Sets a player's toxicity, killing them if it reaches 100%
     *
     * @param player the player
     * @param toxicity the new toxicity in points (clamped to 0 to MAX_TOXICITY)
     */
    public static void set(ServerPlayer player, int toxicity) {
        int clamped = Math.clamp(toxicity, 0, MAX_TOXICITY);
        player.setData(PotentionalAttachments.TOXICITY, clamped);
        if (clamped >= MAX_TOXICITY) {
            ServerLevel level = player.level();
            player.hurtServer(level, level.damageSources().source(TOXICITY_DAMAGE), Float.MAX_VALUE);
        }
    }

    /**
     * Adds to (or with a negative amount, removes from) a player's toxicity
     *
     * @param player the player
     * @param amount the toxicity points to add
     */
    public static void add(ServerPlayer player, int amount) {
        if (amount != 0) {
            set(player, get(player) + amount);
        }
    }

    /**
     * Works out how toxic a potion is to drink.
     *
     * Each effect adds level * (1 + whole minutes / 4), so every effect counts but duration only matters a little.
     * Mixing is the risky part: each effect past the first in the same potion adds one more point.
     *
     * @param contents the potion's contents
     * @return the toxicity points drinking it adds
     */
    public static int ofPotion(PotionContents contents) {
        int toxicity = 0;
        int effects = 0;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            int minutes = effect.isInfiniteDuration() ? MAX_TOXICITY : effect.getDuration() / TICKS_PER_MINUTE;
            toxicity += (effect.getAmplifier() + 1) * (1 + minutes / MINUTES_PER_DURATION_POINT);
            effects++;
        }
        return toxicity + Math.max(0, effects - 1) * MIXING_SURCHARGE;
    }
}
