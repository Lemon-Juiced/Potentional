package site.scalarstudios.potentional.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;

/**
 * Potentional's wacky potion effects.
 *
 * Any effect added to the potentional:bean_effects tag becomes part of the per-world bean pool.
 * Effects that need more than attribute modifiers are handled in EffectEvents (server) and ClientEffectEvents (client).
 */
public class PotentionalEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Potentional.MODID);

    // Sink in water like an anchor; each level doubles the sinking speed
    public static final DeferredHolder<MobEffect, MobEffect> ANCHOR = MOB_EFFECTS.register("anchor", () -> new AnchorEffect(MobEffectCategory.NEUTRAL, 0x475569));

    // Hitting the ground explodes, sized by the fall damage; level II breaks blocks
    public static final DeferredHolder<MobEffect, MobEffect> BOOM = MOB_EFFECTS.register("boom", () -> new SimpleMobEffect(MobEffectCategory.NEUTRAL, 0xDC2626));

    // Getting hurt fakes your death in chat (not really); higher levels need less damage
    public static final DeferredHolder<MobEffect, MobEffect> DRAMATIC = MOB_EFFECTS.register("dramatic", () -> new SimpleMobEffect(MobEffectCategory.NEUTRAL, 0x7F1D1D));

    // Grow bigger: 1.5x at level I, 2x at level II, +0.5x per level after that
    public static final DeferredHolder<MobEffect, MobEffect> GIANT = MOB_EFFECTS.register("giant", id -> new SimpleMobEffect(MobEffectCategory.NEUTRAL, 0xC2410C)
            .addAttributeModifier(Attributes.SCALE, id, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));

    // Bounce when landing (no fall damage) and slide around with no traction
    public static final DeferredHolder<MobEffect, MobEffect> GOOP = MOB_EFFECTS.register("goop", () -> new SimpleMobEffect(MobEffectCategory.NEUTRAL, 0x84CC16));

    // Walk through blocks sideways (but not up or down); a single level, short effect
    public static final DeferredHolder<MobEffect, MobEffect> INCORPOREAL = MOB_EFFECTS.register("incorporeal", () -> new IncorporealEffect(MobEffectCategory.NEUTRAL, 0xC7D2FE));

    // Movement keys and mouse look are reversed
    public static final DeferredHolder<MobEffect, MobEffect> INVERTED = MOB_EFFECTS.register("inverted", () -> new SimpleMobEffect(MobEffectCategory.HARMFUL, 0x6366F1));

    // You can't stop jumping; level II bounces higher
    public static final DeferredHolder<MobEffect, MobEffect> POGO = MOB_EFFECTS.register("pogo", id -> new SimpleMobEffect(MobEffectCategory.NEUTRAL, 0xF43F5E)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, id, AttributeModifier.Operation.ADD_VALUE, amplifier -> amplifier * 0.2));

    // Field of view gets cranked way up
    public static final DeferredHolder<MobEffect, MobEffect> QUAKE = MOB_EFFECTS.register("quake", () -> new SimpleMobEffect(MobEffectCategory.HARMFUL, 0xA16207));

    // Chat messages get a ridiculous suffix; level II turns them uwu
    public static final DeferredHolder<MobEffect, MobEffect> SILLY = MOB_EFFECTS.register("silly", () -> new SillyEffect(MobEffectCategory.NEUTRAL, 0xF472B6));

    // Random sneezes that blow away whoever is in front of you; level II sneezes more often and harder
    public static final DeferredHolder<MobEffect, MobEffect> SNEEZY = MOB_EFFECTS.register("sneezy", () -> new SneezyEffect(MobEffectCategory.NEUTRAL, 0xFDE68A));

    // You can't stop spinning and the mouse can't turn you; level II is absurd
    public static final DeferredHolder<MobEffect, MobEffect> SPINNY = MOB_EFFECTS.register("spinny", () -> new SpinnyEffect(MobEffectCategory.HARMFUL, 0x38BDF8));

    // Shrink down: 0.6x at level I, 0.36x at level II, each level multiplies by 0.6 so it never hits zero
    public static final DeferredHolder<MobEffect, MobEffect> TINY = MOB_EFFECTS.register("tiny", id -> new SimpleMobEffect(MobEffectCategory.NEUTRAL, 0x67E8F9)
            .addAttributeModifier(Attributes.SCALE, id, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, amplifier -> Math.pow(0.6, amplifier + 1) - 1.0));

    // Your screen flips upside down; at level II everyone else sees you upside down too
    public static final DeferredHolder<MobEffect, MobEffect> TOPSY_TURVY = MOB_EFFECTS.register("topsy_turvy", () -> new SimpleMobEffect(MobEffectCategory.HARMFUL, 0x2DD4BF));

    // The world wobbles like jelly (a screen shader, see ClientEffectEvents); level II wobbles harder
    public static final DeferredHolder<MobEffect, MobEffect> WOBBLE = MOB_EFFECTS.register("wobble", () -> new SimpleMobEffect(MobEffectCategory.HARMFUL, 0xA855F7));

    // Sprint incredibly fast and burn through hunger; can't stand still
    public static final DeferredHolder<MobEffect, MobEffect> ZOOMIES = MOB_EFFECTS.register("zoomies", id -> new ZoomiesEffect(MobEffectCategory.NEUTRAL, 0xF97316, id));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }

    /**
     * A plain effect, for effects that only apply attribute modifiers or are handled by event listeners
     */
    public static class SimpleMobEffect extends MobEffect {
        public SimpleMobEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
