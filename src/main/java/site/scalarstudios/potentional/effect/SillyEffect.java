package site.scalarstudios.potentional.effect;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Everything the player says in chat gets a ridiculous suffix.
 *
 * Silly II is the Uwu easter egg: messages get uwufied and "uwu" is added right after the player's name.
 * The chat rewriting happens in EffectEvents.
 */
public class SillyEffect extends MobEffect {
    private static final MutableComponent UWU_NAME_SUFFIX = Component.literal("uwu").withStyle(ChatFormatting.LIGHT_PURPLE);

    private static final List<String> SUFFIXES = List.of(
            " *honk honk*",
            ", said the goose",
            " (in a tiny voice)",
            ", and I'm a teapot",
            " *wiggles*",
            " ...or so the legends say",
            ", probably",
            " *does a little dance*",
            " (citation needed)",
            " *falls over*",
            " *sneezes*",
            ", says the cheese",
            " and that's the tea",
            " *slaps knee*",
            " (this message brought to you by beans)",
            ", but with jazz hands",
            " *quacks*",
            " according to my cat",
            " *gets distracted by a butterfly*",
            " (no thoughts, head empty)"
    );

    public SillyEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return tickCount % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplifier) {
        // Keeps the name suffix right after logging back in or the level changing
        if (mob instanceof Player player) {
            updateNameSuffix(player, amplifier);
        }
        return true;
    }

    @Override
    public void onEffectAdded(LivingEntity mob, int amplifier) {
        super.onEffectAdded(mob, amplifier);
        if (mob instanceof Player player && !player.level().isClientSide()) {
            updateNameSuffix(player, amplifier);
        }
    }

    /**
     * Adds or removes the "uwu" name suffix to match the effect level
     *
     * @param player the player with the effect
     * @param amplifier the effect amplifier, or -1 when the effect is gone
     */
    public static void updateNameSuffix(Player player, int amplifier) {
        boolean hasSuffix = player.getSuffixes().stream().anyMatch(suffix -> suffix == UWU_NAME_SUFFIX);
        if (amplifier >= 1 && !hasSuffix) {
            player.getSuffixes().add(UWU_NAME_SUFFIX);
        } else if (amplifier < 1 && hasSuffix) {
            player.getSuffixes().removeIf(suffix -> suffix == UWU_NAME_SUFFIX);
        }
    }

    /**
     * Makes a chat message silly
     *
     * @param message the original chat message
     * @param amplifier the Silly effect amplifier
     * @param random the random source used to pick a suffix
     * @return the message with a silly suffix, or uwufied at level II and up
     */
    public static String sillify(String message, int amplifier, RandomSource random) {
        if (amplifier >= 1) {
            return uwufy(message);
        }
        return message + SUFFIXES.get(random.nextInt(SUFFIXES.size()));
    }

    /**
     * Uwufies text: r and l become w, and na becomes nya (keeping the letters' case)
     *
     * @param text the text to uwufy
     * @return the uwufied text
     */
    public static String uwufy(String text) {
        StringBuilder result = new StringBuilder(text.length() + 8);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case 'r', 'l' -> result.append('w');
                case 'R', 'L' -> result.append('W');
                case 'n', 'N' -> {
                    result.append(c);
                    char next = i + 1 < text.length() ? text.charAt(i + 1) : ' ';
                    if (next == 'a' || next == 'A') {
                        result.append(Character.isUpperCase(next) ? 'Y' : 'y');
                    }
                }
                default -> result.append(c);
            }
        }
        return result.toString();
    }
}
