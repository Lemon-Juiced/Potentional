package site.scalarstudios.potentional.effect;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.bean.PotentionalAttachments;
import site.scalarstudios.potentional.block.PotentionalBlocks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Server side behavior for effects that hook into game events: Silly, Boom,
 * and Goop's fall damage.
 */
@EventBusSubscriber(modid = Potentional.MODID)
public class EffectEvents {
    private static final float BOOM_RADIUS_PER_DAMAGE = 0.35F;
    private static final float BOOM_MIN_RADIUS = 1.0F;
    private static final float BOOM_MAX_RADIUS = 8.0F;

    /**
     * Silly: adds a ridiculous suffix to chat messages, or uwufies them at level II
     *
     * @param event the chat event
     */
    @SubscribeEvent
    static void onServerChat(ServerChatEvent event) {
        MobEffectInstance silly = event.getPlayer().getEffect(PotentionalEffects.SILLY);
        if (silly != null) {
            event.setMessage(Component.literal(SillyEffect.sillify(event.getRawText(), silly.getAmplifier(), event.getPlayer().getRandom())));
        }
    }

    /**
     * Silly: removes the uwu name suffix when the effect is removed (milk, commands, death)
     *
     * @param event the effect removal event
     */
    @SubscribeEvent
    static void onEffectRemoved(MobEffectEvent.Remove event) {
        clearSillyName(event.getEntity(), event.getEffect());
    }

    /**
     * Silly: removes the uwu name suffix when the effect runs out
     *
     * @param event the effect expiry event
     */
    @SubscribeEvent
    static void onEffectExpired(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null) {
            clearSillyName(event.getEntity(), event.getEffectInstance().getEffect());
        }
    }

    /**
     * Removes the uwu name suffix if the effect going away is Silly
     *
     * @param entity the entity losing the effect
     * @param effect the effect being removed
     */
    private static void clearSillyName(LivingEntity entity, Holder<MobEffect> effect) {
        if (entity instanceof Player player && effect.is(PotentionalEffects.SILLY)) {
            SillyEffect.updateNameSuffix(player, -1);
        }
    }

    /**
     * Goop: landings are bouncy, so falls don't hurt (like slime blocks)
     *
     * @param event the fall event
     */
    @SubscribeEvent
    static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity().hasEffect(PotentionalEffects.GOOP)) {
            event.setDamageMultiplier(0.0F);
        }
    }

    /**
     * Boom: taking fall damage sets off an explosion sized by the damage, which never hurts the one who fell
     *
     * @param event the damage event, after damage was applied
     */
    @SubscribeEvent
    static void onLivingDamaged(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level) || !event.getSource().is(DamageTypes.FALL)) {
            return;
        }
        MobEffectInstance boom = entity.getEffect(PotentionalEffects.BOOM);
        if (boom == null) {
            return;
        }

        boolean breaksBlocks = boom.getAmplifier() >= 1;
        float radius = Mth.clamp(event.getOriginalDamage() * BOOM_RADIUS_PER_DAMAGE, BOOM_MIN_RADIUS, BOOM_MAX_RADIUS);
        level.explode(
                entity,
                null,
                new BoomDamageCalculator(entity, !breaksBlocks),
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                radius,
                false,
                breaksBlocks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE
        );
    }

    /**
     * Keeps a Boom explosion from hurting or pushing the entity that set it off.
     * Boom I also leaves dropped items alone, like a firework.
     */
    private static class BoomDamageCalculator extends ExplosionDamageCalculator {
        private final Entity bomber;
        private final boolean sparesItems;

        private BoomDamageCalculator(Entity bomber, boolean sparesItems) {
            this.bomber = bomber;
            this.sparesItems = sparesItems;
        }

        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            if (entity == this.bomber || (this.sparesItems && entity instanceof ItemEntity)) {
                return false;
            }
            return super.shouldDamageEntity(explosion, entity);
        }

        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return entity == this.bomber ? 0.0F : super.getKnockbackMultiplier(entity);
        }
    }
}
