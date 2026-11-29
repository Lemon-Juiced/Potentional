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
import site.scalarstudios.potentional.block.GoopTrailBlock;
import site.scalarstudios.potentional.block.PotentionalBlocks;
import site.scalarstudios.potentional.block.entity.GoopTrailBlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Server side behavior for effects that hook into game events: Silly, Boom, Dramatic, Incorporeal, Topsy Turvy II,
 * Goop's fall damage and slime trail, and Anchor, Pogo and Spinny for mobs.
 */
@EventBusSubscriber(modid = Potentional.MODID)
public class EffectEvents {
    private static final float BOOM_RADIUS_PER_DAMAGE = 0.35F;
    private static final float BOOM_MIN_RADIUS = 1.0F;
    private static final float BOOM_MAX_RADIUS = 8.0F;

    // Dramatic: 6 health (3 hearts) at level I, halved per level; at most one fake death every 10 seconds
    private static final int DRAMATIC_DAMAGE = 6;
    private static final int DRAMATIC_COOLDOWN_TICKS = 200;
    private static final Map<UUID, Long> LAST_FAKE_DEATH = new HashMap<>();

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
     * Incorporeal: the server checks every move a player makes and pulls them back if they end up inside a block.
     * Marking the player as having no physics between ticks lets those moves through. Player.tick resets it at the
     * start of every tick, so it stops on its own once the effect ends.
     *
     * @param event the player tick event, after the tick
     */
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && IncorporealEffect.isIncorporeal(player)) {
            player.noPhysics = true;
        }
    }

    /**
     * Incorporeal: no suffocating while walking through walls
     *
     * @param event the incoming damage event
     */
    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.IN_WALL) && event.getEntity() instanceof Player player && IncorporealEffect.isIncorporeal(player)) {
            event.setCanceled(true);
        }
    }

    /**
     * Per-tick effects for entities on the server: Anchor, Pogo and Spinny for anything that isn't a player
     * (players move on their own client), the Topsy Turvy II and Zoomies flags and the Goop slime trail
     *
     * @param event the entity tick event, after the tick
     */
    @SubscribeEvent
    static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (!(entity instanceof Player)) {
            AnchorEffect.sink(entity);
            if (entity.onGround() && entity.hasEffect(PotentionalEffects.POGO)) {
                entity.jumpFromGround();
            }
            MobEffectInstance spinny = entity.getEffect(PotentionalEffects.SPINNY);
            if (spinny != null) {
                // Mobs always spin the same way, picked from their id
                SpinnyEffect.turn(entity, SpinnyEffect.spinSpeed(spinny.getAmplifier()) * (entity.getId() % 2 == 0 ? 1 : -1));
            }
        }
        // Effects are only sent to their own player, so flag the ones everyone else needs to see
        MobEffectInstance topsy = entity.getEffect(PotentionalEffects.TOPSY_TURVY);
        updateVisibleFlag(entity, PotentionalAttachments.UPSIDE_DOWN, topsy != null && topsy.getAmplifier() >= 1);
        updateVisibleFlag(entity, PotentionalAttachments.ZOOMIES, entity.hasEffect(PotentionalEffects.ZOOMIES));
        if (entity.onGround() && !entity.isSpectator() && entity.hasEffect(PotentionalEffects.GOOP)) {
            leaveGoopTrail(entity, level);
        }
    }

    /**
     * Sets a synced flag that lets every nearby player see an effect (Topsy Turvy II upside down, Zoomies arms),
     * only touching it when it changes so nothing is sent every tick
     *
     * @param entity the entity to flag
     * @param flag the synced flag attachment
     * @param wanted whether the flag should be on
     */
    private static void updateVisibleFlag(LivingEntity entity, Supplier<AttachmentType<Boolean>> flag, boolean wanted) {
        boolean current = entity.hasData(flag) && entity.getData(flag);
        if (wanted != current) {
            entity.setData(flag, wanted);
        }
    }

    /**
     * Dramatic: a hit that's big enough announces the player's (fake) death to everyone, ending in "(not really)".
     * Level I needs 3 hearts of damage, level II 1.5 hearts, and level III or higher any damage at all.
     *
     * @param event the damage event, after damage was applied
     */
    @SubscribeEvent
    static void onPlayerDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        MobEffectInstance dramatic = player.getEffect(PotentionalEffects.DRAMATIC);
        if (dramatic == null) {
            return;
        }

        float threshold = Math.max(1.0F, DRAMATIC_DAMAGE >> Math.min(dramatic.getAmplifier(), 4));
        long now = player.level().getGameTime();
        Long last = LAST_FAKE_DEATH.get(player.getUUID());
        if (event.getHealthDamage() < threshold || (last != null && now - last < DRAMATIC_COOLDOWN_TICKS)) {
            return;
        }

        LAST_FAKE_DEATH.put(player.getUUID(), now);
        Component fakeDeath = event.getSource().getLocalizedDeathMessage(player).copy()
                .append(Component.translatable("message.potentional.dramatic.not_really").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        player.level().getServer().getPlayerList().broadcastSystemMessage(fakeDeath, false);
    }

    /**
     * Goop: leaves a slime trail where the entity is standing. It only goes into empty air on top of a solid block,
     * and walking over existing trail makes it fresh again.
     *
     * @param entity the entity with Goop
     * @param level the level it's in
     */
    private static void leaveGoopTrail(LivingEntity entity, ServerLevel level) {
        GoopTrailBlock trail = PotentionalBlocks.GOOP_TRAIL.get();
        BlockPos pos = entity.blockPosition();
        BlockState state = level.getBlockState(pos);
        if (state.is(trail)) {
            if (state.getValue(GoopTrailBlock.AGE) > 0) {
                level.setBlock(pos, state.setValue(GoopTrailBlock.AGE, 0), Block.UPDATE_CLIENTS);
            }
        } else if (trail.canPlaceAt(level, pos)) {
            level.setBlock(pos, trail.defaultBlockState(), Block.UPDATE_ALL);
        } else {
            return;
        }

        // Fresh or refreshed goop belongs to whoever just walked on it
        if (level.getBlockEntity(pos) instanceof GoopTrailBlockEntity goop) {
            goop.setOwner(entity);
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
