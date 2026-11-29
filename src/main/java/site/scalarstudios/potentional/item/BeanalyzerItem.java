package site.scalarstudios.potentional.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import site.scalarstudios.potentional.bean.BeanEffectAssignments;
import site.scalarstudios.potentional.bean.BeanKnowledge;
import site.scalarstudios.potentional.bean.MagicBeanVariety;
import site.scalarstudios.potentional.bean.PotentionalAttachments;
import site.scalarstudios.potentional.block.MagicBeanPodBlock;

import java.util.Optional;

/**
 * Reveals which potion effect a Magic Bean carries in this world. Use it on a bean pod, or use it while holding a
 * Magic Bean in the other hand. What it finds is remembered per player and shown in that bean's tooltip.
 */
public class BeanalyzerItem extends Item {
    private static final int COOLDOWN_TICKS = 20;

    public BeanalyzerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Block block = context.getLevel().getBlockState(context.getClickedPos()).getBlock();
        if (context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        if (block instanceof MagicBeanPodBlock pod) {
            return this.analyze(context.getLevel(), context.getPlayer(), context.getHand(), pod.getVariety());
        }
        if (block == Blocks.COCOA) {
            return this.niceTry(context.getLevel(), context.getPlayer(), context.getHand());
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack otherStack = player.getItemInHand(otherHand);
        if (otherStack.getItem() instanceof MagicBeanItem bean) {
            return this.analyze(level, player, hand, bean.getVariety());
        }
        if (otherStack.is(Items.COCOA_BEANS)) {
            return this.niceTry(level, player, hand);
        }

        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable("message.potentional.beanalyzer.no_bean").withStyle(ChatFormatting.GRAY));
        }
        return InteractionResult.FAIL;
    }

    /**
     * Easter egg for trying to analyze a cocoa bean. Costs no durability, the Beanalyzer just isn't fooled.
     *
     * @param level the level the player is in
     * @param player the player using the Beanalyzer
     * @param hand the hand holding the Beanalyzer
     * @return the interaction result
     */
    private InteractionResult niceTry(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable("message.potentional.beanalyzer.cocoa").withStyle(ChatFormatting.GOLD));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN_TICKS);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Reveals a bean variety's effect to the player, remembers it for their tooltips and uses up one durability
     *
     * @param level the level the player is in
     * @param player the player using the Beanalyzer
     * @param hand the hand holding the Beanalyzer
     * @param variety the bean variety being analyzed
     * @return the interaction result
     */
    private InteractionResult analyze(Level level, Player player, InteractionHand hand, MagicBeanVariety variety) {
        if (player instanceof ServerPlayer serverPlayer) {
            BeanEffectAssignments assignments = BeanEffectAssignments.get(serverPlayer.level().getServer());
            Identifier effectId = assignments.getEffectId(variety);
            Optional<Holder<MobEffect>> effect = assignments.getEffect(variety);

            BeanKnowledge knowledge = serverPlayer.getData(PotentionalAttachments.BEAN_KNOWLEDGE);
            if (!knowledge.get(variety).map(effectId::equals).orElse(false)) {
                serverPlayer.setData(PotentionalAttachments.BEAN_KNOWLEDGE, knowledge.with(variety, effectId));
            }

            Component beanName = Component.translatable("item.potentional." + variety.beanId()).withColor(variety.textColor().getValue());
            Component message = effect
                    .map(holder -> Component.translatable("message.potentional.beanalyzer.effect", beanName,
                            holder.value().getDisplayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE)))
                    .orElseGet(() -> Component.translatable("message.potentional.beanalyzer.inert", beanName));
            serverPlayer.sendSystemMessage(message);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    effect.isPresent() ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.BEACON_POWER_SELECT,
                    SoundSource.PLAYERS, 1.0F, effect.isPresent() ? 1.2F : 0.6F);

            ItemStack beanalyzer = player.getItemInHand(hand);
            player.getCooldowns().addCooldown(beanalyzer, COOLDOWN_TICKS);
            beanalyzer.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }
}
