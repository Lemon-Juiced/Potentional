package site.scalarstudios.potentional.potion;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import site.scalarstudios.potentional.Potentional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The rules for mixing two potions in the Potion Mixer.
 *
 * Mixed potions aren't registered potions: they keep their effects directly on the item (the potion contents'
 * custom effects), so any mix works without generating a potion for every combination.
 *
 * Rules:
 * - Both potions must be the same kind of bottle (drinkable, splash or lingering) and the result is that kind.
 * - Both potions must have at least one effect.
 * - If both have the same effect, the stronger one is kept (or the longer one at the same level), so mixing a long
 *   and a strong potion can't make a long and strong one.
 * - A mixed potion can have at most MAX_EFFECTS effects.
 * - Mixing has to add something: the result must have more effects than either potion on its own.
 */
public class PotionMixing {
    public static final int MAX_EFFECTS = 3;

    // Shared name for every mix: item.minecraft.potion.effect.potentional.mixed and friends
    private static final String MIXED_NAME = Potentional.MODID + ".mixed";

    /**
     * Checks whether a stack can go in a Potion Mixer input slot
     *
     * @param stack the stack to check
     * @return whether it's a potion bottle with at least one effect
     */
    public static boolean isMixable(ItemStack stack) {
        if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION) && !stack.is(Items.LINGERING_POTION)) {
            return false;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.hasEffects();
    }

    /**
     * Mixes two potions together
     *
     * @param first the first potion
     * @param second the second potion
     * @return the mixed potion, or empty if these two can't be mixed
     */
    public static Optional<ItemStack> mix(ItemStack first, ItemStack second) {
        if (!isMixable(first) || !isMixable(second) || !first.is(second.getItem())) {
            return Optional.empty();
        }

        List<MobEffectInstance> firstEffects = effectsOf(first);
        List<MobEffectInstance> secondEffects = effectsOf(second);
        Map<Holder<MobEffect>, MobEffectInstance> merged = new LinkedHashMap<>();
        for (MobEffectInstance effect : firstEffects) {
            merged.merge(effect.getEffect(), effect, PotionMixing::stronger);
        }
        for (MobEffectInstance effect : secondEffects) {
            merged.merge(effect.getEffect(), effect, PotionMixing::stronger);
        }

        int distinctEffects = merged.size();
        if (distinctEffects > MAX_EFFECTS || distinctEffects <= Math.max(distinctCount(firstEffects), distinctCount(secondEffects))) {
            return Optional.empty();
        }

        List<MobEffectInstance> effects = new ArrayList<>();
        for (MobEffectInstance effect : merged.values()) {
            effects.add(new MobEffectInstance(effect));
        }
        ItemStack result = new ItemStack(first.getItem());
        result.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.empty(), effects, Optional.of(MIXED_NAME)));
        return Optional.of(result);
    }

    /**
     * Gets every effect a potion gives, from its base potion and any custom effects
     *
     * @param stack the potion
     * @return its effects
     */
    private static List<MobEffectInstance> effectsOf(ItemStack stack) {
        List<MobEffectInstance> effects = new ArrayList<>();
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents != null) {
            contents.getAllEffects().forEach(effects::add);
        }
        return effects;
    }

    /**
     * Counts how many different effects are in a list
     *
     * @param effects the effects
     * @return the number of different effect types
     */
    private static int distinctCount(List<MobEffectInstance> effects) {
        return (int) effects.stream().map(MobEffectInstance::getEffect).distinct().count();
    }

    /**
     * Picks the stronger of two instances of the same effect: higher level wins, then longer duration
     *
     * @param a one instance
     * @param b the other instance
     * @return the stronger instance
     */
    private static MobEffectInstance stronger(MobEffectInstance a, MobEffectInstance b) {
        if (a.getAmplifier() != b.getAmplifier()) {
            return a.getAmplifier() > b.getAmplifier() ? a : b;
        }
        return a.getDuration() >= b.getDuration() ? a : b;
    }
}
