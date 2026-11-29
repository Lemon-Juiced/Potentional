package site.scalarstudios.potentional.toxicity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.item.PotentionalItems;

/**
 * Raises Toxicity when a potion is drunk (or a Suspicious Potato is eaten), and lowers it when an Emerald or
 * Copper Apple is eaten.
 */
@EventBusSubscriber(modid = Potentional.MODID)
public class ToxicityEvents {
    private static final int COPPER_APPLE_CURE = 1;
    // Toxicity drains by one point (5%) every 2 minutes, so a full meter clears in 40 minutes
    private static final int DRAIN_INTERVAL_TICKS = 2400;

    /**
     * Slowly drains toxicity over time
     *
     * @param event the player tick event, after the tick
     */
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % DRAIN_INTERVAL_TICKS == 0 && Toxicity.get(player) > 0) {
            Toxicity.add(player, -1);
        }
    }

    /**
     * Applies toxicity changes once a player finishes drinking or eating
     *
     * @param event the finished-using event; its item is a copy taken before it was consumed
     */
    @SubscribeEvent
    static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack used = event.getItem();
        if (used.is(Items.POTION) || used.is(PotentionalItems.SUSPICIOUS_POTATO.get())) {
            // Only drinking (or eating a potion hidden in a potato) counts; splash and lingering potions are thrown, never "used"
            PotionContents contents = used.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                Toxicity.add(player, Toxicity.ofPotion(contents));
            }
        } else if (used.is(PotentionalItems.EMERALD_APPLE.get())) {
            Toxicity.set(player, 0);
        } else if (used.is(PotentionalItems.COPPER_APPLE.get())) {
            Toxicity.add(player, -COPPER_APPLE_CURE);
        }
    }
}
