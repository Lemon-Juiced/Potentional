package site.scalarstudios.potentional.item;

import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import site.scalarstudios.potentional.toxicity.Toxicity;

/**
 * Reads out the player's Toxicity as a percentage, colored by how dangerous it is.
 */
public class BreathalyzerItem extends Item {
    private static final int COOLDOWN_TICKS = 20;
    private static final int ORANGE = 0xFF8C1A;

    public BreathalyzerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            int percent = Toxicity.getPercent(serverPlayer);
            Range range = Range.of(Toxicity.get(serverPlayer), Toxicity.MAX_TOXICITY);

            Component reading = Component.literal(percent + "%").withColor(range.color);
            Component status = Component.translatable("message.potentional.breathalyzer." + range.key).withColor(range.color);
            serverPlayer.sendSystemMessage(Component.translatable("message.potentional.breathalyzer.reading", reading, status));

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1.0F, range.pitch);

            ItemStack breathalyzer = player.getItemInHand(hand);
            player.getCooldowns().addCooldown(breathalyzer, COOLDOWN_TICKS);
            breathalyzer.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Toxicity ranges: up to 50% is fine, above that up to 75% is a warning, above that up to 90% is serious,
     * and anything above 90% is the danger zone. Each range starts right where the last one ends, so there are no gaps.
     */
    private enum Range {
        GOOD("good", 50, TextColor.GREEN.getValue(), 1.6F),
        CAREFUL("careful", 75, TextColor.YELLOW.getValue(), 1.2F),
        WARNING("warning", 90, ORANGE, 0.9F),
        DANGER("danger", 100, TextColor.RED.getValue(), 0.6F);

        private final String key;
        private final int upToPercent;
        private final int color;
        private final float pitch;

        Range(String key, int upToPercent, int color, float pitch) {
            this.key = key;
            this.upToPercent = upToPercent;
            this.color = color;
            this.pitch = pitch;
        }

        /**
         * Finds the range a toxicity level falls in, using the exact fraction so rounding can't push a value into the wrong range
         *
         * @param toxicity the toxicity points
         * @param maxToxicity the toxicity points that make 100%
         * @return the first range whose upper bound the toxicity doesn't go over
         */
        private static Range of(int toxicity, int maxToxicity) {
            for (Range range : values()) {
                // toxicity / maxToxicity <= upToPercent / 100, without dividing
                if (toxicity * 100L <= (long) range.upToPercent * maxToxicity) {
                    return range;
                }
            }
            return DANGER;
        }
    }
}
