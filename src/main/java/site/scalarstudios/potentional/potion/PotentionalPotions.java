package site.scalarstudios.potentional.potion;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.effect.PotentionalEffects;

import java.util.List;
import java.util.Optional;

/**
 * Potentional's potions, set up like vanilla: a base potion brewed from a Magic Bean, a longer version (redstone)
 * and, when a stronger level does something, a stronger version (glowstone). Never both longer and stronger.
 *
 * Splash and lingering versions come from the brewing recipes in data/potentional/recipe/brewing.
 */
public class PotentionalPotions {
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, Potentional.MODID);

    // Vanilla durations: 3:00 base, 8:00 long, 1:30 strong (harmful ones are shorter, like Slowness)
    private static final int BASE = 3600;
    private static final int LONG = 9600;
    private static final int STRONG = 1800;
    private static final int HARMFUL_BASE = 1800;
    private static final int HARMFUL_LONG = 4800;
    private static final int HARMFUL_STRONG = 900;

    public static final PotionSet ANCHOR = register("anchor", PotentionalEffects.ANCHOR, BASE, LONG, STRONG);
    public static final PotionSet BOOM = register("boom", PotentionalEffects.BOOM, BASE, LONG, STRONG);
    public static final PotionSet DRAMATIC = register("dramatic", PotentionalEffects.DRAMATIC, BASE, LONG, STRONG);
    public static final PotionSet GIANT = register("giant", PotentionalEffects.GIANT, BASE, LONG, STRONG);
    public static final PotionSet GOOP = register("goop", PotentionalEffects.GOOP, BASE, LONG, 0);
    // Incorporeal is short and has no stronger level: 0:30, or 1:20 with redstone
    public static final PotionSet INCORPOREAL = register("incorporeal", PotentionalEffects.INCORPOREAL, 600, 1600, 0);
    public static final PotionSet INVERTED = register("inverted", PotentionalEffects.INVERTED, HARMFUL_BASE, HARMFUL_LONG, 0);
    public static final PotionSet POGO = register("pogo", PotentionalEffects.POGO, BASE, LONG, STRONG);
    public static final PotionSet QUAKE = register("quake", PotentionalEffects.QUAKE, HARMFUL_BASE, HARMFUL_LONG, HARMFUL_STRONG);
    public static final PotionSet SILLY = register("silly", PotentionalEffects.SILLY, BASE, LONG, STRONG);
    public static final PotionSet SNEEZY = register("sneezy", PotentionalEffects.SNEEZY, BASE, LONG, STRONG);
    public static final PotionSet SPINNY = register("spinny", PotentionalEffects.SPINNY, HARMFUL_BASE, HARMFUL_LONG, HARMFUL_STRONG);
    public static final PotionSet TINY = register("tiny", PotentionalEffects.TINY, BASE, LONG, STRONG);
    public static final PotionSet TOPSY_TURVY = register("topsy_turvy", PotentionalEffects.TOPSY_TURVY, HARMFUL_BASE, HARMFUL_LONG, HARMFUL_STRONG);
    public static final PotionSet WOBBLE = register("wobble", PotentionalEffects.WOBBLE, HARMFUL_BASE, HARMFUL_LONG, HARMFUL_STRONG);
    public static final PotionSet ZOOMIES = register("zoomies", PotentionalEffects.ZOOMIES, BASE, LONG, STRONG);

    public static final List<PotionSet> ALL = List.of(ANCHOR, BOOM, DRAMATIC, GIANT, GOOP, INCORPOREAL, INVERTED, POGO, QUAKE,
            SILLY, SNEEZY, SPINNY, TINY, TOPSY_TURVY, WOBBLE, ZOOMIES);

    /**
     * Registers a potion set: the base potion, its long version and optionally its strong version
     *
     * @param name the potion name, also used for the registry ids (name, long_name, strong_name)
     * @param effect the effect the potions give
     * @param baseDuration the base potion's duration in ticks
     * @param longDuration the long potion's duration in ticks
     * @param strongDuration the strong potion's duration in ticks, or 0 for no strong version
     * @return the registered potion set
     */
    private static PotionSet register(String name, Holder<MobEffect> effect, int baseDuration, int longDuration, int strongDuration) {
        // Every variant shares one translation name, like vanilla; it is namespaced so it can't clash with other mods
        String translationName = Potentional.MODID + "." + name;
        DeferredHolder<Potion, Potion> base = POTIONS.register(name, () -> new Potion(translationName, new MobEffectInstance(effect, baseDuration)));
        DeferredHolder<Potion, Potion> longer = POTIONS.register("long_" + name, () -> new Potion(translationName, new MobEffectInstance(effect, longDuration)));
        DeferredHolder<Potion, Potion> stronger = strongDuration > 0
                ? POTIONS.register("strong_" + name, () -> new Potion(translationName, new MobEffectInstance(effect, strongDuration, 1)))
                : null;
        return new PotionSet(effect, base, longer, stronger);
    }

    /**
     * Finds the base potion brewed from a Magic Bean carrying an effect
     *
     * @param effect the effect a bean carries
     * @return the base potion for that effect, or empty if no Potentional potion gives it
     */
    public static Optional<Holder<Potion>> baseFor(Holder<MobEffect> effect) {
        for (PotionSet set : ALL) {
            if (effect.is(set.effect())) {
                return Optional.of(set.base());
            }
        }
        return Optional.empty();
    }

    public static void register(IEventBus eventBus) {
        POTIONS.register(eventBus);
    }

    /**
     * One effect's potions
     *
     * @param effect the effect the potions give
     * @param base the base potion
     * @param longer the longer lasting potion
     * @param stronger the stronger potion, or null if a stronger level wouldn't do anything
     */
    public record PotionSet(Holder<MobEffect> effect, DeferredHolder<Potion, Potion> base, DeferredHolder<Potion, Potion> longer, @Nullable DeferredHolder<Potion, Potion> stronger) {
        /**
         * Gets every potion in this set
         *
         * @return the base, long and (if there is one) strong potions
         */
        public List<Holder<Potion>> all() {
            return this.stronger == null ? List.of(this.base, this.longer) : List.of(this.base, this.longer, this.stronger);
        }
    }
}
